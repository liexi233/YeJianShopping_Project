package com.yejian.mapper;

import DTO.ApplicationPageQueryDTO;
import DTO.ApplicationStatusDTO;
import Entity.Application;
import VO.ApplicationVO;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ApplicationMapper {


    Page<ApplicationVO> pageQuery(ApplicationPageQueryDTO applicationPageQueryDTO);


    Application get(Application application);

    @Update("update application set status=#{status} where user_account=#{userAccount} and create_time=#{createTime} ")
    void setStatus(ApplicationStatusDTO applicationStatusDTO);
    @Update("update application set rejection_reason=#{rejectionReason} where user_account=#{userAccount} and create_time=#{createTime} ")
    void setRejectionReason(ApplicationStatusDTO applicationStatusDTO);

    @Insert("insert into application (user_account,create_time,status,rejection_reason,apply_reason) values (#{userAccount},#{createTime},#{status},#{rejectionReason},#{applyReason})")
    void add(Application application);
}
