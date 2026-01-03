package com.financial.viewer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class FinancialData {
    @JsonProperty("rcept_no")
    private String rceptNo;
    
    @JsonProperty("reprt_code")
    private String reprtCode;
    
    @JsonProperty("bsns_year")
    private String bsnsYear;
    
    @JsonProperty("corp_code")
    private String corpCode;
    
    @JsonProperty("stock_code")
    private String stockCode;
    
    @JsonProperty("fs_div")
    private String fsDiv; // CFS: 연결, OFS: 개별
    
    @JsonProperty("fs_nm")
    private String fsNm;
    
    @JsonProperty("sj_div")
    private String sjDiv; // BS: 재무상태표, IS: 손익계산서
    
    @JsonProperty("sj_nm")
    private String sjNm;
    
    @JsonProperty("account_nm")
    private String accountNm;
    
    @JsonProperty("thstrm_nm")
    private String thstrmNm;
    
    @JsonProperty("thstrm_dt")
    private String thstrmDt;
    
    @JsonProperty("thstrm_amount")
    private String thstrmAmount;
    
    @JsonProperty("thstrm_add_amount")
    private String thstrmAddAmount;
    
    @JsonProperty("frmtrm_nm")
    private String frmtrmNm;
    
    @JsonProperty("frmtrm_dt")
    private String frmtrmDt;
    
    @JsonProperty("frmtrm_amount")
    private String frmtrmAmount;
    
    @JsonProperty("frmtrm_add_amount")
    private String frmtrmAddAmount;
    
    @JsonProperty("bfefrmtrm_nm")
    private String bfefrmtrmNm;
    
    @JsonProperty("bfefrmtrm_dt")
    private String bfefrmtrmDt;
    
    @JsonProperty("bfefrmtrm_amount")
    private String bfefrmtrmAmount;
    
    @JsonProperty("ord")
    private String ord;
    
    @JsonProperty("currency")
    private String currency;
}



