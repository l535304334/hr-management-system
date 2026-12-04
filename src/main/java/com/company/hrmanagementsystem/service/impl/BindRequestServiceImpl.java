package com.company.hrmanagementsystem.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.company.hrmanagementsystem.entity.BindRequest;
import com.company.hrmanagementsystem.mapper.BindRequestMapper;
import com.company.hrmanagementsystem.service.BindRequestService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BindRequestServiceImpl extends ServiceImpl<BindRequestMapper, BindRequest> implements BindRequestService {

    @Override
    public List<BindRequest> listWithDetails() {
        return baseMapper.selectAllWithDetails();
    }
}
