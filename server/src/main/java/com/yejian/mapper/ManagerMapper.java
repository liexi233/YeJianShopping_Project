package com.yejian.mapper;

import DTO.ManagerEditDTO;
import DTO.ManagerPageQueryDTO;
import Entity.Manager;
import VO.ManagerPageVO;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ManagerMapper {
    void add(Manager manager);

    @Select("select * from manager where name=#{name}")
    Manager getByName(String name);

    Page<ManagerPageVO> pageQuery(ManagerPageQueryDTO managerPageQueryDTO);

    @Delete("delete from manager where name =#{name}")
    void delete(String name);

    void edit(Manager manager);
}
