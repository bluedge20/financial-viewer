# 🚀 배포 가이드

이 문서는 재무제표 시각화 애플리케이션을 웹에 배포하는 방법을 안내합니다.

## 📋 배포 전 준비사항

### 1. 환경 변수 준비
- **DART_API_KEY**: OpenDART API 키 (필수)
- **GEMINI_API_KEY**: Google Gemini API 키 (선택사항 - AI 설명 기능용)
- **CORS_ALLOWED_ORIGINS**: 프론트엔드 도메인 (배포 시 필수)

### 2. CORPCODE.xml 파일
백엔드에서 회사 검색을 위해 `CORPCODE.xml` 파일이 필요합니다.

---

## 🎯 배포 방법

### 방법 1: Vercel (프론트엔드) + Railway (백엔드) - 추천 ⭐

#### 1-1. 백엔드 배포 (Railway)

1. **Railway 계정 생성 및 프로젝트 생성**
   - https://railway.app 접속
   - GitHub 계정으로 로그인
   - "New Project" → "Deploy from GitHub repo" 선택
   - 이 저장소 선택

2. **환경 변수 설정**
   Railway 대시보드에서 다음 환경 변수 추가:
   ```
   DART_API_KEY=여기에_발급받은_API_키
   GEMINI_API_KEY=여기에_Gemini_API_키 (선택사항)
   CORS_ALLOWED_ORIGINS=https://your-frontend-domain.vercel.app
   PORT=8080
   ```

3. **빌드 설정**
   Railway가 자동으로 Spring Boot 앱을 감지하지만, 수동 설정이 필요할 수 있습니다:
   - Build Command: `cd backend && mvn clean package -DskipTests`
   - Start Command: `cd backend && java -jar target/viewer-1.0.0.jar`

4. **CORPCODE.xml 파일 업로드**
   - Railway의 파일 시스템에 `CORPCODE.xml` 파일을 업로드하거나
   - 빌드 과정에서 자동으로 다운로드하도록 스크립트 추가

5. **도메인 확인**
   - Railway가 자동으로 생성한 도메인 확인 (예: `your-app.railway.app`)
   - 백엔드 URL: `https://your-app.railway.app`

#### 1-2. 프론트엔드 배포 (Vercel)

1. **Vercel 계정 생성**
   - https://vercel.com 접속
   - GitHub 계정으로 로그인

2. **프로젝트 Import**
   - "Add New Project" 클릭
   - 이 저장소 선택
   - Root Directory: `frontend` 설정

3. **환경 변수 설정**
   Vercel 대시보드에서 환경 변수 추가:
   ```
   VITE_API_BASE_URL=https://your-app.railway.app/api
   ```

4. **빌드 설정**
   - Framework Preset: Vite
   - Build Command: `npm run build`
   - Output Directory: `dist`

5. **배포**
   - "Deploy" 클릭
   - 배포 완료 후 도메인 확인 (예: `your-app.vercel.app`)

6. **백엔드 CORS 업데이트**
   - Railway 환경 변수 `CORS_ALLOWED_ORIGINS`에 Vercel 도메인 추가:
     ```
     CORS_ALLOWED_ORIGINS=https://your-app.vercel.app
     ```

---

### 방법 2: Netlify (프론트엔드) + Render (백엔드)

#### 2-1. 백엔드 배포 (Render)

1. **Render 계정 생성**
   - https://render.com 접속
   - GitHub 계정으로 로그인

2. **새 Web Service 생성**
   - "New" → "Web Service" 선택
   - 이 저장소 연결

3. **설정**
   - Name: `financial-viewer-backend`
   - Root Directory: `backend`
   - Environment: `Java`
   - Build Command: `mvn clean package -DskipTests`
   - Start Command: `java -jar target/viewer-1.0.0.jar`

4. **환경 변수 설정**
   ```
   DART_API_KEY=여기에_발급받은_API_키
   GEMINI_API_KEY=여기에_Gemini_API_키
   CORS_ALLOWED_ORIGINS=https://your-app.netlify.app
   ```

5. **배포 및 도메인 확인**
   - Render가 자동으로 도메인 생성 (예: `your-app.onrender.com`)

#### 2-2. 프론트엔드 배포 (Netlify)

1. **Netlify 계정 생성**
   - https://netlify.com 접속
   - GitHub 계정으로 로그인

2. **프로젝트 Import**
   - "Add new site" → "Import an existing project"
   - 이 저장소 선택

3. **빌드 설정**
   - Base directory: `frontend`
   - Build command: `npm run build`
   - Publish directory: `frontend/dist`

4. **환경 변수 설정**
   ```
   VITE_API_BASE_URL=https://your-app.onrender.com/api
   ```

5. **배포**
   - "Deploy site" 클릭
   - 배포 완료 후 도메인 확인

---

### 방법 3: Docker를 사용한 배포

#### 3-1. Dockerfile 생성

**backend/Dockerfile:**
```dockerfile
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/viewer-1.0.0.jar app.jar
COPY ../CORPCODE.xml /app/CORPCODE.xml
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**frontend/Dockerfile:**
```dockerfile
FROM node:18-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=build /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

**frontend/nginx.conf:**
```nginx
server {
    listen 80;
    server_name localhost;
    root /usr/share/nginx/html;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass https://your-backend-url.com;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

#### 3-2. Docker Compose로 배포

**docker-compose.yml:**
```yaml
version: '3.8'
services:
  backend:
    build: ./backend
    ports:
      - "8080:8080"
    environment:
      - DART_API_KEY=${DART_API_KEY}
      - GEMINI_API_KEY=${GEMINI_API_KEY}
      - CORS_ALLOWED_ORIGINS=http://localhost:80
    volumes:
      - ./CORPCODE.xml:/app/CORPCODE.xml

  frontend:
    build: ./frontend
    ports:
      - "80:80"
    depends_on:
      - backend
```

---

## 🔧 배포 후 확인사항

### 1. 백엔드 헬스 체크
```bash
curl https://your-backend-url.com/api/health
```

### 2. 프론트엔드 접속
브라우저에서 프론트엔드 URL 접속하여 정상 작동 확인

### 3. CORS 오류 해결
브라우저 콘솔에서 CORS 오류가 발생하면:
- 백엔드의 `CORS_ALLOWED_ORIGINS` 환경 변수에 프론트엔드 도메인 추가
- 백엔드 재시작

---

## 📝 환경 변수 요약

### 백엔드 (Railway/Render)
```
DART_API_KEY=필수
GEMINI_API_KEY=선택사항
CORS_ALLOWED_ORIGINS=프론트엔드_도메인
PORT=8080 (자동 설정됨)
```

### 프론트엔드 (Vercel/Netlify)
```
VITE_API_BASE_URL=백엔드_API_URL
```

---

## 🐛 문제 해결

### 문제 1: CORS 오류
**해결**: 백엔드의 `CORS_ALLOWED_ORIGINS`에 프론트엔드 도메인 추가

### 문제 2: CORPCODE.xml 파일을 찾을 수 없음
**해결**: 
- Railway/Render의 파일 시스템에 파일 업로드
- 또는 빌드 과정에서 자동 다운로드하도록 스크립트 추가

### 문제 3: API 키 오류
**해결**: 환경 변수가 제대로 설정되었는지 확인

### 문제 4: 빌드 실패
**해결**: 
- Java 17이 설치되어 있는지 확인
- Maven 빌드 로그 확인
- 의존성 다운로드 문제인지 확인

---

## 💡 추가 팁

1. **도메인 연결**: Vercel/Netlify에서 커스텀 도메인 연결 가능
2. **CI/CD**: GitHub에 푸시하면 자동으로 재배포됨
3. **모니터링**: Railway/Render 대시보드에서 로그 확인 가능
4. **비용**: 
   - Vercel: 무료 플랜 제공
   - Netlify: 무료 플랜 제공
   - Railway: 무료 크레딧 제공 (제한적)
   - Render: 무료 플랜 제공 (15분 비활성 시 슬립)

---

## 📚 참고 자료

- [Vercel 문서](https://vercel.com/docs)
- [Railway 문서](https://docs.railway.app)
- [Netlify 문서](https://docs.netlify.com)
- [Render 문서](https://render.com/docs)

