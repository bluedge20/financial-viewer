package com.financial.viewer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyInfo {
    private String corpCode;
    private String corpName;
    private String stockCode;
    private String modifyDate;
}



