package com.example.workflow.dto.req;

import lombok.Data;

@Data
public class TaskListReq {

    /** 受理人，为空则查全部 */
    private String assignee;
}
