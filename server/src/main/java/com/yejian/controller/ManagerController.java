package com.yejian.controller;

import DTO.ManagerDTO;
import DTO.ManagerEditDTO;
import DTO.ManagerPageQueryDTO;
import com.yejian.service.ManagerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import result.PageResult;
import result.Result;

@RestController
@RequestMapping("/manager")
@Slf4j
public class ManagerController {

    @Autowired
    private ManagerService managerService;


    //接入网络请求;
    @PostMapping("/login")
    public Result Login(@RequestBody ManagerDTO managerDTO){
        //先去查这个用户到底存在不;
        //到业务层即可;
        log.info("接入管理端的请求");
        return managerService.Login(managerDTO);
    }

    @PostMapping("/register")
    public Result register(@RequestBody ManagerDTO managerDTO){
        //密码
        log.info("新增员工,用户名: "+managerDTO.getName());
        return managerService.register(managerDTO);
    }

    //分页查询
    @GetMapping("/pageQuery")
    public Result<PageResult> pageQuery(ManagerPageQueryDTO managerPageQueryDTO){
        return Result.success(managerService.pageQuery(managerPageQueryDTO));
    }

    @DeleteMapping
    public Result delete(@RequestParam("name") String name){
        return managerService.delete(name);
    }

    @PostMapping("/edit")
    public Result edit(@RequestBody ManagerEditDTO managerEditDTO){
        return managerService.edit(managerEditDTO);
    }
}
