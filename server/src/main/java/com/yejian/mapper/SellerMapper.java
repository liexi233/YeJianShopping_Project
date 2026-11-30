package com.yejian.mapper;

import Entity.Seller;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SellerMapper {
    @Insert("insert into seller (user_account,create_time) values (#{userAccount},#{createTime})")
    void addSeller(Seller s);
}
