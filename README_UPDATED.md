# 📊 재무제표 시각화 웹 애플리케이션

OpenDART API를 활용한 기업 재무정보 조회 및 시각화 시스템

## 🏗️ 프로젝트 구조

```
cursorYang/
├── backend/                    # Spring Boot 백엔드
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/com/financial/viewer/
│           │   ├── FinancialViewerApplication.java
│           │   ├── controller/
│           │   │   └── FinancialController.java
│           │   ├── service/
│           │   │   └── DartApiService.java
│           │   ├── dto/
│           │   │   ├── CompanyInfo.java
│           │   │   ├── CompanySearchRequest.java
│           │   │   ├── FinancialData.java
│           │   │   └── FinancialStatementRequest.java
│           │   └── config/
│           │       └── WebConfig.java
│           └── resources/
│               └── application.properties
│
├── frontend/                   # Vue.js 프론트엔드
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.js
│       ├── App.vue
│       └── components/
│           ├── FinancialChart.vue
│           └── FinancialTable.vue
│
├── CORPCODE.xml               # 회사 고유번호 파일
├── .env                       # 환경 변수 (API 키)
└── download_corp_code.py      # 회사 코드 다운로드 스크립트
```

## 🚀 설치 및 실행 방법

### 사전 준비

#### 1. 필수 프로그램 설치
- **Java 17 이상**
  ```bash
  java --version
  ```
- **Maven 3.6 이상**
  ```bash
  mvn --version
  ```
- **Node.js 18 이상**
  ```bash
  node --version
  npm --version
  ```

#### 2. 환경 변수 설정

**OpenDART API 키 설정**

프로젝트 루트에 `.env` 파일 생성:
```
DART_API_KEY=여기에_발급받은_API_키를_입력
```

**Gemini API 키 설정 (선택사항 - AI 설명 기능 사용 시)**

1. Google AI Studio 접속: https://aistudio.google.com/app/apikey
2. API 키 발급받기
3. `backend/src/main/resources/application.properties` 파일 열기
4. 다음 줄에 API 키 입력:
```properties
gemini.api.key=여기에_발급받은_Gemini_API_키를_입력
```

> **참고**: Gemini API 키가 없어도 재무제표 조회 및 시각화 기능은 정상 작동합니다.  
> AI 설명 기능만 사용할 수 없습니다.

#### 3. 회사 코드 파일 준비

프로젝트 루트에 `CORPCODE.xml` 파일이 있어야 합니다.

Python 스크립트로 다운로드:
```bash
python download_corp_code.py
```

---

### 백엔드 실행 (Spring Boot)

#### 방법 1: Maven 명령어로 실행

```bash
# backend 폴더로 이동
cd backend

# 실행
mvn spring-boot:run
```

#### 방법 2: IDE에서 실행

1. IntelliJ IDEA 또는 Eclipse에서 `backend` 폴더를 프로젝트로 열기
2. `FinancialViewerApplication.java` 실행

**백엔드 서버**: http://localhost:8080

**API 테스트**:
```bash
curl http://localhost:8080/api/health
```

---

### 프론트엔드 실행 (Vue.js)

#### 프론트엔드 폴더로 이동

```bash
cd frontend
```

#### 의존성 설치 (처음 한 번만)

```bash
npm install
```

#### 개발 서버 실행

```bash
npm run dev
```

**프론트엔드 서버**: http://localhost:5173

---

## 🎯 사용 방법

### 1. 웹 애플리케이션 접속
브라우저에서 http://localhost:5173 접속

### 2. 회사 검색
- 검색창에 회사명 입력 (예: "삼성전자", "현대차", "네이버")
- 검색 버튼 클릭 또는 Enter

### 3. 회사 선택
- 검색 결과 목록에서 원하는 회사 카드 클릭
- 선택된 회사는 파란색으로 하이라이트

### 4. 재무제표 조회
- **사업연도** 선택 (2018~2023년)
- **보고서 종류** 선택:
  - 사업보고서 (연간)
  - 반기보고서
  - 1분기보고서
  - 3분기보고서
- "조회하기" 버튼 클릭

### 5. 데이터 시각화 확인
- **📋 재무상태표**: 자산/부채/자본 차트 & 테이블
- **💰 손익계산서**: 매출/이익 차트 & 테이블
- **💹 증감율**: 전기 대비 변화율 자동 계산

### 6. AI 재무제표 설명 (선택사항)
- 재무제표 데이터 조회 후 **"AI로 쉽게 설명받기"** 버튼 클릭
- Gemini AI가 재무제표를 분석하여 일반인도 이해하기 쉬운 설명 제공
- 핵심 재무 지표, 재무 상태 요약, 손익 요약, 종합 평가 포함

---

## 📡 API 엔드포인트

### 백엔드 REST API

#### 1. 헬스체크
```http
GET http://localhost:8080/api/health
```

**응답:**
```json
{
  "status": "OK",
  "message": "Financial Viewer API is running"
}
```

#### 2. 회사 검색
```http
POST http://localhost:8080/api/search/company
Content-Type: application/json

{
  "companyName": "삼성전자"
}
```

**응답:**
```json
{
  "success": true,
  "count": 5,
  "data": [
    {
      "corpCode": "00126380",
      "corpName": "삼성전자",
      "stockCode": "005930",
      "modifyDate": "20251201"
    }
  ]
}
```

#### 3. 재무제표 조회
```http
POST http://localhost:8080/api/financial/statement
Content-Type: application/json

{
  "corpCode": "00126380",
  "bsnsYear": "2023",
  "reprtCode": "11011"
}
```

**보고서 코드:**
- `11011`: 사업보고서 (연간)
- `11012`: 반기보고서
- `11013`: 1분기보고서
- `11014`: 3분기보고서

#### 4. AI 재무제표 설명
```http
POST http://localhost:8080/api/financial/explain
Content-Type: application/json

{
  "companyName": "삼성전자",
  "year": "2023",
  "reportType": "11011",
  "financialDataJson": "{...재무제표 JSON 데이터...}"
}
```

**응답:**
```json
{
  "success": true,
  "explanation": "1. **회사 개요**: 삼성전자의 2023년 사업보고서...\n\n2. **핵심 재무 지표**: ..."
}
```

---

## 🛠️ 기술 스택

### 백엔드
- **Framework**: Spring Boot 3.2.1
- **Language**: Java 17
- **Build Tool**: Maven
- **Libraries**: 
  - Spring Web (REST API)
  - Lombok (코드 간소화)
  - Jackson (JSON 처리)
  - HttpComponents (HTTP 클라이언트)

### 프론트엔드
- **Framework**: Vue.js 3.4
- **Build Tool**: Vite 5.0
- **Visualization**: Chart.js 4.4
- **HTTP Client**: Axios 1.6

---

## 📊 주요 기능

### 1. 회사 검색
✅ CORPCODE.xml 파싱하여 회사 검색  
✅ 실시간 검색 결과 표시  
✅ 상장/비상장 회사 구분  
✅ 최대 20개 결과 표시

### 2. 재무제표 조회
✅ 연결재무제표 & 개별재무제표  
✅ 재무상태표 (Balance Sheet)  
✅ 손익계산서 (Income Statement)  
✅ 3개년 데이터 비교 (당기/전기/전전기)

### 3. 데이터 시각화
✅ 막대 차트 (재무상태표)  
✅ 선 그래프 (손익계산서)  
✅ 당기/전기 금액 비교  
✅ 증감율 자동 계산 및 색상 표시  
✅ 억 단위 자동 변환

### 4. AI 재무제표 설명 (Gemini API)
✅ Gemini AI 기반 재무제표 분석  
✅ 일반인도 이해하기 쉬운 설명 제공  
✅ 핵심 재무 지표 자동 선별  
✅ 재무 상태 요약 및 종합 평가

---

## 🔧 문제 해결

### 백엔드 실행 오류

#### Java 버전 오류
```bash
# Java 버전 확인
java --version

# Java 17 설치 필요
```

#### Maven 오류
```bash
# Maven 버전 확인
mvn --version

# backend 폴더에서 실행하는지 확인
cd backend
mvn spring-boot:run
```

#### 포트 충돌 (8080)
```bash
# Windows: 8080 포트 사용 중인 프로세스 찾기
netstat -ano | findstr :8080

# Mac/Linux
lsof -i :8080
```

#### CORPCODE.xml 파일 오류
- 프로젝트 루트에 `CORPCODE.xml` 파일 확인
- `download_corp_code.py` 스크립트로 다시 다운로드

### 프론트엔드 실행 오류

#### Node.js 버전 오류
```bash
# Node.js 버전 확인 (18 이상 필요)
node --version
```

#### npm install 오류
```bash
# node_modules 삭제 후 재설치
rm -rf node_modules
npm install
```

#### 포트 충돌 (5173)
`vite.config.js`에서 포트 변경:
```javascript
server: {
  port: 5174  // 다른 포트로 변경
}
```

### CORS 오류

백엔드 `WebConfig.java`에서 프론트엔드 URL 확인:
```java
.allowedOrigins("http://localhost:5173", ...)
```

### API 조회 오류

#### .env 파일 확인
```bash
# .env 파일이 프로젝트 루트에 있는지 확인
DART_API_KEY=실제_API_키
```

#### OpenDART API 키 확인
- https://opendart.fss.or.kr/ 로그인
- 인증키 상태 확인 (활성화 여부)

#### 데이터 없음
- 해당 기업의 해당 연도/분기 데이터가 존재하는지 확인
- 백엔드 콘솔 로그 확인

---

## 📞 OpenDART API 정보

- **공식 사이트**: https://opendart.fss.or.kr/
- **API 가이드**: https://opendart.fss.or.kr/guide/main.do
- **인증키 발급**: 무료 (회원가입 후 신청)
- **제한사항**: 1일 20,000건 요청 제한

---

## 📁 디렉토리 구조 상세

```
cursorYang/
│
├── backend/                              # Spring Boot 백엔드
│   ├── pom.xml                          # Maven 설정
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/financial/viewer/
│   │       │       ├── FinancialViewerApplication.java  # 메인 클래스
│   │       │       ├── controller/
│   │       │       │   └── FinancialController.java     # REST API 컨트롤러
│   │       │       ├── service/
│   │       │       │   └── DartApiService.java          # 비즈니스 로직
│   │       │       ├── dto/                              # 데이터 전송 객체
│   │       │       │   ├── CompanyInfo.java
│   │       │       │   ├── CompanySearchRequest.java
│   │       │       │   ├── FinancialData.java
│   │       │       │   └── FinancialStatementRequest.java
│   │       │       └── config/
│   │       │           └── WebConfig.java               # CORS 설정
│   │       └── resources/
│   │           └── application.properties               # 애플리케이션 설정
│   └── target/                                          # 빌드 결과물
│
├── frontend/                                            # Vue.js 프론트엔드
│   ├── package.json                                    # npm 패키지 설정
│   ├── vite.config.js                                  # Vite 빌드 설정
│   ├── index.html                                      # HTML 진입점
│   ├── src/
│   │   ├── main.js                                     # JavaScript 진입점
│   │   ├── App.vue                                     # 메인 컴포넌트
│   │   └── components/
│   │       ├── FinancialChart.vue                      # 차트 컴포넌트
│   │       └── FinancialTable.vue                      # 테이블 컴포넌트
│   └── node_modules/                                   # npm 패키지 (자동 생성)
│
├── CORPCODE.xml                                        # 회사 코드 파일
├── .env                                                # 환경 변수
├── .gitignore                                          # Git 제외 파일
└── download_corp_code.py                               # 회사 코드 다운로드 스크립트
```

---

## 📝 라이선스

MIT License

---

## 👨‍💻 개발 & 문의

재무제표 시각화 프로젝트  
OpenDART API 기반 웹 애플리케이션


