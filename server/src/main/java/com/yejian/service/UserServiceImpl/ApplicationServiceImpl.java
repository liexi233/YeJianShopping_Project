package com.yejian.service.UserServiceImpl;

import DTO.ApplicationDTO;
import DTO.ApplicationPageQueryDTO;
import DTO.ApplicationStatusDTO;
import Entity.Application;
import Entity.Seller;
import Entity.User;
import VO.ApplicationVO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.yejian.mapper.ApplicationMapper;
import com.yejian.mapper.SellerMapper;
import com.yejian.mapper.UserMapper;
import com.yejian.service.ApplicationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import result.PageResult;
import result.Result;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;

@Service
@Slf4j
public class ApplicationServiceImpl implements ApplicationService {

    @Autowired
    ApplicationMapper applicationMapper;

    @Autowired
    UserMapper userMapper;

    @Autowired
    SellerMapper sellerMapper;
    @Autowired
    private JsonMapper.Builder builder;

    @Override
    public PageResult pageQuery(ApplicationPageQueryDTO applicationPageQueryDTO) {
        /*
        PageHelper 把分页条件暂存在它自己的 ThreadLocal 中。同一线程执行紧接着的 Mapper 查询时，
        分页插件就能读到这些条件，并把 SQL 改成分页查询。`startPage()` 本身还没有查询数据库
         */
        //设置分页条件
        log.info("开始分页查询,{}",applicationPageQueryDTO);
        PageHelper.startPage(applicationPageQueryDTO.getPage(),applicationPageQueryDTO.getPageSize());
        //收集数据
        Page<ApplicationVO> page=applicationMapper.pageQuery(applicationPageQueryDTO);
        //
        PageResult pageResult=new PageResult(page.getTotal(),page.getResult());
        return pageResult;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    //设计两个表的操作
    public Result setStatus(ApplicationStatusDTO applicationStatusDTO) {
        //这里的话
        //同意就要改状态，并且在另一个表上建立数据
        //但是还是要保证健壮性就是了
        //先是判断之前是否是
        //这里是查询一下改用户是不是status=1,是1就不用管了
        User user=userMapper.getByUserAccount(applicationStatusDTO.getUserAccount());
        if(user==null){
            log.info(""+user);
            return Result.error("该用户不存在!");
        }
        //但是这里的话这里还是肯定判断的
        //用户已经是商户，但是还要申请的话，就不行，直接驳回即可,但是前端不是可以直接看的吗
        if(user.getStatus()==1){
            return Result.error("当前用户已开户，请勿重复操作!!!");
        }
        //然后就开始正常的操作就是了;
        Integer ApliStatus= applicationStatusDTO.getStatus();

        //还不如写在这里
        //还要找那个id
        //没必要
        //直接在那里写上即可;
        applicationMapper.setStatus(applicationStatusDTO);
        //改过了都
        if(ApliStatus==2){
            //不开,直接在application表进行修改即可
            //applicationMapper.SetRejectionReason();
            //然后就是改一下原因即可
            applicationMapper.setRejectionReason(applicationStatusDTO);
            //然后用户的状态也要改的我天
            log.info("修改用户的状态");
            userMapper.updateStatus(0,user.getUserAccount());
        }else if(ApliStatus==1){
            //开的，再开一张商户表即可
            //但是还是修改状态啊
            //还要改一个表
            Seller s=new Seller();
            //然后这里的话
            s.setUserAccount(user.getUserAccount());
            s.setCreateTime(LocalDateTime.now());
            sellerMapper.addSeller(s);
            userMapper.updateStatus(1,user.getUserAccount());
            log.info("修改用户的状态");
        }
        return Result.success();
    }

    @Override
    public Result AddApplication(ApplicationDTO applicationDTO) {
        //就是在这里即可;
        //数据校验啥的，之前就已经搞过了，所以这里直接添加即可;
        //但是我感觉也是可以在设置保证健壮性就是了
        User u=userMapper.getByUserAccount(applicationDTO.getUserAccount());

        //看用户是否存在,主要应对无登录状态的情况
        if(u==null){
            return Result.error("当前无用户状态，请先登录!!!");
        }

        if(u.getStatus()==1){
            return Result.error("该用户已经开过店了，请勿重复操作!");
        }
        //包装一下;
        Application application=new Application();
        BeanUtils.copyProperties(applicationDTO,application);
        application.setCreateTime(LocalDateTime.now());
        application.setStatus(0);
        application.setRejectionReason(null);
        applicationMapper.add(application);
        return Result.success();
    }
}
