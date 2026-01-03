package com.financial.viewer.controller;

import com.financial.viewer.dto.CompanyInfo;
import com.financial.viewer.dto.CompanySearchRequest;
import com.financial.viewer.dto.FinancialData;
import com.financial.viewer.dto.FinancialStatementRequest;
import com.financial.viewer.service.DartApiService;
import com.financial.viewer.service.GeminiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FinancialController {
    
    private final DartApiService dartApiService;
    private final GeminiService geminiService;
    
    /**
     * 회사 검색 API
     */
    @PostMapping("/search/company")
    public ResponseEntity<Map<String, Object>> searchCompany(@RequestBody CompanySearchRequest request) {
        log.info("[API] 회사 검색 요청: {}", request.getCompanyName());
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<CompanyInfo> companies = dartApiService.searchCompany(request.getCompanyName());
            
            response.put("success", true);
            response.put("count", companies.size());
            response.put("data", companies);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("[오류] 회사 검색 실패: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "회사 검색 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 재무제표 조회 API
     */
    @PostMapping("/financial/statement")
    public ResponseEntity<Map<String, Object>> getFinancialStatement(@RequestBody FinancialStatementRequest request) {
        log.info("[API] 재무제표 조회 요청 - 고유번호: {}, 연도: {}, 보고서: {}",
                request.getCorpCode(), request.getBsnsYear(), request.getReprtCode());
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<FinancialData> dataList = dartApiService.getFinancialStatement(
                    request.getCorpCode(),
                    request.getBsnsYear(),
                    request.getReprtCode()
            );
            
            response.put("success", true);
            response.put("count", dataList.size());
            response.put("data", dataList);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("[오류] 재무제표 조회 실패: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "재무제표 조회 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 재무제표 AI 설명 API
     */
    @PostMapping("/financial/explain")
    public ResponseEntity<Map<String, Object>> explainFinancialStatement(@RequestBody Map<String, Object> request) {
        log.info("[API] 재무제표 설명 요청");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            String companyName = (String) request.get("companyName");
            String year = (String) request.get("year");
            String reportType = (String) request.get("reportType");
            String financialDataJson = (String) request.get("financialDataJson");
            
            if (companyName == null || year == null || reportType == null || financialDataJson == null) {
                response.put("success", false);
                response.put("message", "필수 파라미터가 누락되었습니다.");
                return ResponseEntity.badRequest().body(response);
            }
            
            String explanation = geminiService.explainFinancialStatement(
                    companyName, year, reportType, financialDataJson
            );
            
            response.put("success", true);
            response.put("explanation", explanation);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("[오류] 재무제표 설명 생성 실패: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "재무제표 설명 생성 중 오류가 발생했습니다: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * Gemini API 키 테스트
     */
    @GetMapping("/gemini/test")
    public ResponseEntity<Map<String, Object>> testGeminiApi() {
        log.info("[API] Gemini API 키 테스트 요청");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 간단한 테스트 프롬프트로 API 호출
            String testPrompt = "안녕하세요. 이것은 테스트입니다. 응답해주세요.";
            
            String result = geminiService.explainFinancialStatement(
                    "테스트회사", "2023", "11011", 
                    "{\"test\": \"data\"}"
            );
            
            // 결과가 에러 메시지인지 확인
            if (result.contains("오류") || result.contains("실패") || result.contains("API 키")) {
                response.put("success", false);
                response.put("message", result);
                response.put("apiKeyStatus", "INVALID");
            } else {
                response.put("success", true);
                response.put("message", "Gemini API 키가 정상적으로 작동합니다!");
                response.put("apiKeyStatus", "ACTIVE");
                response.put("sampleResponse", result.substring(0, Math.min(100, result.length())) + "...");
            }
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("[오류] Gemini API 테스트 실패: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "API 테스트 중 오류: " + e.getMessage());
            response.put("apiKeyStatus", "ERROR");
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 사용 가능한 Gemini 모델 목록 조회
     */
    @GetMapping("/gemini/models")
    public ResponseEntity<Map<String, Object>> getAvailableModels() {
        log.info("[API] 사용 가능한 Gemini 모델 목록 조회");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            String modelsList = geminiService.getAvailableModels();
            response.put("success", true);
            response.put("models", modelsList);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("[오류] 모델 목록 조회 실패: {}", e.getMessage());
            response.put("success", false);
            response.put("message", "모델 목록 조회 중 오류: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 헬스체크 API
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "OK");
        response.put("message", "Financial Viewer API is running");
        return ResponseEntity.ok(response);
    }
}

