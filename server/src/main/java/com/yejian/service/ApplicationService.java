package com.yejian.service;

import DTO.ApplicationDTO;
import DTO.ApplicationPageQueryDTO;
import DTO.ApplicationStatusDTO;
import result.PageResult;
import result.Result;

public interface ApplicationService {
    PageResult pageQuery(ApplicationPageQueryDTO applicationPageQueryDTO);

    Result setStatus(ApplicationStatusDTO applicationStatusDTO);

    Result AddApplication(ApplicationDTO applicationDTO);
}
