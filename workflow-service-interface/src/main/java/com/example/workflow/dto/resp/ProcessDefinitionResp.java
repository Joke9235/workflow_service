package com.example.workflow.dto.resp;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProcessDefinitionResp {

    private String id;
    private String key;
    private String name;
    private Integer version;
    private String deploymentId;
}
