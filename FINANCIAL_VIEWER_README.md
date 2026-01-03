# 📊 재무제표 시각화 웹 애플리케이션

OpenDART API를 활용한 기업 재무정보 조회 및 시각화 시스템

## 🏗️ 프로젝트 구조

```
cursorYang/
├── backend/                    # Spring Boot 백엔드
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/financial/viewer/
│   │   │   │   ├── FinancialViewerApplication.java
│   │   │   │   ├── controller/
│   │   │   │   │   └── FinancialController.java
│   │   │   │   ├── service/
│   │   │   │   │   └── DartApiService.java
│   │   │   │   ├── dto/
│   │   │   │   │   ├── CompanyInfo.java
│   │   │   │   │   ├── CompanySearchRequest.java
│   │   │   │   │   ├── FinancialData.java
│   │   │   │   │   └── FinancialStatementRequest.java
│   │   │   │   └── config/
│   │   │   │       └── WebConfig.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   └── pom.xml
│
├── frontend/                   # Vue.js 프론트엔드
│   ├── src/
│   │   ├── components/
│   │   │   ├── FinancialChart.vue
│   │   │   └── FinancialTable.vue
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
│
├── CORPCODE.xml               # 회사 고유번호 파일
└── .env                       # 환경 변수 (API 키)
```

## 🚀 설치 및 실행 방법

### 1단계: 환경 변수 설정

`.env` 파일 생성하고 OpenDART API 키 입력:

```
DART_API_KEY=여기에_발급받은_API_키를_입력
```

### 2단계: 회사 코드 파일 준비

프로젝트 루트에 `CORPCODE.xml` 파일이 있어야 합니다.

이미 `download_corp_code.py`로 다운로드하셨다면 준비 완료!

### 3단계: 백엔드 실행 (Spring Boot)

#### Maven 설치 확인
```bash
mvn --version
```

#### 백엔드 실행
```bash
# Windows
mvnw.cmd spring-boot:run

# Mac/Linux
./mvnw spring-boot:run
```

또는 IDE(IntelliJ, Eclipse)에서 `FinancialViewerApplication.java` 실행

**백엔드 서버**: http://localhost:8080

### 4단계: 프론트엔드 실행 (Vue.js)

#### 프론트엔드 폴더로 이동
```bash
cd frontend
```

#### 의존성 설치
```bash
npm install
```

#### 개발 서버 실행
```bash
npm run dev
```

**프론트엔드 서버**: http://localhost:5173

## 🎯 사용 방법

### 1. 회사 검색
- 웹 브라우저에서 http://localhost:5173 접속
- 검색창에 회사명 입력 (예: "삼성전자")
- 검색 버튼 클릭

### 2. 회사 선택
- 검색 결과에서 원하는 회사 카드 클릭
- 선택된 회사의 재무제표 조회 옵션이 나타남

### 3. 재무제표 조회
- 사업연도 선택 (2018~2023년)
- 보고서 종류 선택:
  - 사업보고서 (연간)
  - 반기보고서
  - 1분기보고서
  - 3분기보고서
- "조회하기" 버튼 클릭

### 4. 데이터 시각화 확인
- 📊 **차트**: 재무 데이터를 그래프로 시각화
- 📋 **테이블**: 상세 재무 데이터 표시
- 💹 **증감율**: 전기 대비 변화율 표시

## 📡 API 엔드포인트

### 백엔드 REST API

#### 1. 회사 검색
```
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

#### 2. 재무제표 조회
```
POST http://localhost:8080/api/financial/statement
Content-Type: application/json

{
  "corpCode": "00126380",
  "bsnsYear": "2023",
  "reprtCode": "11011"
}
```

**응답:**
```json
{
  "success": true,
  "count": 26,
  "data": [
    {
      "accountNm": "자산총계",
      "thstrmAmount": "339,357,244,000,000",
      "frmtrmAmount": "301,752,090,000,000",
      ...
    }
  ]
}
```

#### 3. 헬스체크
```
GET http://localhost:8080/api/health
```

## 🛠️ 기술 스택

### 백엔드
- **Framework**: Spring Boot 3.2.1
- **Language**: Java 17
- **Build Tool**: Maven
- **Libraries**: 
  - Spring Web (REST API)
  - Lombok (코드 간소화)
  - Jackson (JSON 처리)

### 프론트엔드
- **Framework**: Vue.js 3.4
- **Build Tool**: Vite 5.0
- **Chart**: Chart.js 4.4
- **HTTP Client**: Axios 1.6

## 📊 주요 기능

### 1. 회사 검색
- CORPCODE.xml에서 회사명 검색
- 실시간 검색 결과 표시
- 상장/비상장 구분

### 2. 재무제표 조회
- 연결재무제표/개별재무제표
- 재무상태표 (BS)
- 손익계산서 (IS)
- 3개년 데이터 비교

### 3. 데이터 시각화
- 막대 차트 (재무상태표)
- 선 그래프 (손익계산서)
- 당기/전기 비교
- 증감율 자동 계산

## 🔧 문제 해결

### 백엔드가 실행되지 않을 때
1. Java 17 설치 확인: `java --version`
2. Maven 설치 확인: `mvn --version`
3. .env 파일에 API 키 확인
4. CORPCODE.xml 파일 존재 확인
5. 8080 포트가 이미 사용 중인지 확인

### 프론트엔드가 실행되지 않을 때
1. Node.js 설치 확인: `node --version`
2. npm 설치 확인: `npm --version`
3. `npm install` 다시 실행
4. 5173 포트가 이미 사용 중인지 확인

### CORS 오류가 발생할 때
- 백엔드 WebConfig.java에서 프론트엔드 URL 확인
- 브라우저 개발자 도구에서 네트워크 오류 확인

### 데이터가 조회되지 않을 때
1. OpenDART API 키가 유효한지 확인
2. 해당 연도/분기 데이터가 존재하는지 확인
3. 백엔드 로그 확인 (콘솔 출력)

## 📞 OpenDART API 정보

- **공식 사이트**: https://opendart.fss.or.kr/
- **API 가이드**: https://opendart.fss.or.kr/guide/main.do
- **인증키 발급**: 무료 (회원가입 후 신청)

## 📝 라이선스

MIT License

## 👨‍💻 개발자

재무제표 시각화 프로젝트



