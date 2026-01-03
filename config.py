"""
OpenDART API 설정 파일
"""
import os
from pathlib import Path
from dotenv import load_dotenv

# .env 파일 로드
env_path = Path('.') / '.env'
load_dotenv(dotenv_path=env_path)

# API 인증키 가져오기
DART_API_KEY = os.getenv('DART_API_KEY')

if not DART_API_KEY:
    raise ValueError(
        "DART_API_KEY가 설정되지 않았습니다.\n"
        ".env 파일을 생성하고 다음과 같이 작성하세요:\n"
        "DART_API_KEY=여기에_발급받은_API_키를_입력"
    )

# API 기본 URL
DART_API_BASE_URL = "https://opendart.fss.or.kr/api"

# OpenDART API 설정 완료

