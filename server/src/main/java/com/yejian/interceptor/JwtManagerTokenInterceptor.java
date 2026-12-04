package com.yejian.interceptor;


import Constant.JwtConstant;
import context.BaseContext;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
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

@Component
@Slf4j
public class JwtManagerTokenInterceptor implements HandlerInterceptor {

    @Autowired
    JwtProperties jwtProperties;

    @Autowired
    StringRedisTemplate stringRedisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        //关于放行:
        System.out.println("当前线程的Id:"+Thread.currentThread().getId());

        //也是一样的
        BaseContext.removeCurrentId();

        //判断是不是Controller层的方法,不是直接放行即可;
        if(!(handler instanceof HandlerMethod)){
            return true;
        }

        //拿取请求的东西;
        String token=request.getHeader(jwtProperties.getManagerTokenName());
        //校验令牌
        if(token==null||token.isBlank()){
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;//也是一样的;
        }

        try{
            Claims claims=JwtUtil.parseJWT(jwtProperties.getManagerSecretKey(),token);

            Long userId=claims.get(JwtConstant.MANAGER_ID,Long.class);

            if(userId==null || claims.getExpiration()==null){

                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }
            String redisToken=stringRedisTemplate.opsForValue().get(JwtConstant.JWT_MANAGER+userId);

            if(!token.equals(redisToken)){
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }

            BaseContext.setCurrentId(userId);
            return true;
        }catch (JwtException | IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;

        } catch (DataAccessException e) {
            // Redis 不可用时拒绝请求，返回服务暂不可用
            log.error("Redis 访问失败，无法校验登录状态");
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
