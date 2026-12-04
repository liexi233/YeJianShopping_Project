package com.yejian.service;

import DTO.ManagerDTO;
import DTO.ManagerEditDTO;
import DTO.ManagerPageQueryDTO;
import result.PageResult;
import result.Result;

public interface ManagerService {
    Result Login(ManagerDTO managerDTO);

    Result register(ManagerDTO managerDTO);

    PageResult pageQuery(ManagerPageQueryDTO managerPageQueryDTO);

    Result delete(String name);

    Result edit(ManagerEditDTO managerEditDTO);
}
