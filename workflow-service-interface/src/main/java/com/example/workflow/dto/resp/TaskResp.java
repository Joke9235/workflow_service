package com.example.workflow.dto.resp;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TaskResp {

    private String id;
    private String name;
    private String assignee;
    private String processInstanceId;
    private LocalDateTime createTime;
}
