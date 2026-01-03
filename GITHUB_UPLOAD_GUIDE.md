# 📤 GitHub에 코드 올리기 가이드

## 1단계: GitHub 웹에서 저장소 생성

### 1. GitHub 웹사이트 접속
- https://github.com 접속
- 로그인 (계정이 없으면 회원가입)

### 2. 새 저장소 생성
1. 오른쪽 상단의 **"+"** 버튼 클릭
2. **"New repository"** 선택

### 3. 저장소 설정
- **Repository name**: `financial-viewer` (또는 원하는 이름)
- **Description**: `OpenDART API를 활용한 재무제표 시각화 애플리케이션` (선택사항)
- **Public** 또는 **Private** 선택
  - Public: 누구나 볼 수 있음 (무료)
  - Private: 본인만 볼 수 있음 (무료)
- ⚠️ **중요**: "Initialize this repository with a README" 체크박스는 **체크하지 마세요!**
  - 이미 로컬에 코드가 있으므로 체크하면 충돌이 발생합니다.
- "Add .gitignore"는 선택하지 않아도 됩니다 (이미 있음)
- "Choose a license"는 선택사항

### 4. "Create repository" 버튼 클릭

### 5. 저장소 URL 확인
생성된 저장소 페이지에서 URL을 복사합니다.
예: `https://github.com/your-username/financial-viewer.git`

---

## 2단계: 로컬에서 Git 초기화 및 푸시

### 명령어 순서:

```bash
# 1. 현재 디렉토리로 이동 (프로젝트 루트)
cd c:\practice\cursorYang

# 2. Git 초기화 (이미 되어있으면 생략)
git init

# 3. 모든 파일 추가
git add .

# 4. 첫 커밋
git commit -m "Initial commit: 재무제표 시각화 애플리케이션"

# 5. GitHub 저장소 연결 (1단계에서 만든 URL 사용)
git remote add origin https://github.com/your-username/financial-viewer.git

# 6. 메인 브랜치로 이름 변경 (필요한 경우)
git branch -M main

# 7. GitHub에 푸시
git push -u origin main
```

---

## ⚠️ 주의사항

### API 키 보안
현재 `application.properties` 파일에 API 키가 하드코딩되어 있습니다.
GitHub에 올리기 전에 다음 중 하나를 선택하세요:

#### 방법 1: .gitignore에 추가 (권장)
`.gitignore` 파일에 다음 추가:
```
backend/src/main/resources/application.properties
```

그리고 `application.properties.example` 파일을 만들어서 템플릿만 올립니다.

#### 방법 2: 환경 변수만 사용
`application.properties`에서 실제 키를 제거하고 환경 변수만 사용하도록 수정

---

## 🔐 API 키 보호 방법

### 1. application.properties.example 파일 생성
`backend/src/main/resources/application.properties.example` 파일을 만들고:

```properties
# Server Configuration
server.port=8080

# DART API Configuration
# 환경 변수 DART_API_KEY로 오버라이드 가능
dart.api.key=${DART_API_KEY:여기에_API_키_입력}
dart.api.base-url=${DART_API_BASE_URL:https://opendart.fss.or.kr/api}

# Gemini API Configuration
# 환경 변수 GEMINI_API_KEY로 오버라이드 가능
gemini.api.key=${GEMINI_API_KEY:여기에_Gemini_API_키_입력}

# CORS Configuration
# 환경 변수 CORS_ALLOWED_ORIGINS로 오버라이드 가능
cors.allowed-origins=${CORS_ALLOWED_ORIGINS:http://localhost:3000,http://localhost:5173,http://localhost:8081}
```

### 2. .gitignore에 추가
```
backend/src/main/resources/application.properties
```

### 3. 실제 application.properties는 로컬에만 유지

---

## 📝 커밋 메시지 예시

```bash
# 첫 커밋
git commit -m "Initial commit: 재무제표 시각화 애플리케이션"

# 이후 변경사항
git commit -m "feat: 환경 변수 지원 추가"
git commit -m "docs: 배포 가이드 추가"
git commit -m "fix: CORS 설정 개선"
```

---

## 🚀 이후 업데이트 방법

코드를 수정한 후:

```bash
# 1. 변경사항 확인
git status

# 2. 변경된 파일 추가
git add .

# 3. 커밋
git commit -m "변경사항 설명"

# 4. GitHub에 푸시
git push
```

---

## ❓ 문제 해결

### 문제: "remote origin already exists"
```bash
# 기존 원격 저장소 제거 후 다시 추가
git remote remove origin
git remote add origin https://github.com/your-username/financial-viewer.git
```

### 문제: "Authentication failed"
- GitHub Personal Access Token 사용 필요
- Settings → Developer settings → Personal access tokens → Generate new token
- 권한: `repo` 체크
- 토큰을 비밀번호 대신 사용

### 문제: "Large files" 오류
- GitHub는 100MB 이상 파일을 허용하지 않음
- `CORPCODE.xml` 파일이 크면 `.gitignore`에 추가

---

## ✅ 체크리스트

- [ ] GitHub 웹에서 저장소 생성 완료
- [ ] 저장소 URL 복사
- [ ] API 키 보안 처리 (application.properties.gitignore 또는 .example 파일 생성)
- [ ] 로컬에서 git init (필요시)
- [ ] git add .
- [ ] git commit
- [ ] git remote add origin [URL]
- [ ] git push -u origin main
- [ ] GitHub 웹에서 파일 확인

