package com.yejian.interceptor;

import Constant.JwtConstant;
import context.BaseContext;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import properties.JwtProperties;
import utils.JwtUtil;

import java.util.concurrent.TimeUnit;

//处理请求拦截器;
@Component
@Slf4j
public class JwtTokenInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtProperties jwtProperties;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    //对于拦截器;
    //注意是他
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        System.out.println("当前线程的Id:"+Thread.currentThread().getId());

        //防止线程复用的时候，残留上一次请求的身份
        BaseContext.removeCurrentId();

        //判断是不是Controller层的方法,不是直接放行即可;
        if(!(handler instanceof HandlerMethod)){
            return true;
        }

        //拿取请求的东西;
        //这个是在前端发送请求给的Token,要校验如果有的话
        String token=request.getHeader(jwtProperties.getUserTokenName());

        log.info("jwt校验: {}",token);
        //取出
        //Claims可以理解为本体Body;
        //先是判断这里是不是在Redis那里存着

        //另外就是刷新的事:

        //因为在之前登录的时候已经不是配置好了拦截路径了吗这里

        if(token==null ||token.isBlank()){
            //登录的话或者注册
            //放行即可
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            //也是会返回401，然后前端那里就不行了
            return false;//不能放行!!!,只能是配置类那里的规则
        }
        //如果不是的话

        try {
            //先验签，过期时间，还有身份信息
            Claims claims=JwtUtil.parseJWT(
                    jwtProperties.getUserSecretKey(),
                    token
            );
            //从payload那里拿取
            Long userId=claims.get(JwtConstant.USER_ID,Long.class);

            //
            if(userId==null || claims.getExpiration()==null){
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }

            String redisToken=stringRedisTemplate.opsForValue().get(JwtConstant.JWT_USER+userId);

            //比较
            if(!redisToken.equals(token)){
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }

            BaseContext.setCurrentId(userId);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        } catch (DataAccessException e) {
            //Redis 服务拒绝不可用
            log.error("Redis 访问失败,无法校验登录状态");
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return false;
        }


    }

    //好像还有善后工作，也就是线程池复用的那个就是了
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
    {
        BaseContext.removeCurrentId();
    }


}
