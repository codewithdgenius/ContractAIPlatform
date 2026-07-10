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
public class ContractAnswerDTO {
    private String answer;
    private List<String> relevantChunks;
    private Boolean answerFound;
    private Double confidence;
}
