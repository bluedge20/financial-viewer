package com.financial.viewer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class GeminiService {
    
    @Value("${gemini.api.key:}")
    private String apiKey;
    
    // 사용 가능한 모델 목록 (우선순위 순 - 최신 모델 우선)
    private static final String[] AVAILABLE_MODELS = {
        "gemini-2.5-flash",     // 최신 빠른 모델 (2024)
        "gemini-2.5-pro",        // 최신 프로 모델 (2024)
        "gemini-2.0-flash",      // Gemini 2.0 Flash
        "gemini-pro",            // 기본 모델 (구버전)
        "gemini-1.5-pro",        // 1.5 프로 모델 (구버전)
        "gemini-1.5-flash"       // 1.5 빠른 모델 (구버전)
    };
    
    // API 버전 (v1beta 우선, v1은 일부 모델에서 지원 안 될 수 있음)
    private static final String[] API_VERSIONS = {"v1beta", "v1"};
    
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 사용 가능한 모델 목록 조회 (디버깅용)
     */
    public String getAvailableModels() {
        if (apiKey == null || apiKey.isEmpty()) {
            return "API 키가 설정되지 않았습니다.";
        }
        
        try {
            String url = "https://generativelanguage.googleapis.com/v1/models?key=" + apiKey;
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return response.getBody();
        } catch (Exception e) {
            return "모델 목록 조회 실패: " + e.getMessage();
        }
    }
    
    /**
     * 재무제표 데이터를 기반으로 Gemini AI로 쉽게 설명받기
     */
    public String explainFinancialStatement(String companyName, String year, String reportType, String financialDataJson) {
        if (apiKey == null || apiKey.isEmpty()) {
            log.warn("[경고] Gemini API 키가 설정되지 않았습니다.");
            return "Gemini API 키가 설정되지 않아 설명을 생성할 수 없습니다. application.properties에 gemini.api.key를 설정해주세요.";
        }
        
        try {
            // 프롬프트 생성
            String prompt = createPrompt(companyName, year, reportType, financialDataJson);
            
            // Gemini API 요청 생성
            Map<String, Object> requestBody = new HashMap<>();
            Map<String, Object> content = new HashMap<>();
            Map<String, Object> part = new HashMap<>();
            part.put("text", prompt);
            
            content.put("parts", new Object[]{part});
            requestBody.put("contents", new Object[]{content});
            
            // HTTP 헤더 설정
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // 여러 모델과 API 버전을 시도
            Exception lastException = null;
            String lastError = null;
            
            for (String apiVersion : API_VERSIONS) {
                for (String model : AVAILABLE_MODELS) {
                    try {
                        String url = String.format(
                            "https://generativelanguage.googleapis.com/%s/models/%s:generateContent?key=%s",
                            apiVersion, model, apiKey
                        );
                        
                        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
                        
                        log.info("[Gemini] API 호출 시도 - 모델: {}, 버전: {}", model, apiVersion);
                        ResponseEntity<String> response = restTemplate.exchange(
                                url,
                                HttpMethod.POST,
                                request,
                                String.class
                        );
                        
                        // 응답 파싱
                        JsonNode responseJson = objectMapper.readTree(response.getBody());
                        
                        // 에러 응답 확인
                        if (responseJson.has("error")) {
                            JsonNode error = responseJson.get("error");
                            String errorMessage = error.has("message") ? error.get("message").asText() : "알 수 없는 오류";
                            String errorCode = error.has("code") ? String.valueOf(error.get("code").asInt()) : "UNKNOWN";
                            log.warn("[Gemini] 모델 {} (버전 {}) 실패 - 코드: {}, 메시지: {}", model, apiVersion, errorCode, errorMessage);
                            lastError = errorMessage;
                            continue; // 다음 모델 시도
                        }
                        
                        JsonNode candidates = responseJson.get("candidates");
                        
                        if (candidates != null && candidates.isArray() && candidates.size() > 0) {
                            JsonNode contentNode = candidates.get(0).get("content");
                            if (contentNode != null) {
                                JsonNode parts = contentNode.get("parts");
                                if (parts != null && parts.isArray() && parts.size() > 0) {
                                    String explanation = parts.get(0).get("text").asText();
                                    log.info("[Gemini] 설명 생성 완료 (모델: {}, 버전: {}, 길이: {}자)", model, apiVersion, explanation.length());
                                    return explanation;
                                }
                            }
                        }
                        
                        log.warn("[Gemini] 모델 {} (버전 {}) 응답에서 텍스트를 찾을 수 없습니다.", model, apiVersion);
                        
                    } catch (Exception e) {
                        log.warn("[Gemini] 모델 {} (버전 {}) 호출 실패: {}", model, apiVersion, e.getMessage());
                        lastException = e;
                        continue; // 다음 모델 시도
                    }
                }
            }
            
            // 모든 모델 시도 실패
            String errorMsg = lastError != null ? lastError : (lastException != null ? lastException.getMessage() : "모든 모델 시도 실패");
            log.error("[Gemini] 모든 모델 시도 실패. 마지막 오류: {}", errorMsg);
            return "Gemini API 호출에 실패했습니다. 사용 가능한 모델을 찾을 수 없습니다. 오류: " + errorMsg;
            
        } catch (Exception e) {
            log.error("[오류] Gemini API 호출 실패: {}", e.getMessage(), e);
            return "재무제표 설명을 생성하는 중 오류가 발생했습니다: " + e.getMessage();
        }
    }
    
    /**
     * 재무제표 설명을 위한 프롬프트 생성
     */
    private String createPrompt(String companyName, String year, String reportType, String financialDataJson) {
        String reportTypeName = switch (reportType) {
            case "11011" -> "사업보고서";
            case "11012" -> "반기보고서";
            case "11013" -> "1분기보고서";
            case "11014" -> "3분기보고서";
            default -> "보고서";
        };
        
        return String.format("""
            다음은 %s의 %s년 %s 재무제표 데이터입니다.
            
            이 재무제표를 일반인도 쉽게 이해할 수 있도록 다음 형식으로 설명해주세요:
            
            1. **회사 개요**: 회사명과 보고 기간
            2. **핵심 재무 지표**: 가장 중요한 숫자 3-5개를 선별하여 설명
            3. **재무 상태 요약**: 자산, 부채, 자본의 전반적인 상태를 쉽게 설명
            4. **손익 요약**: 매출, 영업이익, 순이익을 쉽게 설명
            5. **종합 평가**: 이 재무제표가 보여주는 회사의 재무 상태를 한 문장으로 요약
            
            설명은 친근하고 이해하기 쉬운 톤으로 작성해주세요. 전문 용어는 최소화하고, 필요시 비유를 사용해주세요.
            
            재무제표 데이터:
            %s
            """, companyName, year, reportTypeName, financialDataJson);
    }
}

