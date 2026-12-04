package com.yejian.service.UserServiceImpl;

import Constant.JwtConstant;
import Constant.ManagerConstant;
import DTO.ManagerDTO;
import DTO.ManagerEditDTO;
import DTO.ManagerPageQueryDTO;
import Entity.Manager;
import VO.ManagerPageVO;
import VO.ManagerVO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.yejian.mapper.ManagerMapper;
import com.yejian.service.ManagerService;
import context.BaseContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import properties.JwtProperties;
import result.PageResult;
import result.Result;
import utils.JwtUtil;

import java.time.LocalDateTime;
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
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Result Login(ManagerDTO managerDTO) {
        //这里的话:
        //直接写根据名字即可就是了;
        String name=managerDTO.getName();
        Manager manager=managerMapper.getByName(name);//获取数据库那里的管理员核对就是了;
        //好像貌似也可以这样改就是了
        if(manager!=null)
        {
            if(passwordEncoder.matches(managerDTO.getPassword(),manager.getPassword()) )
            {
                //生成Jwt;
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

                //并且就是这里还要设置AUTH:Manager key就是了,改了也是在那里修改即可就是了;
                String roleKey= ManagerConstant.ManagerRole+manager.getId();
                stringRedisTemplate.opsForValue().set(
                        roleKey,
                        //因为string了
                        String.valueOf(manager.getStatus()),
                        jwtProperties.getManagerTtl(),
                        TimeUnit.MILLISECONDS
                );

                return Result.success(managerVo);
            }
            log.error("用户密码或者用户名输入错误!!");
            return Result.error("管理用户或者密码输入错误!!");
        }else {
            log.error("用户不存在!");
            return Result.error("管理用户或者密码输入错误!!");
        }
    }

    @Override
    public Result register(ManagerDTO managerDTO) {
        //这里的话;
        log.info("Test");
        //线程池用户校验
        Long managerId=BaseContext.getCurrentId();

        String role;
        try {
            role = stringRedisTemplate.opsForValue().get(ManagerConstant.ManagerRole+managerId);
        } catch (Exception e) {
            return Result.error("当前用户无管理权限!");
        }


        if(!"1".equals(role)){
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,"只有超管才能添加员工!"
            );
        }

        //先是看这个用户是不是已经存在了，存在了就说该用户已经存在即可

        Manager manager=managerMapper.getByName(managerDTO.getName());


        if(manager!=null){
            return Result.error("该用户已经存在，注册其他名字的账号");
        }else{
            //新建一个用户即可;
            //这里manager已经是null,重新new一下即可
            manager=new Manager();
            manager.setPassword(passwordEncoder.encode(managerDTO.getPassword()));
            //修改的人和时间，应该都是从basecontext那里拿去的，我觉还好
            //线程池那里搞了个ThreadLocal,存的就是用户的id,从那里就可以拿出操作用户的id了;
            manager.setCreateManager(BaseContext.getCurrentId());
            manager.setUpdateManager(BaseContext.getCurrentId());
            manager.setCreateTime(LocalDateTime.now());
            manager.setUpdateTime(LocalDateTime.now());
            manager.setName(managerDTO.getName());
            //0默认是运营，然后1是超管就是了;
            manager.setStatus(0);
            managerMapper.add(manager);
            return Result.success();//没必要留下信息，给个code即可
        }
    }

    @Override
    public PageResult pageQuery(ManagerPageQueryDTO  managerPageQueryDTO) {
        //开始分页
        PageHelper.startPage(managerPageQueryDTO.getPage(), managerPageQueryDTO.getPageSize());

        //收集
        Page<ManagerPageVO> page=managerMapper.pageQuery(managerPageQueryDTO);

        PageResult pageResult=new PageResult();
        pageResult.setTotal(page.getTotal()); //搜索到的总数量
        pageResult.setRecords(page.getResult()); //该页记录数

        return pageResult;
    }

    @Override
    public Result delete(String name) {
        //依旧是身份验证
        Long managerId=BaseContext.getCurrentId();
        String role=stringRedisTemplate.opsForValue().get(ManagerConstant.ManagerRole+managerId);
        if(role==null){
            return Result.error("登录已失效!");
        }

        if(!"1".equals(role)){
            return Result.error("权限不足");
        }

        managerMapper.delete(name);
        return Result.success();
    }

    @Override
    //修改员工的时候，我觉得还是要存入redis当中的就是了
    public Result edit(ManagerEditDTO managerEditDTO) {
        //依旧是身份验证
        Long managerId=BaseContext.getCurrentId();
        String role=stringRedisTemplate.opsForValue().get(ManagerConstant.ManagerRole+managerId);
        if(role==null){
            return Result.error("登录已失效!");
        }

        if(!"1".equals(role)){
            return Result.error("权限不足");
        }
        //每次操作的时候都是要看一下他是不是就是了
        String password=managerEditDTO.getPassword();
        password=passwordEncoder.encode(password);
        managerEditDTO.setPassword(password);
        Manager target = managerMapper.getByName(managerEditDTO.getName());
        //首先修改那里是一定要拿的，所以这里是要搞Entity实体的了，不行EditDTO

        //另外我觉得
        if(managerEditDTO.getStatus() == 1) {
            //存入redis当中即可
            String roleKey = ManagerConstant.ManagerRole + target.getId();

            stringRedisTemplate.opsForValue().set(
                    roleKey,
                    String.valueOf(managerEditDTO.getStatus()),
                    jwtProperties.getManagerTtl(),
                    TimeUnit.MILLISECONDS);
        }

        target.setUpdateManager(BaseContext.getCurrentId());
        target.setUpdateTime(LocalDateTime.now());
        target.setStatus(managerEditDTO.getStatus());
        target.setPassword(password);

        managerMapper.edit(target);
        log.info("修改成功");
        return Result.success();

    }
}
