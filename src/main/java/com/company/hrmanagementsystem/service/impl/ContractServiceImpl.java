package com.company.hrmanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.hrmanagementsystem.entity.Contract;
import com.company.hrmanagementsystem.mapper.ContractMapper;
import com.company.hrmanagementsystem.service.ContractService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * <p>
 * 劳动合同表 服务实现类
 * </p>
 *
 * @author 2307
 * @since 2026-05-13
 */
@Service
public class ContractServiceImpl extends ServiceImpl<ContractMapper, Contract> implements ContractService {

    @Override
    public Page<Contract> getContractPage(Integer page, Integer size, Long empId, Byte status) {
        Page<Contract> contractPage = new Page<>(page, size);
        LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();

        if (empId != null) {
            wrapper.eq(Contract::getEmpId, empId);
        }
        if (status != null) {
            wrapper.eq(Contract::getStatus, status);
        }

        wrapper.orderByDesc(Contract::getCreateTime);
        Page<Contract> result = this.page(contractPage, wrapper);
        return result;
    }

    @Override
    public String getNextContractNo() {
        String datePrefix = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "CT" + datePrefix;

        LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(Contract::getContractNo, prefix)
                .orderByDesc(Contract::getContractNo)
                .last("LIMIT 1");

        Contract lastContract = this.getOne(wrapper);

        int sequence = 1;
        if (lastContract != null) {
            String lastNo = lastContract.getContractNo();
            if (lastNo != null && lastNo.length() >= prefix.length() + 4) {
                String lastSeq = lastNo.substring(prefix.length());
                try {
                    sequence = Integer.parseInt(lastSeq) + 1;
                } catch (NumberFormatException ignored) {
                }
            }
        }

        return prefix + String.format("%04d", sequence);
    }

    @Override
    public Contract getContractById(Long id) {
        return this.getById(id);
    }

    @Override
    public boolean addContract(Contract contract) {
        return this.save(contract);
    }

    @Override
    public boolean updateContract(Contract contract) {
        return this.updateById(contract);
    }

    @Override
    public boolean deleteContract(Long id) {
        return this.removeById(id);
    }

    @Override
    public List<Contract> getExpiringContracts() {
        LocalDate today = LocalDate.now();
        LocalDate thirtyDaysLater = today.plusDays(30);

        LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Contract::getStatus, (byte) 1)
                .ge(Contract::getEndDate, today)
                .le(Contract::getEndDate, thirtyDaysLater)
                .orderByAsc(Contract::getEndDate);

        return this.list(wrapper);
    }
}