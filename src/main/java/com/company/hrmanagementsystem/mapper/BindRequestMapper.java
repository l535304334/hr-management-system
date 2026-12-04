package com.company.hrmanagementsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.hrmanagementsystem.entity.BindRequest;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface BindRequestMapper extends BaseMapper<BindRequest> {
    List<BindRequest> selectAllWithDetails();
}
