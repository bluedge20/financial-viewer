"""
OpenDART 회사 고유번호 다운로드 및 파싱
"""
import os
import sys
import requests
import zipfile
import xml.etree.ElementTree as ET
from config import DART_API_KEY

# Windows 터미널 인코딩 설정
if sys.platform == 'win32':
    sys.stdout.reconfigure(encoding='utf-8')


def download_corp_code():
    """
    회사 고유번호 ZIP 파일 다운로드
    
    Returns:
        str: 다운로드된 ZIP 파일 경로
    """
    print("[*] 회사 고유번호 파일 다운로드 중...")
    
    url = "https://opendart.fss.or.kr/api/corpCode.xml"
    params = {
        'crtfc_key': DART_API_KEY
    }
    
    try:
        # API 요청
        response = requests.get(url, params=params)
        
        # 응답 확인
        if response.status_code != 200:
            print(f"[X] 다운로드 실패: HTTP {response.status_code}")
            return None
        
        # ZIP 파일 저장
        zip_filename = "corpCode.zip"
        with open(zip_filename, 'wb') as f:
            f.write(response.content)
        
        print(f"[OK] ZIP 파일 다운로드 완료: {zip_filename}")
        return zip_filename
    
    except Exception as e:
        print(f"[X] 다운로드 중 오류 발생: {e}")
        return None


def extract_corp_code_xml(zip_filename):
    """
    ZIP 파일에서 XML 추출
    
    Args:
        zip_filename: ZIP 파일 경로
    
    Returns:
        str: 추출된 XML 파일 경로
    """
    print("\n[*] ZIP 파일 압축 해제 중...")
    
    try:
        with zipfile.ZipFile(zip_filename, 'r') as zip_ref:
            # ZIP 파일 내용 확인
            file_list = zip_ref.namelist()
            print(f"    압축 파일 내용: {file_list}")
            
            # 압축 해제
            zip_ref.extractall('.')
            
            # XML 파일명 (보통 CORPCODE.xml)
            xml_filename = file_list[0] if file_list else None
            
            if xml_filename:
                print(f"[OK] XML 파일 추출 완료: {xml_filename}")
                return xml_filename
            else:
                print("[X] XML 파일을 찾을 수 없습니다.")
                return None
    
    except Exception as e:
        print(f"[X] 압축 해제 중 오류 발생: {e}")
        return None


def parse_corp_code_xml(xml_filename, output_filename="corp_codes.txt"):
    """
    XML 파일을 파싱하여 회사 정보 추출
    
    Args:
        xml_filename: XML 파일 경로
        output_filename: 출력 텍스트 파일명
    
    Returns:
        list: 회사 정보 리스트
    """
    print(f"\n[*] XML 파일 파싱 중...")
    
    try:
        # XML 파싱
        tree = ET.parse(xml_filename)
        root = tree.getroot()
        
        companies = []
        
        # 각 회사 정보 추출
        for idx, corp in enumerate(root.findall('list'), 1):
            corp_code = corp.find('corp_code').text if corp.find('corp_code') is not None else ''
            corp_name = corp.find('corp_name').text if corp.find('corp_name') is not None else ''
            stock_code = corp.find('stock_code').text if corp.find('stock_code') is not None else ''
            modify_date = corp.find('modify_date').text if corp.find('modify_date') is not None else ''
            
            company_info = {
                'corp_code': corp_code,
                'corp_name': corp_name,
                'stock_code': stock_code,
                'modify_date': modify_date
            }
            
            companies.append(company_info)
        
        print(f"[OK] 총 {len(companies)}개 회사 정보 파싱 완료!")
        
        # 텍스트 파일로 저장
        save_to_text_file(companies, output_filename)
        
        return companies
    
    except Exception as e:
        print(f"[X] XML 파싱 중 오류 발생: {e}")
        return []


def save_to_text_file(companies, filename):
    """
    회사 정보를 텍스트 파일로 저장
    
    Args:
        companies: 회사 정보 리스트
        filename: 저장할 파일명
    """
    print(f"\n[*] 텍스트 파일로 저장 중...")
    
    try:
        with open(filename, 'w', encoding='utf-8') as f:
            # 헤더
            f.write("="*80 + "\n")
            f.write("OpenDART 회사 고유번호 목록\n")
            f.write("="*80 + "\n\n")
            
            # 상장회사만 필터링하여 상위에 표시
            listed_companies = [c for c in companies if c['stock_code'].strip()]
            unlisted_companies = [c for c in companies if not c['stock_code'].strip()]
            
            # 상장회사
            f.write(f"[상장회사] 총 {len(listed_companies)}개\n")
            f.write("-"*80 + "\n")
            for company in listed_companies[:100]:  # 상위 100개만
                f.write(f"회사명: {company['corp_name']:<30} ")
                f.write(f"고유번호: {company['corp_code']:<10} ")
                f.write(f"종목코드: {company['stock_code']:<10}\n")
            
            f.write(f"\n... 외 {len(listed_companies) - 100}개 회사\n\n" if len(listed_companies) > 100 else "\n")
            
            # 비상장회사
            f.write(f"[비상장회사] 총 {len(unlisted_companies)}개\n")
            f.write("-"*80 + "\n")
            for company in unlisted_companies[:50]:  # 상위 50개만
                f.write(f"회사명: {company['corp_name']:<30} ")
                f.write(f"고유번호: {company['corp_code']:<10}\n")
            
            f.write(f"\n... 외 {len(unlisted_companies) - 50}개 회사\n" if len(unlisted_companies) > 50 else "\n")
        
        print(f"[OK] 파일 저장 완료: {filename}")
    
    except Exception as e:
        print(f"[X] 파일 저장 중 오류 발생: {e}")


def search_company(companies, keyword):
    """
    회사명으로 검색
    
    Args:
        companies: 회사 정보 리스트
        keyword: 검색 키워드
    
    Returns:
        list: 검색 결과
    """
    results = [c for c in companies if keyword.lower() in c['corp_name'].lower()]
    return results


# 메인 실행
if __name__ == "__main__":
    print("="*80)
    print("OpenDART 회사 고유번호 다운로드")
    print("="*80)
    
    # 1단계: ZIP 파일 다운로드
    zip_file = download_corp_code()
    
    if not zip_file:
        print("\n[X] 다운로드 실패!")
        exit(1)
    
    # 2단계: ZIP 파일 압축 해제
    xml_file = extract_corp_code_xml(zip_file)
    
    if not xml_file:
        print("\n[X] 압축 해제 실패!")
        exit(1)
    
    # 3단계: XML 파싱
    companies = parse_corp_code_xml(xml_file)
    
    if not companies:
        print("\n[X] 파싱 실패!")
        exit(1)
    
    # 4단계: 검색 예제
    print("\n" + "="*80)
    print("[검색] 회사 검색 예제")
    print("="*80)
    
    # 삼성전자 검색
    keyword = "삼성전자"
    print(f"\n'{keyword}' 검색 결과:")
    results = search_company(companies, keyword)
    
    for company in results:
        print(f"\n  회사명: {company['corp_name']}")
        print(f"  고유번호: {company['corp_code']}")
        print(f"  종목코드: {company['stock_code'] if company['stock_code'] else '(비상장)'}")
        print(f"  최종변경일: {company['modify_date']}")
    
    print("\n" + "="*80)
    print("[OK] 모든 작업이 완료되었습니다!")
    print("="*80)
