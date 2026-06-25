-- workflow.ACT_EVT_LOG definition

CREATE TABLE `ACT_EVT_LOG`
(
    `log_nr_`       bigint       NOT NULL AUTO_INCREMENT,
    `type_`         varchar(64)  DEFAULT NULL,
    `proc_def_id_`  varchar(64)  DEFAULT NULL,
    `proc_inst_id_` varchar(64)  DEFAULT NULL,
    `execution_id_` varchar(64)  DEFAULT NULL,
    `task_id_`      varchar(64)  DEFAULT NULL,
    `time_stamp_`   timestamp(3) NOT NULL,
    `user_id_`      varchar(255) DEFAULT NULL,
    `data_`         longblob,
    `lock_owner_`   varchar(255) DEFAULT NULL,
    `lock_time_`    timestamp(3) NULL DEFAULT NULL,
    `is_processed_` tinyint      DEFAULT '0',
    PRIMARY KEY (`log_nr_`)
) ENGINE=InnoDB;


-- workflow.ACT_GE_PROPERTY definition

CREATE TABLE `ACT_GE_PROPERTY`
(
    `name_`  varchar(64) NOT NULL,
    `value_` varchar(300) DEFAULT NULL,
    `rev_`   int          DEFAULT NULL,
    PRIMARY KEY (`name_`)
) ENGINE=InnoDB;

INSERT INTO ACT_GE_PROPERTY (NAME_, VALUE_, REV_)
VALUES ('next.dbid', '2501', 2);
INSERT INTO ACT_GE_PROPERTY (NAME_, VALUE_, REV_)
VALUES ('schema.history', 'create(5.22.0.0)', 1);
INSERT INTO ACT_GE_PROPERTY (NAME_, VALUE_, REV_)
VALUES ('schema.version', '5.22.0.0', 1);


-- workflow.ACT_HI_ACTINST definition

CREATE TABLE `ACT_HI_ACTINST`
(
    `id_`                varchar(64)  NOT NULL,
    `proc_def_id_`       varchar(64)  NOT NULL,
    `proc_inst_id_`      varchar(64)  NOT NULL,
    `execution_id_`      varchar(64)  NOT NULL,
    `ACT_ID_`            varchar(255) NOT NULL,
    `task_id_`           varchar(64)  DEFAULT NULL,
    `call_proc_inst_id_` varchar(64)  DEFAULT NULL,
    `ACT_NAME_`          varchar(255) DEFAULT NULL,
    `ACT_TYPE_`          varchar(255) NOT NULL,
    `assignee_`          varchar(255) DEFAULT NULL,
    `start_time_`        datetime(3) NOT NULL,
    `end_time_`          datetime(3) DEFAULT NULL,
    `duration_`          bigint       DEFAULT NULL,
    `tenant_id_`         varchar(255) DEFAULT '',
    PRIMARY KEY (`id_`),
    KEY                  `ACT_IDX_HI_ACT_INST_START` (`start_time_`),
    KEY                  `ACT_IDX_HI_ACT_INST_END` (`end_time_`),
    KEY                  `ACT_IDX_HI_ACT_INST_PROCINST` (`proc_inst_id_`,`ACT_ID_`),
    KEY                  `ACT_IDX_HI_ACT_INST_EXEC` (`execution_id_`,`ACT_ID_`)
) ENGINE=InnoDB;


-- workflow.ACT_HI_ATTACHMENT definition

CREATE TABLE `ACT_HI_ATTACHMENT`
(
    `id_`           varchar(64) NOT NULL,
    `rev_`          int           DEFAULT NULL,
    `user_id_`      varchar(255)  DEFAULT NULL,
    `name_`         varchar(255)  DEFAULT NULL,
    `description_`  varchar(4000) DEFAULT NULL,
    `type_`         varchar(255)  DEFAULT NULL,
    `task_id_`      varchar(64)   DEFAULT NULL,
    `proc_inst_id_` varchar(64)   DEFAULT NULL,
    `url_`          varchar(4000) DEFAULT NULL,
    `content_id_`   varchar(64)   DEFAULT NULL,
    `time_`         datetime(3) DEFAULT NULL,
    PRIMARY KEY (`id_`)
) ENGINE=InnoDB;


-- workflow.ACT_HI_COMMENT definition

CREATE TABLE `ACT_HI_COMMENT`
(
    `id_`           varchar(64) NOT NULL,
    `type_`         varchar(255)  DEFAULT NULL,
    `time_`         datetime(3) NOT NULL,
    `user_id_`      varchar(255)  DEFAULT NULL,
    `task_id_`      varchar(64)   DEFAULT NULL,
    `proc_inst_id_` varchar(64)   DEFAULT NULL,
    `action_`       varchar(255)  DEFAULT NULL,
    `message_`      varchar(4000) DEFAULT NULL,
    `full_msg_`     longblob,
    PRIMARY KEY (`id_`)
) ENGINE=InnoDB;


-- workflow.ACT_HI_DETAIL definition

CREATE TABLE `ACT_HI_DETAIL`
(
    `id_`           varchar(64)  NOT NULL,
    `type_`         varchar(255) NOT NULL,
    `proc_inst_id_` varchar(64)   DEFAULT NULL,
    `execution_id_` varchar(64)   DEFAULT NULL,
    `task_id_`      varchar(64)   DEFAULT NULL,
    `ACT_INST_ID_`  varchar(64)   DEFAULT NULL,
    `name_`         varchar(255) NOT NULL,
    `var_type_`     varchar(255)  DEFAULT NULL,
    `rev_`          int           DEFAULT NULL,
    `time_`         datetime(3) NOT NULL,
    `bytearray_id_` varchar(64)   DEFAULT NULL,
    `double_` double DEFAULT NULL,
    `long_`         bigint        DEFAULT NULL,
    `text_`         varchar(4000) DEFAULT NULL,
    `text2_`        varchar(4000) DEFAULT NULL,
    PRIMARY KEY (`id_`),
    KEY             `ACT_IDX_HI_DETAIL_PROC_INST` (`proc_inst_id_`),
    KEY             `ACT_IDX_HI_DETAIL_ACT_INST` (`ACT_INST_ID_`),
    KEY             `ACT_IDX_HI_DETAIL_TIME` (`time_`),
    KEY             `ACT_IDX_HI_DETAIL_NAME` (`name_`),
    KEY             `ACT_IDX_HI_DETAIL_TASK_ID` (`task_id_`)
) ENGINE=InnoDB;


-- workflow.ACT_HI_IDENTITYLINK definition

CREATE TABLE `ACT_HI_IDENTITYLINK`
(
    `id_`           varchar(64) NOT NULL,
    `group_id_`     varchar(255) DEFAULT NULL,
    `type_`         varchar(255) DEFAULT NULL,
    `user_id_`      varchar(255) DEFAULT NULL,
    `task_id_`      varchar(64)  DEFAULT NULL,
    `proc_inst_id_` varchar(64)  DEFAULT NULL,
    PRIMARY KEY (`id_`),
    KEY             `ACT_IDX_HI_IDENT_LNK_USER` (`user_id_`),
    KEY             `ACT_IDX_HI_IDENT_LNK_TASK` (`task_id_`),
    KEY             `ACT_IDX_HI_IDENT_LNK_PROCINST` (`proc_inst_id_`)
) ENGINE=InnoDB;


-- workflow.ACT_HI_PROCINST definition

CREATE TABLE `ACT_HI_PROCINST`
(
    `id_`                        varchar(64) NOT NULL,
    `proc_inst_id_`              varchar(64) NOT NULL,
    `business_key_`              varchar(255)  DEFAULT NULL,
    `proc_def_id_`               varchar(64) NOT NULL,
    `start_time_`                datetime(3) NOT NULL,
    `end_time_`                  datetime(3) DEFAULT NULL,
    `duration_`                  bigint        DEFAULT NULL,
    `start_user_id_`             varchar(255)  DEFAULT NULL,
    `START_ACT_ID_`              varchar(255)  DEFAULT NULL,
    `END_ACT_ID_`                varchar(255)  DEFAULT NULL,
    `super_process_instance_id_` varchar(64)   DEFAULT NULL,
    `delete_reason_`             varchar(4000) DEFAULT NULL,
    `tenant_id_`                 varchar(255)  DEFAULT '',
    `name_`                      varchar(255)  DEFAULT NULL,
    PRIMARY KEY (`id_`),
    UNIQUE KEY `proc_inst_id_` (`proc_inst_id_`),
    KEY                          `ACT_IDX_HI_PRO_INST_END` (`end_time_`),
    KEY                          `ACT_IDX_HI_PRO_I_BUSKEY` (`business_key_`)
) ENGINE=InnoDB;


-- workflow.ACT_HI_TASKINST definition

CREATE TABLE `ACT_HI_TASKINST`
(
    `id_`             varchar(64) NOT NULL,
    `proc_def_id_`    varchar(64)   DEFAULT NULL,
    `task_def_key_`   varchar(255)  DEFAULT NULL,
    `proc_inst_id_`   varchar(64)   DEFAULT NULL,
    `execution_id_`   varchar(64)   DEFAULT NULL,
    `name_`           varchar(255)  DEFAULT NULL,
    `parent_task_id_` varchar(64)   DEFAULT NULL,
    `description_`    varchar(4000) DEFAULT NULL,
    `owner_`          varchar(255)  DEFAULT NULL,
    `assignee_`       varchar(255)  DEFAULT NULL,
    `start_time_`     datetime(3) NOT NULL,
    `claim_time_`     datetime(3) DEFAULT NULL,
    `end_time_`       datetime(3) DEFAULT NULL,
    `duration_`       bigint        DEFAULT NULL,
    `delete_reason_`  varchar(4000) DEFAULT NULL,
    `priority_`       int           DEFAULT NULL,
    `due_date_`       datetime(3) DEFAULT NULL,
    `form_key_`       varchar(255)  DEFAULT NULL,
    `category_`       varchar(255)  DEFAULT NULL,
    `tenant_id_`      varchar(255)  DEFAULT '',
    PRIMARY KEY (`id_`),
    KEY               `ACT_IDX_HI_TASK_INST_PROCINST` (`proc_inst_id_`)
) ENGINE=InnoDB;


-- workflow.ACT_HI_VARINST definition

CREATE TABLE `ACT_HI_VARINST`
(
    `id_`                varchar(64)  NOT NULL,
    `proc_inst_id_`      varchar(64)   DEFAULT NULL,
    `execution_id_`      varchar(64)   DEFAULT NULL,
    `task_id_`           varchar(64)   DEFAULT NULL,
    `name_`              varchar(255) NOT NULL,
    `var_type_`          varchar(100)  DEFAULT NULL,
    `rev_`               int           DEFAULT NULL,
    `bytearray_id_`      varchar(64)   DEFAULT NULL,
    `double_` double DEFAULT NULL,
    `long_`              bigint        DEFAULT NULL,
    `text_`              varchar(4000) DEFAULT NULL,
    `text2_`             varchar(4000) DEFAULT NULL,
    `create_time_`       datetime(3) DEFAULT NULL,
    `last_updated_time_` datetime(3) DEFAULT NULL,
    PRIMARY KEY (`id_`),
    KEY                  `ACT_IDX_HI_PROCVAR_PROC_INST` (`proc_inst_id_`),
    KEY                  `ACT_IDX_HI_PROCVAR_NAME_TYPE` (`name_`,`var_type_`),
    KEY                  `ACT_IDX_HI_PROCVAR_TASK_ID` (`task_id_`)
) ENGINE=InnoDB;


-- workflow.ACT_RE_DEPLOYMENT definition

CREATE TABLE `ACT_RE_DEPLOYMENT`
(
    `id_`          varchar(64) NOT NULL,
    `name_`        varchar(255) DEFAULT NULL,
    `category_`    varchar(255) DEFAULT NULL,
    `tenant_id_`   varchar(255) DEFAULT '',
    `deploy_time_` timestamp(3) NULL DEFAULT NULL,
    PRIMARY KEY (`id_`)
) ENGINE=InnoDB;


-- workflow.ACT_RE_PROCDEF definition

CREATE TABLE `ACT_RE_PROCDEF`
(
    `id_`                     varchar(64)  NOT NULL,
    `rev_`                    int           DEFAULT NULL,
    `category_`               varchar(255)  DEFAULT NULL,
    `name_`                   varchar(255)  DEFAULT NULL,
    `key_`                    varchar(255) NOT NULL,
    `version_`                int          NOT NULL,
    `deployment_id_`          varchar(64)   DEFAULT NULL,
    `resource_name_`          varchar(4000) DEFAULT NULL,
    `dgrm_resource_name_`     varchar(4000) DEFAULT NULL,
    `description_`            varchar(4000) DEFAULT NULL,
    `has_start_form_key_`     tinyint       DEFAULT NULL,
    `has_graphical_notation_` tinyint       DEFAULT NULL,
    `suspension_state_`       int           DEFAULT NULL,
    `tenant_id_`              varchar(255)  DEFAULT '',
    PRIMARY KEY (`id_`),
    UNIQUE KEY `ACT_UNIQ_PROCDEF` (`key_`,`version_`,`tenant_id_`)
) ENGINE=InnoDB;


-- workflow.ACT_GE_BYTEARRAY definition

CREATE TABLE `ACT_GE_BYTEARRAY`
(
    `id_`            varchar(64) NOT NULL,
    `rev_`           int          DEFAULT NULL,
    `name_`          varchar(255) DEFAULT NULL,
    `deployment_id_` varchar(64)  DEFAULT NULL,
    `bytes_`         longblob,
    `generated_`     tinyint      DEFAULT NULL,
    PRIMARY KEY (`id_`),
    KEY              `ACT_FK_BYTEARR_DEPL` (`deployment_id_`),
    CONSTRAINT `ACT_FK_BYTEARR_DEPL` FOREIGN KEY (`deployment_id_`) REFERENCES `ACT_RE_DEPLOYMENT` (`id_`)
) ENGINE=InnoDB;


-- workflow.ACT_PROCDEF_INFO definition

CREATE TABLE `ACT_PROCDEF_INFO`
(
    `id_`           varchar(64) NOT NULL,
    `proc_def_id_`  varchar(64) NOT NULL,
    `rev_`          int         DEFAULT NULL,
    `info_json_id_` varchar(64) DEFAULT NULL,
    PRIMARY KEY (`id_`),
    UNIQUE KEY `ACT_UNIQ_INFO_PROCDEF` (`proc_def_id_`),
    KEY             `ACT_IDX_INFO_PROCDEF` (`proc_def_id_`),
    KEY             `ACT_FK_INFO_JSON_BA` (`info_json_id_`),
    CONSTRAINT `ACT_FK_INFO_JSON_BA` FOREIGN KEY (`info_json_id_`) REFERENCES `ACT_GE_BYTEARRAY` (`id_`),
    CONSTRAINT `ACT_FK_INFO_PROCDEF` FOREIGN KEY (`proc_def_id_`) REFERENCES `ACT_RE_PROCDEF` (`id_`)
) ENGINE=InnoDB;


-- workflow.ACT_RE_MODEL definition

CREATE TABLE `ACT_RE_MODEL`
(
    `id_`                           varchar(64) NOT NULL,
    `rev_`                          int           DEFAULT NULL,
    `name_`                         varchar(255)  DEFAULT NULL,
    `key_`                          varchar(255)  DEFAULT NULL,
    `category_`                     varchar(255)  DEFAULT NULL,
    `create_time_`                  timestamp(3) NULL DEFAULT NULL,
    `last_update_time_`             timestamp(3) NULL DEFAULT NULL,
    `version_`                      int           DEFAULT NULL,
    `meta_info_`                    varchar(4000) DEFAULT NULL,
    `deployment_id_`                varchar(64)   DEFAULT NULL,
    `editor_source_value_id_`       varchar(64)   DEFAULT NULL,
    `editor_source_extra_value_id_` varchar(64)   DEFAULT NULL,
    `tenant_id_`                    varchar(255)  DEFAULT '',
    PRIMARY KEY (`id_`),
    KEY                             `ACT_FK_MODEL_SOURCE` (`editor_source_value_id_`),
    KEY                             `ACT_FK_MODEL_SOURCE_EXTRA` (`editor_source_extra_value_id_`),
    KEY                             `ACT_FK_MODEL_DEPLOYMENT` (`deployment_id_`),
    CONSTRAINT `ACT_FK_MODEL_DEPLOYMENT` FOREIGN KEY (`deployment_id_`) REFERENCES `ACT_RE_DEPLOYMENT` (`id_`),
    CONSTRAINT `ACT_FK_MODEL_SOURCE` FOREIGN KEY (`editor_source_value_id_`) REFERENCES `ACT_GE_BYTEARRAY` (`id_`),
    CONSTRAINT `ACT_FK_MODEL_SOURCE_EXTRA` FOREIGN KEY (`editor_source_extra_value_id_`) REFERENCES `ACT_GE_BYTEARRAY` (`id_`)
) ENGINE=InnoDB;


-- workflow.ACT_RU_EXECUTION definition

CREATE TABLE `ACT_RU_EXECUTION`
(
    `id_`               varchar(64) NOT NULL,
    `rev_`              int          DEFAULT NULL,
    `proc_inst_id_`     varchar(64)  DEFAULT NULL,
    `business_key_`     varchar(255) DEFAULT NULL,
    `parent_id_`        varchar(64)  DEFAULT NULL,
    `proc_def_id_`      varchar(64)  DEFAULT NULL,
    `super_exec_`       varchar(64)  DEFAULT NULL,
    `ACT_ID_`           varchar(255) DEFAULT NULL,
    `is_active_`        tinyint      DEFAULT NULL,
    `is_concurrent_`    tinyint      DEFAULT NULL,
    `is_scope_`         tinyint      DEFAULT NULL,
    `is_event_scope_`   tinyint      DEFAULT NULL,
    `suspension_state_` int          DEFAULT NULL,
    `cached_ent_state_` int          DEFAULT NULL,
    `tenant_id_`        varchar(255) DEFAULT '',
    `name_`             varchar(255) DEFAULT NULL,
    `lock_time_`        timestamp(3) NULL DEFAULT NULL,
    PRIMARY KEY (`id_`),
    KEY                 `ACT_IDX_EXEC_BUSKEY` (`business_key_`),
    KEY                 `ACT_FK_EXE_PROCINST` (`proc_inst_id_`),
    KEY                 `ACT_FK_EXE_PARENT` (`parent_id_`),
    KEY                 `ACT_FK_EXE_SUPER` (`super_exec_`),
    KEY                 `ACT_FK_EXE_PROCDEF` (`proc_def_id_`),
    CONSTRAINT `ACT_FK_EXE_PARENT` FOREIGN KEY (`parent_id_`) REFERENCES `ACT_RU_EXECUTION` (`id_`),
    CONSTRAINT `ACT_FK_EXE_PROCDEF` FOREIGN KEY (`proc_def_id_`) REFERENCES `ACT_RE_PROCDEF` (`id_`),
    CONSTRAINT `ACT_FK_EXE_PROCINST` FOREIGN KEY (`proc_inst_id_`) REFERENCES `ACT_RU_EXECUTION` (`id_`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `ACT_FK_EXE_SUPER` FOREIGN KEY (`super_exec_`) REFERENCES `ACT_RU_EXECUTION` (`id_`)
) ENGINE=InnoDB;


-- workflow.ACT_RU_JOB definition

CREATE TABLE `ACT_RU_JOB`
(
    `id_`                  varchar(64)  NOT NULL,
    `rev_`                 int           DEFAULT NULL,
    `type_`                varchar(255) NOT NULL,
    `lock_exp_time_`       timestamp(3) NULL DEFAULT NULL,
    `lock_owner_`          varchar(255)  DEFAULT NULL,
    `exclusive_`           tinyint(1) DEFAULT NULL,
    `execution_id_`        varchar(64)   DEFAULT NULL,
    `process_instance_id_` varchar(64)   DEFAULT NULL,
    `proc_def_id_`         varchar(64)   DEFAULT NULL,
    `retries_`             int           DEFAULT NULL,
    `exception_stack_id_`  varchar(64)   DEFAULT NULL,
    `exception_msg_`       varchar(4000) DEFAULT NULL,
    `duedate_`             timestamp(3) NULL DEFAULT NULL,
    `repeat_`              varchar(255)  DEFAULT NULL,
    `handler_type_`        varchar(255)  DEFAULT NULL,
    `handler_cfg_`         varchar(4000) DEFAULT NULL,
    `tenant_id_`           varchar(255)  DEFAULT '',
    PRIMARY KEY (`id_`),
    KEY                    `ACT_FK_JOB_EXCEPTION` (`exception_stack_id_`),
    CONSTRAINT `ACT_FK_JOB_EXCEPTION` FOREIGN KEY (`exception_stack_id_`) REFERENCES `ACT_GE_BYTEARRAY` (`id_`)
) ENGINE=InnoDB;


-- workflow.ACT_RU_TASK definition

CREATE TABLE `ACT_RU_TASK`
(
    `id_`               varchar(64) NOT NULL,
    `rev_`              int           DEFAULT NULL,
    `execution_id_`     varchar(64)   DEFAULT NULL,
    `proc_inst_id_`     varchar(64)   DEFAULT NULL,
    `proc_def_id_`      varchar(64)   DEFAULT NULL,
    `name_`             varchar(255)  DEFAULT NULL,
    `parent_task_id_`   varchar(64)   DEFAULT NULL,
    `description_`      varchar(4000) DEFAULT NULL,
    `task_def_key_`     varchar(255)  DEFAULT NULL,
    `owner_`            varchar(255)  DEFAULT NULL,
    `assignee_`         varchar(255)  DEFAULT NULL,
    `delegation_`       varchar(64)   DEFAULT NULL,
    `priority_`         int           DEFAULT NULL,
    `create_time_`      timestamp(3) NULL DEFAULT NULL,
    `due_date_`         datetime(3) DEFAULT NULL,
    `category_`         varchar(255)  DEFAULT NULL,
    `suspension_state_` int           DEFAULT NULL,
    `tenant_id_`        varchar(255)  DEFAULT '',
    `form_key_`         varchar(255)  DEFAULT NULL,
    PRIMARY KEY (`id_`),
    KEY                 `ACT_IDX_TASK_CREATE` (`create_time_`),
    KEY                 `ACT_FK_TASK_EXE` (`execution_id_`),
    KEY                 `ACT_FK_TASK_PROCINST` (`proc_inst_id_`),
    KEY                 `ACT_FK_TASK_PROCDEF` (`proc_def_id_`),
    CONSTRAINT `ACT_FK_TASK_EXE` FOREIGN KEY (`execution_id_`) REFERENCES `ACT_RU_EXECUTION` (`id_`),
    CONSTRAINT `ACT_FK_TASK_PROCDEF` FOREIGN KEY (`proc_def_id_`) REFERENCES `ACT_RE_PROCDEF` (`id_`),
    CONSTRAINT `ACT_FK_TASK_PROCINST` FOREIGN KEY (`proc_inst_id_`) REFERENCES `ACT_RU_EXECUTION` (`id_`)
) ENGINE=InnoDB;


-- workflow.ACT_RU_VARIABLE definition

CREATE TABLE `ACT_RU_VARIABLE`
(
    `id_`           varchar(64)  NOT NULL,
    `rev_`          int           DEFAULT NULL,
    `type_`         varchar(255) NOT NULL,
    `name_`         varchar(255) NOT NULL,
    `execution_id_` varchar(64)   DEFAULT NULL,
    `proc_inst_id_` varchar(64)   DEFAULT NULL,
    `task_id_`      varchar(64)   DEFAULT NULL,
    `bytearray_id_` varchar(64)   DEFAULT NULL,
    `double_` double DEFAULT NULL,
    `long_`         bigint        DEFAULT NULL,
    `text_`         varchar(4000) DEFAULT NULL,
    `text2_`        varchar(4000) DEFAULT NULL,
    PRIMARY KEY (`id_`),
    KEY             `ACT_IDX_VARIABLE_TASK_ID` (`task_id_`),
    KEY             `ACT_FK_VAR_EXE` (`execution_id_`),
    KEY             `ACT_FK_VAR_PROCINST` (`proc_inst_id_`),
    KEY             `ACT_FK_VAR_BYTEARRAY` (`bytearray_id_`),
    CONSTRAINT `ACT_FK_VAR_BYTEARRAY` FOREIGN KEY (`bytearray_id_`) REFERENCES `ACT_GE_BYTEARRAY` (`id_`),
    CONSTRAINT `ACT_FK_VAR_EXE` FOREIGN KEY (`execution_id_`) REFERENCES `ACT_RU_EXECUTION` (`id_`),
    CONSTRAINT `ACT_FK_VAR_PROCINST` FOREIGN KEY (`proc_inst_id_`) REFERENCES `ACT_RU_EXECUTION` (`id_`)
) ENGINE=InnoDB;


-- workflow.ACT_RU_EVENT_SUBSCR definition

CREATE TABLE `ACT_RU_EVENT_SUBSCR`
(
    `id_`            varchar(64)  NOT NULL,
    `rev_`           int                   DEFAULT NULL,
    `event_type_`    varchar(255) NOT NULL,
    `event_name_`    varchar(255)          DEFAULT NULL,
    `execution_id_`  varchar(64)           DEFAULT NULL,
    `proc_inst_id_`  varchar(64)           DEFAULT NULL,
    `activity_id_`   varchar(64)           DEFAULT NULL,
    `configuration_` varchar(255)          DEFAULT NULL,
    `created_`       timestamp(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    `proc_def_id_`   varchar(64)           DEFAULT NULL,
    `tenant_id_`     varchar(255)          DEFAULT '',
    PRIMARY KEY (`id_`),
    KEY              `ACT_IDX_EVENT_SUBSCR_CONFIG_` (`configuration_`),
    KEY              `ACT_FK_EVENT_EXEC` (`execution_id_`),
    CONSTRAINT `ACT_FK_EVENT_EXEC` FOREIGN KEY (`execution_id_`) REFERENCES `ACT_RU_EXECUTION` (`id_`)
) ENGINE=InnoDB;


-- workflow.ACT_RU_IDENTITYLINK definition

CREATE TABLE `ACT_RU_IDENTITYLINK`
(
    `id_`           varchar(64) NOT NULL,
    `rev_`          int          DEFAULT NULL,
    `group_id_`     varchar(255) DEFAULT NULL,
    `type_`         varchar(255) DEFAULT NULL,
    `user_id_`      varchar(255) DEFAULT NULL,
    `task_id_`      varchar(64)  DEFAULT NULL,
    `proc_inst_id_` varchar(64)  DEFAULT NULL,
    `proc_def_id_`  varchar(64)  DEFAULT NULL,
    PRIMARY KEY (`id_`),
    KEY             `ACT_IDX_IDENT_LNK_USER` (`user_id_`),
    KEY             `ACT_IDX_IDENT_LNK_GROUP` (`group_id_`),
    KEY             `ACT_IDX_ATHRZ_PROCEDEF` (`proc_def_id_`),
    KEY             `ACT_FK_TSKASS_TASK` (`task_id_`),
    KEY             `ACT_FK_IDL_PROCINST` (`proc_inst_id_`),
    CONSTRAINT `ACT_FK_ATHRZ_PROCEDEF` FOREIGN KEY (`proc_def_id_`) REFERENCES `ACT_RE_PROCDEF` (`id_`),
    CONSTRAINT `ACT_FK_IDL_PROCINST` FOREIGN KEY (`proc_inst_id_`) REFERENCES `ACT_RU_EXECUTION` (`id_`),
    CONSTRAINT `ACT_FK_TSKASS_TASK` FOREIGN KEY (`task_id_`) REFERENCES `ACT_RU_TASK` (`id_`)
) ENGINE=InnoDB;