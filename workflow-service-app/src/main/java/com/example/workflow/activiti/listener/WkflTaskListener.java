package com.example.workflow.activiti.listener;

import com.example.workflow.constant.ProcessStatus;
import com.example.workflow.constant.TaskDefKey;
import com.example.workflow.dal.po.WkflProcessInfoPo;
import com.example.workflow.dal.repo.WkflProcessInfoRepo;
import org.activiti.engine.delegate.DelegateTask;
import org.activiti.engine.delegate.TaskListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 工作流任务监听器，自动更新 wkfl_process_info。
 */
@Component
public class WkflTaskListener implements TaskListener {

    private static final Logger logger = LoggerFactory.getLogger(WkflTaskListener.class);

    @Autowired
    private WkflProcessInfoRepo wkflProcessInfoRepo;

    // ==================== TaskListener ====================

    @Override
    public void notify(DelegateTask delegateTask) {
        String event = delegateTask.getEventName();
        String procInstId = delegateTask.getProcessInstanceId();
        String taskId = delegateTask.getId();
        String taskDefKey = delegateTask.getTaskDefinitionKey();
        String taskName = delegateTask.getName();
        String assignee = delegateTask.getAssignee();

        WkflProcessInfoPo po = wkflProcessInfoRepo.getByProcInstId(procInstId);
        if (po == null) {
            return;
        }

        switch (event) {
            case EVENTNAME_CREATE:
                po.setTaskId(taskId);
                po.setCurrentHandler(assignee);
                if (TaskDefKey.MAKER.getKey().equals(taskDefKey)) {
                    po.setMaker(assignee);
                } else {
                    po.setChecker(assignee);
                }
                po.setModifyTime(LocalDateTime.now());
                wkflProcessInfoRepo.updateByProcInstId(po);
                logger.info("任务创建: taskDefKey={}, taskId={}, assignee={}", taskDefKey, taskId, assignee);
                break;

            case EVENTNAME_ASSIGNMENT:
                po.setCurrentHandler(assignee);
                if (TaskDefKey.MAKER.getKey().equals(taskDefKey)) {
                    po.setMaker(assignee);
                } else {
                    po.setChecker(assignee);
                }
                po.setModifyTime(LocalDateTime.now());
                wkflProcessInfoRepo.updateByProcInstId(po);
                logger.info("任务签收: taskName={}, taskId={}, assignee={}", taskName, taskId, assignee);
                break;

            case EVENTNAME_COMPLETE:
                // maker 提交 → 进入待审批; checker 审批 → 根据 action 判定
                if (TaskDefKey.MAKER.getKey().equals(taskDefKey)) {
                    po.setStatus(ProcessStatus.PENDING);
                } else {
                    String action = (String) delegateTask.getVariable("action");
                    if ("return".equals(action)) {
                        po.setStatus(ProcessStatus.RETURNED);
                    } else if ("pass".equals(action)) {
                        po.setStatus(ProcessStatus.APPROVED);
                    } else if ("reject".equals(action)) {
                        po.setStatus(ProcessStatus.REJECTED);
                    }
                }
                po.setCurrentHandler(null);
                po.setModifyTime(LocalDateTime.now());
                wkflProcessInfoRepo.updateByProcInstId(po);
                logger.info("任务完成: taskDefKey={}, taskId={}", taskDefKey, taskId);
                break;

            default:
                break;
        }
    }

}
