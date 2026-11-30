package com.yejian.service.UserServiceImpl;

import Constant.JwtConstant;
import DTO.ManagerDTO;
import Entity.Manager;
import VO.ManagerVO;
import com.yejian.mapper.ManagerMapper;
import com.yejian.service.ManagerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import properties.JwtProperties;
import result.Result;
import utils.JwtUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class ManagerServiceImpl implements ManagerService {

    @Autowired
    private ManagerMapper managerMapper;

    @Autowired
    JwtProperties jwtProperties;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result Login(ManagerDTO managerDTO) {
        //这里的话:
        //直接写根据名字即可就是了;
        String name=managerDTO.getName();
        Manager manager=managerMapper.getByName(name);

        if(manager!=null)
        {
            if(manager.getPassword().equals(managerDTO.getPassword()))
            {
                //生成Jwt
                ;
                log.info("生成管理端的JWt");
                ManagerVO managerVo=new ManagerVO();
                BeanUtils.copyProperties(manager,managerVo);
                Map<String,Object> claims=new HashMap<>();
                //还要把token放入那里即可
                claims.put(JwtConstant.MANAGER_ID,manager.getId());
                String token= JwtUtil.createJWT(jwtProperties.managerSecretKey, jwtProperties.getManagerTtl(), claims);
                //貌似也要在这里搞
                stringRedisTemplate.opsForValue().set(JwtConstant.JWT_MANAGER+manager.getId(),token,2, TimeUnit.HOURS);
                log.info("管理端JWT存入Redis");
                managerVo.setToken(token);
                return Result.success(managerVo);
            }
            return Result.error("该管理用户密码输入不正确!!");
        }else {
            return Result.error("该管理用户不存在");
        }
    }
}
