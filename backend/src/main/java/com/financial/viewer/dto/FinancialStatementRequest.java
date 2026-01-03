package com.financial.viewer.dto;

import lombok.Data;

@Data
public class FinancialStatementRequest {
    private String corpCode;
    private String bsnsYear;
    private String reprtCode; // 11011: 사업보고서, 11012: 반기, 11013: 1분기, 11014: 3분기
}



