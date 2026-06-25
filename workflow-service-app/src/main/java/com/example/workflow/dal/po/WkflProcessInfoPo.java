package com.example.workflow.dal.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.workflow.constant.ProcessStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("wkfl_process_info")
public class WkflProcessInfoPo {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** Activiti 流程实例 ID */
    @TableField("proc_inst_id")
    private String procInstId;

    /** 流程定义 key */
    @TableField("proc_key")
    private String procKey;

    /** 状态 */
    private ProcessStatus status;

    /** 当前任务 ID */
    private String taskId;

    /** 发起时携带的业务数据(JSON) */
    private String bizData;

    /** 业务发起 ID(防止重复发起) */
    @TableField("biz_id")
    private String bizId;

    /** 发起人(maker) */
    private String maker;

    /** 审批人(checker，null 也会写入，重提后清空) */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String checker;

    /** 当前处理人(null 也会写入，maker 完成后清空) */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String currentHandler;

    /** 逻辑删除(maker cancel) */
    @TableLogic(value = "N", delval = "Y")
    private String deleteFlag;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 修改时间 */
    private LocalDateTime modifyTime;

    /** 创建人 */
    @TableField("create_by")
    private String createBy;

    /** 修改人 */
    @TableField("modify_by")
    private String modifyBy;
}
