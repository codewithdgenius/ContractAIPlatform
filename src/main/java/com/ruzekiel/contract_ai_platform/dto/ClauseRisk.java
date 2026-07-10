package com.ruzekiel.contract_ai_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClauseRisk {
    private String clauseText;
    private String riskLevel;
    private String reason;
    private Integer lineNumber;
}
