package com.financial.viewer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.financial.viewer.dto.CompanyInfo;
import com.financial.viewer.dto.FinancialData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class DartApiService {
    
    @Value("${dart.api.key}")
    private String apiKey;
    
    @Value("${dart.api.base-url}")
    private String baseUrl;
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 회사명으로 회사 정보 검색 (CORPCODE.xml 파일에서)
     */
    public List<CompanyInfo> searchCompany(String companyName) {
        log.info("[검색] 회사명: {}", companyName);
        
        List<CompanyInfo> results = new ArrayList<>();
        
        try {
            // 프로젝트 루트에 있는 CORPCODE.xml 찾기
            File xmlFile = new File("../CORPCODE.xml");
            if (!xmlFile.exists()) {
                // backend 폴더 안에서 실행될 경우
                xmlFile = new File("CORPCODE.xml");
            }
            if (!xmlFile.exists()) {
                log.error("[오류] CORPCODE.xml 파일을 찾을 수 없습니다.");
                return results;
            }
            
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(xmlFile);
            
            NodeList nodeList = document.getElementsByTagName("list");
            
            for (int i = 0; i < nodeList.getLength(); i++) {
                Element element = (Element) nodeList.item(i);
                
                String corpName = getTagValue("corp_name", element);
                
                // 회사명에 검색어가 포함되어 있으면 추가
                if (corpName != null && corpName.toLowerCase().contains(companyName.toLowerCase())) {
                    CompanyInfo info = new CompanyInfo();
                    info.setCorpCode(getTagValue("corp_code", element));
                    info.setCorpName(corpName);
                    info.setStockCode(getTagValue("stock_code", element));
                    info.setModifyDate(getTagValue("modify_date", element));
                    
                    results.add(info);
                    
                    // 최대 20개만 반환
                    if (results.size() >= 20) {
                        break;
                    }
                }
            }
            
            log.info("[결과] {}개 회사 검색됨", results.size());
            
        } catch (Exception e) {
            log.error("[오류] 회사 검색 중 오류 발생: {}", e.getMessage());
        }
        
        return results;
    }
    
    /**
     * OpenDART API로 재무제표 데이터 가져오기
     */
    public List<FinancialData> getFinancialStatement(String corpCode, String bsnsYear, String reprtCode) {
        log.info("[조회] 고유번호: {}, 사업연도: {}, 보고서코드: {}", corpCode, bsnsYear, reprtCode);
        
        try {
            String url = String.format("%s/fnlttSinglAcnt.json?crtfc_key=%s&corp_code=%s&bsns_year=%s&reprt_code=%s",
                    baseUrl, apiKey, corpCode, bsnsYear, reprtCode);
            
            log.debug("[API 호출] URL: {}", url.replace(apiKey, "****"));
            
            String response = restTemplate.getForObject(url, String.class);
            
            JsonNode root = objectMapper.readTree(response);
            String status = root.get("status").asText();
            
            if (!"000".equals(status)) {
                String message = root.get("message").asText();
                log.error("[API 오류] status: {}, message: {}", status, message);
                return new ArrayList<>();
            }
            
            JsonNode listNode = root.get("list");
            List<FinancialData> dataList = new ArrayList<>();
            
            if (listNode != null && listNode.isArray()) {
                for (JsonNode node : listNode) {
                    FinancialData data = objectMapper.treeToValue(node, FinancialData.class);
                    dataList.add(data);
                }
            }
            
            log.info("[성공] {}개 재무 데이터 조회됨", dataList.size());
            
            // 디버깅: 실제 데이터 확인
            if (!dataList.isEmpty()) {
                log.info("[데이터 샘플] 첫 번째 항목:");
                FinancialData sample = dataList.get(0);
                log.info("  - 계정명: {}", sample.getAccountNm());
                log.info("  - 재무제표구분(fsDiv): {}", sample.getFsDiv());
                log.info("  - 재무제표명(fsNm): {}", sample.getFsNm());
                log.info("  - 재무상태표/손익계산서(sjDiv): {}", sample.getSjDiv());
                log.info("  - 당기금액: {}", sample.getThstrmAmount());
                
                // 모든 계정명 출력
                log.info("[전체 계정명 목록]:");
                dataList.forEach(item -> log.info("  - {}", item.getAccountNm()));
            }
            
            return dataList;
            
        } catch (Exception e) {
            log.error("[오류] 재무제표 조회 중 오류 발생: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    private String getTagValue(String tag, Element element) {
        NodeList nodeList = element.getElementsByTagName(tag);
        if (nodeList.getLength() > 0) {
            return nodeList.item(0).getTextContent();
        }
        return "";
    }
}

