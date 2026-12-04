package com.company.hrmanagementsystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.company.hrmanagementsystem.entity.BindRequest;

import java.util.List;

public interface BindRequestService extends IService<BindRequest> {
    List<BindRequest> listWithDetails();
}
