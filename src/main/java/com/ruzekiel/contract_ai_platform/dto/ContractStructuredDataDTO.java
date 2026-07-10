package com.ruzekiel.contract_ai_platform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractStructuredDataDTO {
    private LocalDate startDate;
    private LocalDate endDate;
    private String renewalType;
    private Double paymentAmount;
    private String currency;
    private Integer terminationNoticeDays;
    private String jurisdiction;
    private String governingLaw;
    private List<String> parties;
    private List<String> keyObligations;
}
