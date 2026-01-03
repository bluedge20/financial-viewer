"""
OpenDART API 사용 예제
공시 정보를 조회하는 간단한 예제입니다.
"""
import requests
from config import DART_API_KEY, DART_API_BASE_URL


def get_company_info(corp_code):
    """
    기업 개황 정보 조회
    
    Args:
        corp_code: 기업 고유번호 (8자리)
    
    Returns:
        dict: 기업 정보
    """
    url = f"{DART_API_BASE_URL}/company.json"
    params = {
        'crtfc_key': DART_API_KEY,
        'corp_code': corp_code
    }
    
    response = requests.get(url, params=params)
    return response.json()


def get_disclosure_list(corp_code=None, bgn_de=None, end_de=None, page_no=1, page_count=10):
    """
    공시 목록 조회
    
    Args:
        corp_code: 기업 고유번호 (선택)
        bgn_de: 시작일 (YYYYMMDD)
        end_de: 종료일 (YYYYMMDD)
        page_no: 페이지 번호
        page_count: 페이지당 건수
    
    Returns:
        dict: 공시 목록
    """
    url = f"{DART_API_BASE_URL}/list.json"
    params = {
        'crtfc_key': DART_API_KEY,
        'page_no': page_no,
        'page_count': page_count
    }
    
    if corp_code:
        params['corp_code'] = corp_code
    if bgn_de:
        params['bgn_de'] = bgn_de
    if end_de:
        params['end_de'] = end_de
    
    response = requests.get(url, params=params)
    return response.json()


# 사용 예제
if __name__ == "__main__":
    print("=" * 50)
    print("OpenDART API 테스트")
    print("=" * 50)
    
    # 예제: 삼성전자 공시 조회 (고유번호: 00126380)
    print("\n📋 최근 공시 목록 조회 중...")
    
    try:
        result = get_disclosure_list(
            bgn_de='20240101',
            end_de='20241231',
            page_count=5
        )
        
        if result['status'] == '000':
            print("\n✅ 조회 성공!")
            print(f"총 {result.get('total_count', 0)}건의 공시가 있습니다.\n")
            
            if 'list' in result:
                for idx, item in enumerate(result['list'], 1):
                    print(f"{idx}. [{item.get('corp_name')}] {item.get('report_nm')}")
                    print(f"   접수일: {item.get('rcept_dt')}")
                    print()
        else:
            print(f"❌ 오류: {result.get('message')}")
            
    except Exception as e:
        print(f"❌ 에러 발생: {e}")




