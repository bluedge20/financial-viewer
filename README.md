# OpenDART API 프로젝트

OpenDART API를 사용하여 전자공시 정보를 조회하는 프로젝트입니다.

## 📋 준비물

1. **OpenDART API 인증키 발급**
   - [OpenDART 사이트](https://opendart.fss.or.kr/) 접속
   - 회원가입 후 로그인
   - 인증키 발급 신청 (무료)
   - 발급된 API 키 복사

## 🚀 설치 방법

### 1단계: 가상환경 생성 (선택사항)

```bash
python -m venv venv
```

### 2단계: 가상환경 활성화

**Windows:**
```bash
venv\Scripts\activate
```

**Mac/Linux:**
```bash
source venv/bin/activate
```

### 3단계: 필요한 패키지 설치

```bash
pip install -r requirements.txt
```

## 🔑 환경변수 설정

### 중요! .env 파일 생성하기

프로젝트 루트 폴더에 `.env` 파일을 직접 만들어주세요:

**1. 메모장이나 텍스트 에디터로 새 파일 생성**

**2. 다음 내용 입력:**

```
DART_API_KEY=여기에_발급받은_API_키를_입력하세요
```

**3. 파일명을 `.env`로 저장**
   - 확장자 없이 `.env`만 입력
   - "모든 파일(*.*)" 형식으로 저장

**예시:**
```
DART_API_KEY=abcd1234efgh5678ijkl9012mnop3456qrst7890
```

⚠️ **주의사항:**
- API 키는 절대 Git에 올리지 마세요!
- `.gitignore`에 `.env`가 포함되어 있는지 확인하세요
- API 키는 외부에 노출되지 않도록 관리하세요

## 💻 사용 방법

### 기본 사용

```bash
python dart_example.py
```

### 코드에서 사용

```python
from config import DART_API_KEY
import requests

# API 요청 예제
url = "https://opendart.fss.or.kr/api/list.json"
params = {
    'crtfc_key': DART_API_KEY,
    'bgn_de': '20240101',
    'end_de': '20241231'
}

response = requests.get(url, params=params)
data = response.json()
```

## 📁 프로젝트 구조

```
cursorYang/
│
├── .env                    # API 키 저장 (직접 생성 필요!)
├── .env.example            # .env 파일 예제
├── .gitignore             # Git 제외 파일 목록
├── config.py              # 환경변수 로드
├── dart_example.py        # 사용 예제
├── requirements.txt       # 필요한 패키지 목록
└── README.md              # 이 파일
```

## 🔗 유용한 링크

- [OpenDART 공식 사이트](https://opendart.fss.or.kr/)
- [OpenDART API 가이드](https://opendart.fss.or.kr/guide/main.do)
- [DART API 명세서](https://opendart.fss.or.kr/guide/detail.do?apiGrpCd=DS001&apiId=2019001)

## 📞 문제 해결

### API 키가 없다는 에러가 나요
- `.env` 파일이 프로젝트 루트에 있는지 확인
- `.env` 파일 안에 `DART_API_KEY=실제키` 형식으로 작성했는지 확인

### 공시 조회가 안 돼요
- API 키가 정확한지 확인
- 인터넷 연결 확인
- OpenDART 사이트가 정상 작동하는지 확인

## 📝 라이선스

MIT License




