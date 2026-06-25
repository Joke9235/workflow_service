package com.example.workflow.dal.repo;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.workflow.constant.ProcessStatus;
import com.example.workflow.dal.dao.WkflProcessInfoDao;
import com.example.workflow.dal.po.WkflProcessInfoPo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class WkflProcessInfoRepo {

    @Autowired
    private WkflProcessInfoDao wkflProcessInfoDao;

    public long countByBizId(String bizId) {
        return wkflProcessInfoDao.selectCount(
                new LambdaQueryWrapper<WkflProcessInfoPo>()
                        .eq(WkflProcessInfoPo::getBizId, bizId));
    }

    public void insert(WkflProcessInfoPo po) {
        wkflProcessInfoDao.insert(po);
    }

    public void updateByProcInstId(WkflProcessInfoPo po) {
        wkflProcessInfoDao.update(po,
                new LambdaUpdateWrapper<WkflProcessInfoPo>()
                        .eq(WkflProcessInfoPo::getProcInstId, po.getProcInstId()));
    }

    public WkflProcessInfoPo getByProcInstId(String procInstId) {
        return wkflProcessInfoDao.selectOne(
                new LambdaQueryWrapper<WkflProcessInfoPo>()
                        .eq(WkflProcessInfoPo::getProcInstId, procInstId));
    }

    public void cancelByProcInstId(String procInstId, String operator) {
        wkflProcessInfoDao.update(null,
                new LambdaUpdateWrapper<WkflProcessInfoPo>()
                        .eq(WkflProcessInfoPo::getProcInstId, procInstId)
                        .set(WkflProcessInfoPo::getStatus, ProcessStatus.CANCELLED)
                        .set(WkflProcessInfoPo::getDeleteFlag, "Y")
                        .set(WkflProcessInfoPo::getModifyBy, operator));
    }
}
