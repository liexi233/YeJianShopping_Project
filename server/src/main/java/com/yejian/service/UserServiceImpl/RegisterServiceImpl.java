package com.yejian.service.UserServiceImpl;

import Constant.UserConstant;
import DTO.RegisterDTO;
import Entity.User;
import code.Code;
import com.yejian.mapper.UserMapper;
import com.yejian.service.RegisterService;
import com.yejian.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import result.Result;
import tools.jackson.databind.annotation.JsonAppend;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class RegisterServiceImpl implements RegisterService {

    //注入redis的操作依赖;
    //也是需要配置类，是因为没有吗
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Result getCode(String phone,String userAccount) {
        //生成6位验证码:
        //不对，这里也是要手机验证码的就是了
        String vCode = Code.getCode();
        //生成验证码成功
        log.info("验证码生成成功");
        //依旧存活时间;
        //这里好像也要改吧:registerCode:userAccount:phone:"val_Vcode";这里就是了;
        stringRedisTemplate.opsForValue().set(UserConstant.RegisterVCodePrefix+userAccount+":"+phone,vCode,2, TimeUnit.MINUTES);
        //不需要
        return Result.success();
    }

    //这里的话;
    @Override
    public void register(RegisterDTO registerDTO) {
        //这里的话;
        User user = new User();
        /*
        BeanUtils.copyProperties(dto, user) 会把 DTO 里所有同名字段原样搬进实体。今天它是密码，明天你在 DTO 里加个 status、role、id，前端传什么就写什么。这叫批量赋值漏洞，是「密码明文」的孪生兄弟。
         */
        //这里为了安全问题，不用copyProperties了;
        user.setUserAccount(registerDTO.getUserAccount());
        user.setPhone(registerDTO.getPhone());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setCreateTime(LocalDateTime.now());
        userMapper.insert(user);

    }
}
