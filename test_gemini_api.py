"""
Gemini API 키 테스트 스크립트
"""
import requests
import json
import sys

# application.properties에서 API 키 읽기
def read_api_key():
    try:
        with open('backend/src/main/resources/application.properties', 'r', encoding='utf-8') as f:
            for line in f:
                if line.startswith('gemini.api.key='):
                    return line.split('=')[1].strip()
    except Exception as e:
        print(f"설정 파일 읽기 오류: {e}")
        return None

def test_gemini_api():
    api_key = read_api_key()
    
    if not api_key:
        print("[FAIL] API 키를 찾을 수 없습니다.")
        print("backend/src/main/resources/application.properties 파일에 gemini.api.key를 설정해주세요.")
        return False
    
    print(f"API 키 확인: {api_key[:10]}...{api_key[-5:]}")
    print("\nGemini API 테스트 중...\n")
    
    # 테스트 1: 사용 가능한 모델 목록 조회
    print("1. 사용 가능한 모델 목록 조회...")
    try:
        url = f"https://generativelanguage.googleapis.com/v1/models?key={api_key}"
        response = requests.get(url, timeout=10)
        
        if response.status_code == 200:
            models = response.json()
            print("[OK] 모델 목록 조회 성공!")
            if 'models' in models:
                print(f"   사용 가능한 모델 수: {len(models['models'])}개")
                print("\n   주요 모델:")
                for model in models['models'][:5]:  # 처음 5개만 표시
                    name = model.get('name', 'N/A')
                    display_name = model.get('displayName', 'N/A')
                    print(f"   - {name} ({display_name})")
        else:
            print(f"[FAIL] 모델 목록 조회 실패 (상태 코드: {response.status_code})")
            print(f"   응답: {response.text[:200]}")
            return False
            
    except Exception as e:
        print(f"[FAIL] 모델 목록 조회 중 오류: {e}")
        return False
    
    # 테스트 2: 간단한 텍스트 생성 테스트
    print("\n2. 텍스트 생성 테스트...")
    
    # 여러 모델과 버전 시도 (최신 모델 우선)
    test_configs = [
        ("v1beta", "gemini-2.5-flash"),
        ("v1", "gemini-2.5-flash"),
        ("v1beta", "gemini-2.5-pro"),
        ("v1", "gemini-2.5-pro"),
        ("v1beta", "gemini-2.0-flash"),
        ("v1", "gemini-2.0-flash"),
        ("v1beta", "gemini-pro"),
        ("v1", "gemini-pro"),
        ("v1beta", "gemini-1.5-pro"),
        ("v1", "gemini-1.5-pro"),
        ("v1beta", "gemini-1.5-flash"),
        ("v1", "gemini-1.5-flash"),
    ]
    
    success = False
    working_model = None
    
    for api_version, model_name in test_configs:
        try:
            url = f"https://generativelanguage.googleapis.com/{api_version}/models/{model_name}:generateContent?key={api_key}"
            
            payload = {
                "contents": [{
                    "parts": [{
                        "text": "안녕하세요. 이것은 테스트입니다. '테스트 성공'이라고만 답변해주세요."
                    }]
                }]
            }
            
            response = requests.post(url, json=payload, timeout=30)
            
            if response.status_code == 200:
                result = response.json()
                if 'candidates' in result and len(result['candidates']) > 0:
                    text = result['candidates'][0]['content']['parts'][0]['text']
                    print(f"[OK] 성공! (모델: {model_name}, 버전: {api_version})")
                    print(f"   응답: {text[:100]}...")
                    success = True
                    working_model = f"{api_version}/{model_name}"
                    break
            else:
                error_data = response.json() if response.headers.get('content-type', '').startswith('application/json') else {}
                error_msg = error_data.get('error', {}).get('message', response.text[:100])
                print(f"   [SKIP] {model_name} ({api_version}) 실패: {error_msg[:80]}")
                
        except Exception as e:
            print(f"   [SKIP] {model_name} ({api_version}) 오류: {str(e)[:80]}")
            continue
    
    print("\n" + "="*60)
    if success:
        print("[SUCCESS] Gemini API 키가 정상적으로 작동합니다!")
        print(f"[SUCCESS] 작동하는 모델: {working_model}")
        print("\n[INFO] 백엔드에서 이 모델을 사용하도록 설정하세요.")
        return True
    else:
        print("[FAIL] 모든 모델 테스트 실패")
        print("\n가능한 원인:")
        print("1. API 키가 잘못되었거나 만료되었습니다")
        print("2. API 키에 필요한 권한이 없습니다")
        print("3. 할당량이 초과되었습니다")
        print("4. 네트워크 연결 문제")
        print("\n[INFO] Google AI Studio에서 새 API 키를 발급받아보세요:")
        print("   https://aistudio.google.com/app/apikey")
        return False

if __name__ == "__main__":
    print("="*60)
    print("Gemini API 키 테스트")
    print("="*60)
    print()
    
    result = test_gemini_api()
    
    print()
    print("="*60)
    sys.exit(0 if result else 1)

