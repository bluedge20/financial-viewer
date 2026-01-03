# 🚀 프론트엔드 기동 가이드

Vue.js 프론트엔드 애플리케이션 실행 방법

---

## 📋 사전 준비

### 1. Node.js 설치 확인

터미널에서 다음 명령어로 Node.js 버전 확인:

```bash
node --version
```

**필요 버전**: Node.js 18 이상

Node.js가 설치되어 있지 않다면:
- **다운로드**: https://nodejs.org/
- LTS 버전 권장

---

## 🛠️ 프론트엔드 실행 방법

### 방법 1: 처음 실행하는 경우 (의존성 설치 필요)

#### 1단계: 프론트엔드 폴더로 이동

```bash
cd frontend
```

#### 2단계: 의존성 패키지 설치

```bash
npm install
```

> **처음 한 번만 실행**하면 됩니다.  
> `node_modules` 폴더가 생성되고 필요한 패키지들이 설치됩니다.

#### 3단계: 개발 서버 실행

```bash
npm run dev
```

#### 4단계: 브라우저에서 접속

터미널에 다음과 같은 메시지가 표시됩니다:

```
  VITE v5.0.0  ready in 500 ms

  ➜  Local:   http://localhost:5173/
  ➜  Network: use --host to expose
```

**브라우저에서 접속**: http://localhost:5173

---

### 방법 2: 이미 설치된 경우 (빠른 실행)

프론트엔드 폴더에서 바로 실행:

```bash
cd frontend
npm run dev
```

---

## 📝 주요 명령어

### 개발 서버 실행
```bash
npm run dev
```
- **포트**: http://localhost:5173
- **핫 리로드**: 코드 수정 시 자동 새로고침
- **중지**: `Ctrl + C`

### 프로덕션 빌드
```bash
npm run build
```
- `dist/` 폴더에 빌드 결과물 생성
- 배포용 최적화된 파일 생성

### 빌드 결과 미리보기
```bash
npm run build
npm run preview
```
- 빌드된 결과물을 로컬에서 테스트

---

## ⚠️ 문제 해결

### 1. `npm install` 오류

#### 오류: `npm: command not found`
**해결**: Node.js가 설치되지 않았습니다.
- https://nodejs.org/ 에서 Node.js 설치

#### 오류: `EACCES` 권한 오류
**해결**: 관리자 권한으로 실행하거나 `sudo` 사용 (Mac/Linux)
```bash
sudo npm install
```

#### 오류: `node_modules` 관련 오류
**해결**: 기존 `node_modules` 삭제 후 재설치
```bash
cd frontend
rm -rf node_modules
rm package-lock.json
npm install
```

---

### 2. 포트 충돌 (5173 포트 사용 중)

#### Windows
```bash
# 5173 포트 사용 중인 프로세스 확인
netstat -ano | findstr :5173

# 프로세스 종료 (PID는 위 명령어 결과에서 확인)
taskkill /PID [프로세스ID] /F
```

#### Mac/Linux
```bash
# 5173 포트 사용 중인 프로세스 확인
lsof -i :5173

# 프로세스 종료 (PID는 위 명령어 결과에서 확인)
kill -9 [프로세스ID]
```

#### 또는 포트 변경
`frontend/vite.config.js` 파일 수정:
```javascript
export default {
  server: {
    port: 5174  // 다른 포트로 변경
  }
}
```

---

### 3. 백엔드 연결 오류

#### 오류: `Network Error` 또는 `CORS Error`

**확인 사항**:
1. 백엔드 서버가 실행 중인지 확인
   - http://localhost:8080/api/health 접속 테스트

2. 백엔드 CORS 설정 확인
   - `backend/src/main/java/com/financial/viewer/config/WebConfig.java`
   - `allowedOriginPatterns("http://localhost:5173")` 포함 여부 확인

3. 백엔드 재시작
   ```bash
   cd backend
   mvn spring-boot:run
   ```

---

### 4. Vue 컴포넌트 오류

#### 오류: `Failed to resolve component`

**해결**: 컴포넌트 import 경로 확인
- `frontend/src/App.vue`에서 컴포넌트 import 확인
- 파일 경로가 정확한지 확인

---

## 🔄 개발 워크플로우

### 1. 백엔드 먼저 실행
```bash
# 터미널 1
cd backend
mvn spring-boot:run
```

### 2. 프론트엔드 실행
```bash
# 터미널 2
cd frontend
npm run dev
```

### 3. 브라우저에서 테스트
- http://localhost:5173 접속
- 회사 검색 → 재무제표 조회 → AI 설명

---

## 📦 설치된 패키지

프론트엔드에서 사용하는 주요 패키지:

- **Vue.js 3.4**: 프론트엔드 프레임워크
- **Vite 5.0**: 빌드 도구 및 개발 서버
- **Axios 1.6**: HTTP 클라이언트 (백엔드 API 호출)
- **Chart.js 4.4**: 차트 라이브러리
- **vue-chartjs 5.3**: Vue용 Chart.js 래퍼

---

## 💡 유용한 팁

### 개발 서버 자동 재시작
- 코드를 수정하면 Vite가 자동으로 변경사항을 감지하고 브라우저를 새로고침합니다.
- 저장만 하면 바로 반영됩니다!

### 브라우저 개발자 도구
- `F12` 또는 `Ctrl + Shift + I` (Windows)
- `Cmd + Option + I` (Mac)
- 콘솔에서 오류 확인 가능

### 강력 새로고침
- `Ctrl + Shift + R` (Windows)
- `Cmd + Shift + R` (Mac)
- 캐시를 무시하고 새로고침

---

## ✅ 실행 확인 체크리스트

- [ ] Node.js 18 이상 설치됨
- [ ] `cd frontend` 실행
- [ ] `npm install` 완료 (처음 한 번만)
- [ ] `npm run dev` 실행
- [ ] http://localhost:5173 접속 가능
- [ ] 백엔드 서버 실행 중 (http://localhost:8080)
- [ ] 회사 검색 기능 작동
- [ ] 재무제표 조회 기능 작동

---

## 🎯 빠른 시작 (한 줄 요약)

```bash
cd frontend && npm install && npm run dev
```

> **참고**: 이미 `npm install`을 실행했다면 `npm install`은 생략 가능

---

## 📞 추가 도움말

문제가 계속되면:
1. 터미널 오류 메시지 확인
2. 브라우저 콘솔 오류 확인 (F12)
3. 백엔드 로그 확인
4. `README_UPDATED.md` 참고


