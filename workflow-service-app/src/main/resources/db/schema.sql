-- 工作流实例记录表
CREATE TABLE IF NOT EXISTS `wkfl_process_info` (
    `id`               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `proc_inst_id`     VARCHAR(64)  NOT NULL                COMMENT 'Activiti 流程实例 ID',
    `proc_key`         VARCHAR(64)  NOT NULL                COMMENT '流程定义 key',
    `status`           TINYINT      NOT NULL                COMMENT '状态: 0-待审批 1-通过 2-拒绝 3-退回 4-取消',
    `task_id`          VARCHAR(64)                           COMMENT '当前任务 ID',
    `biz_data`         TEXT                                  COMMENT '业务数据(JSON)',
    `biz_id`           VARCHAR(64)                           COMMENT '业务发起 ID(防重)',
    `maker`        VARCHAR(64)                           COMMENT '申请人',
    `checker`         VARCHAR(64)                           COMMENT '审批人',
    `current_handler`  VARCHAR(64)                           COMMENT '当前处理人',
    `delete_flag`      CHAR(1)      NOT NULL DEFAULT 'N'    COMMENT '逻辑删除: N-正常 Y-软删除',
    `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `modify_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    `create_by`        VARCHAR(64)                           COMMENT '创建人',
    `modify_by`        VARCHAR(64)                           COMMENT '修改人',
    PRIMARY KEY (`id`),
    INDEX `idx_proc_inst_id` (`proc_inst_id`),
    INDEX `idx_biz_id`       (`biz_id`),
    INDEX `idx_status`       (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作流实例记录表';
