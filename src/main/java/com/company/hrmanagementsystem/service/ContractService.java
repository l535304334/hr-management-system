package com.company.hrmanagementsystem.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.hrmanagementsystem.entity.Contract;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 劳动合同表 服务类
 * </p>
 *
 * @author 2307
 * @since 2026-05-13
 */
public interface ContractService extends IService<Contract> {

    Page<Contract> getContractPage(Integer page, Integer size, Long empId, Byte status);

    String getNextContractNo();

    Contract getContractById(Long id);

    boolean addContract(Contract contract);

    boolean updateContract(Contract contract);

    boolean deleteContract(Long id);

    List<Contract> getExpiringContracts();
}