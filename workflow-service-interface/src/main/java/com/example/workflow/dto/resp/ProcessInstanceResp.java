package com.example.workflow.dto.resp;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProcessInstanceResp {

    private String id;
    private String processDefinitionId;
    private String processDefinitionKey;
}
