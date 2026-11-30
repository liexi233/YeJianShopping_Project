package com.yejian.controller;

import DTO.ApplicationPageQueryDTO;
import DTO.ApplicationStatusDTO;
import com.yejian.mapper.ApplicationMapper;
import com.yejian.service.ApplicationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import result.PageResult;
import result.Result;

@Component
@RestController
@Slf4j
@RequestMapping("/application")
public class ApplicationController {
    //分页查询
    //这里的话
    @Autowired
    ApplicationService applicationService;

    //处理的话
    //就是每次默认，或者是换页的时候就要发请求获取页数就是了
    @GetMapping("/pageQuery")
    public Result<PageResult> pageQuery(ApplicationPageQueryDTO  applicationPageQueryDTO){
        //完整信息是在这;
        log.info("申请表分页查询:");
        PageResult pageResult = applicationService.pageQuery(applicationPageQueryDTO);
        return Result.success(pageResult);
    }
    //这里的话
    //不用怎么着急写，在前端那里mounted hook again即可
    @PostMapping("/setStatus")
    public Result setStatus(@RequestBody ApplicationStatusDTO applicationStatusDTO){
        log.info("修改用户的商户开店状态");
        //多表关联
        return applicationService.setStatus(applicationStatusDTO);
    }

}
