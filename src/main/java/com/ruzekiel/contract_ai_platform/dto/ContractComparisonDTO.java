package com.ruzekiel.contract_ai_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractComparisonDTO {
    private Long contract1Id;
    private Long contract2Id;
    private String contract1Summary;
    private String contract2Summary;
    private List<String> financialDifferences;
    private List<String> riskDifferences;
    private List<String> obligationDifferences;
    private List<String> terminationDifferences;
    private String recommendation;
    private String favorableContract;
}
