package com.company.hrmanagementsystem.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.hrmanagementsystem.common.Permission;
import com.company.hrmanagementsystem.common.RequiresPermission;
import com.company.hrmanagementsystem.common.Result;
import com.company.hrmanagementsystem.entity.Contract;
import com.company.hrmanagementsystem.service.ContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contract")
public class ContractController {

    @Autowired
    private ContractService contractService;

    @GetMapping("/list")
    public Result<Page<Contract>> getContractPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long empId,
            @RequestParam(required = false) Byte status) {
        Page<Contract> contractPage = contractService.getContractPage(page, size, empId, status);
        return Result.success(contractPage);
    }

    @GetMapping("/{id}")
    public Result<Contract> getContractById(@PathVariable Long id) {
        Contract contract = contractService.getContractById(id);
        if (contract != null) {
            return Result.success(contract);
        }
        return Result.error("合同不存在");
    }

    @RequiresPermission(Permission.CONTRACT_ADD)
    @PostMapping
    public Result<Contract> addContract(@RequestBody Contract contract) {
        String contractNo = contractService.getNextContractNo();
        contract.setContractNo(contractNo);
        boolean success = contractService.addContract(contract);
        if (success) {
            return Result.success(contract);
        }
        return Result.error("添加合同失败");
    }

    @RequiresPermission(Permission.CONTRACT_EDIT)
    @PutMapping
    public Result<Contract> updateContract(@RequestBody Contract contract) {
        boolean success = contractService.updateContract(contract);
        if (success) {
            return Result.success(contract);
        }
        return Result.error("更新合同失败");
    }

    @RequiresPermission(Permission.CONTRACT_DELETE)
    @DeleteMapping("/{id}")
    public Result<Void> deleteContract(@PathVariable Long id) {
        boolean success = contractService.deleteContract(id);
        if (success) {
            return Result.success();
        }
        return Result.error("删除合同失败");
    }

    @GetMapping("/expiring")
    public Result<List<Contract>> getExpiringContracts() {
        List<Contract> contracts = contractService.getExpiringContracts();
        return Result.success(contracts);
    }
}
