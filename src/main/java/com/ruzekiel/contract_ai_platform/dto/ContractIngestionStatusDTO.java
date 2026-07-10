package com.ruzekiel.contract_ai_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractIngestionStatusDTO {
    private Long contractId;
    private Boolean completed;
    private Integer totalChunks;
    private Integer processedChunks;
    private String status;
    private String error;
}
