<template>
  <div class="app-container">
    <header class="header">
      <h1>📊 재무제표 시각화</h1>
      <p>OpenDART API를 활용한 기업 재무정보 조회</p>
    </header>

    <main class="main-content">
      <!-- 회사 검색 섹션 -->
      <section class="search-section">
        <form @submit.prevent="searchCompany" class="search-box">
          <input
            v-model="searchQuery"
            type="text"
            placeholder="회사명을 입력하세요 (예: 삼성전자)"
            class="search-input"
          />
          <button type="submit" class="search-button">검색</button>
        </form>

        <!-- 검색 결과 -->
        <div v-if="companies.length > 0" class="company-list">
          <h3>검색 결과 ({{companies.length}}개)</h3>
          <div class="company-grid">
            <div
              v-for="company in companies"
              :key="company.corpCode"
              @click="selectCompany(company)"
              class="company-card"
              :class="{ selected: selectedCompany && selectedCompany.corpCode === company.corpCode }"
            >
              <div class="company-name">{{ company.corpName }}</div>
              <div class="company-info">
                <span class="corp-code">고유번호: {{ company.corpCode }}</span>
                <span v-if="company.stockCode" class="stock-code">
                  종목코드: {{ company.stockCode }}
                </span>
                <span v-else class="unlisted">비상장</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 재무제표 조회 섹션 -->
      <section v-if="selectedCompany" class="financial-section">
        <h2>{{ selectedCompany.corpName }} 재무제표</h2>
        
        <form @submit.prevent="loadFinancialData" class="filters">
          <div class="filter-group">
            <label>사업연도:</label>
            <select v-model="selectedYear" class="select-input">
              <option value="2023">2023년</option>
              <option value="2022">2022년</option>
              <option value="2021">2021년</option>
              <option value="2020">2020년</option>
              <option value="2019">2019년</option>
              <option value="2018">2018년</option>
            </select>
          </div>

          <div class="filter-group">
            <label>보고서:</label>
            <select v-model="selectedReport" class="select-input">
              <option value="11011">사업보고서</option>
              <option value="11012">반기보고서</option>
              <option value="11013">1분기보고서</option>
              <option value="11014">3분기보고서</option>
            </select>
          </div>

          <button type="submit" class="load-button">
            조회하기
          </button>
        </form>

        <!-- 로딩 -->
        <div v-if="loading" class="loading">
          <div class="spinner"></div>
          <p>데이터를 불러오는 중...</p>
        </div>

        <!-- 재무제표 데이터 -->
        <div v-if="!loading && financialData.length > 0" class="financial-data">
          <!-- AI 설명 섹션 -->
          <div class="ai-explanation-section">
            <div class="explanation-header">
              <h3>🤖 AI 재무제표 설명</h3>
              <button 
                @click="getAIExplanation" 
                :disabled="explaining"
                class="explain-button"
              >
                {{ explaining ? '설명 생성 중...' : 'AI로 쉽게 설명받기' }}
              </button>
            </div>
            
            <div v-if="explanationLoading" class="explanation-loading">
              <div class="spinner"></div>
              <p>AI가 재무제표를 분석하고 있습니다...</p>
            </div>
            
            <div v-if="aiExplanation" class="explanation-content">
              <div class="explanation-text" v-html="formatExplanation(aiExplanation)"></div>
            </div>
            
            <div v-if="explanationError" class="explanation-error">
              <p>❌ {{ explanationError }}</p>
            </div>
          </div>
          
          <!-- 디버깅: 전체 데이터 개수 표시 -->
          <div class="debug-info" style="background: #f0f0f0; padding: 15px; margin-bottom: 20px; border-radius: 8px;">
            <h3>📊 데이터 로드 성공!</h3>
            <p><strong>총 데이터:</strong> {{ financialData.length }}개</p>
            <p><strong>재무상태표(BS):</strong> {{ getBalanceSheetData().length }}개</p>
            <p><strong>손익계산서(IS):</strong> {{ getIncomeStatementData().length }}개</p>
            
            <hr style="margin: 15px 0;">
            <h4>첫 번째 데이터 샘플:</h4>
            <pre style="background: white; padding: 10px; border-radius: 5px; overflow-x: auto; font-size: 12px;">{{ financialData[0] }}</pre>
          </div>
          
          <!-- 재무상태표 -->
          <div class="data-section">
            <h3>📋 재무상태표 {{ getFinancialType('BS') }}</h3>
            <FinancialChart
              :data="getBalanceSheetData()"
              chart-type="bar"
              title="자산/부채/자본"
            />
            <FinancialTable :data="getBalanceSheetData()" />
          </div>

          <!-- 손익계산서 -->
          <div class="data-section">
            <h3>💰 손익계산서 {{ getFinancialType('IS') }}</h3>
            <FinancialChart
              :data="getIncomeStatementData()"
              chart-type="line"
              title="매출/이익"
            />
            <FinancialTable :data="getIncomeStatementData()" />
          </div>
        </div>

        <!-- 데이터 없음 -->
        <div v-if="!loading && financialData.length === 0 && dataLoaded" class="no-data">
          <p>조회된 재무제표 데이터가 없습니다.</p>
        </div>
      </section>
    </main>
  </div>
</template>

<script>
import { ref } from 'vue';
import axios from 'axios';
import FinancialChart from './components/FinancialChart.vue';
import FinancialTable from './components/FinancialTable.vue';

export default {
  name: 'App',
  components: {
    FinancialChart,
    FinancialTable
  },
  setup() {
    const searchQuery = ref('');
    const companies = ref([]);
    const selectedCompany = ref(null);
    const selectedYear = ref('2023');
    const selectedReport = ref('11011');
    const financialData = ref([]);
    const loading = ref(false);
    const dataLoaded = ref(false);
    const aiExplanation = ref('');
    const explanationLoading = ref(false);
    const explanationError = ref('');
    const explaining = ref(false);

    const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

    // 회사 검색
    const searchCompany = async () => {
      if (!searchQuery.value.trim()) {
        alert('회사명을 입력해주세요.');
        return;
      }

      loading.value = true;
      try {
        const response = await axios.post(`${API_BASE_URL}/search/company`, {
          companyName: searchQuery.value
        });

        if (response.data.success) {
          companies.value = response.data.data;
          if (companies.value.length === 0) {
            alert('검색 결과가 없습니다.');
          }
        }
      } catch (error) {
        console.error('검색 오류:', error);
        alert('회사 검색 중 오류가 발생했습니다.');
      } finally {
        loading.value = false;
      }
    };

    // 회사 선택
    const selectCompany = (company) => {
      selectedCompany.value = company;
      financialData.value = [];
      dataLoaded.value = false;
    };

    // 재무제표 데이터 로드
    const loadFinancialData = async () => {
      if (!selectedCompany.value) return;

      loading.value = true;
      dataLoaded.value = false;

      try {
        const response = await axios.post(`${API_BASE_URL}/financial/statement`, {
          corpCode: selectedCompany.value.corpCode,
          bsnsYear: selectedYear.value,
          reprtCode: selectedReport.value
        });

        if (response.data.success) {
          financialData.value = response.data.data;
          dataLoaded.value = true;
          
          // 디버깅: 받아온 데이터 확인
          console.log('전체 데이터:', response.data.data.length, '개');
          console.log('첫 번째 데이터:', response.data.data[0]);
          console.log('재무상태표 데이터:', getBalanceSheetData().length, '개');
          console.log('손익계산서 데이터:', getIncomeStatementData().length, '개');
        }
      } catch (error) {
        console.error('재무제표 조회 오류:', error);
        alert('재무제표 조회 중 오류가 발생했습니다.');
      } finally {
        loading.value = false;
      }
    };

    // 재무상태표 데이터 추출
    const getBalanceSheetData = () => {
      // CFS(연결) 우선, 없으면 OFS(개별) 사용
      const cfsData = financialData.value.filter(
        item => item.fs_div === 'CFS' && item.sj_div === 'BS'
      );
      const ofsData = financialData.value.filter(
        item => item.fs_div === 'OFS' && item.sj_div === 'BS'
      );
      
      // 데이터가 있으면 모두 반환 (필터 제거)
      return cfsData.length > 0 ? cfsData : ofsData;
    };

    // 손익계산서 데이터 추출
    const getIncomeStatementData = () => {
      // CFS(연결) 우선, 없으면 OFS(개별) 사용
      const cfsData = financialData.value.filter(
        item => item.fs_div === 'CFS' && item.sj_div === 'IS'
      );
      const ofsData = financialData.value.filter(
        item => item.fs_div === 'OFS' && item.sj_div === 'IS'
      );
      
      // 데이터가 있으면 모두 반환 (필터 제거)
      return cfsData.length > 0 ? cfsData : ofsData;
    };

    // 재무제표 타입 표시 (연결/개별)
    const getFinancialType = (statementType) => {
      const data = financialData.value.filter(item => item.sj_div === statementType);
      if (data.length === 0) return '';
      
      const hasCFS = data.some(item => item.fs_div === 'CFS');
      return hasCFS ? '(연결)' : '(개별)';
    };

    // AI로 재무제표 설명 받기
    const getAIExplanation = async () => {
      if (!selectedCompany.value || financialData.value.length === 0) {
        alert('재무제표 데이터를 먼저 조회해주세요.');
        return;
      }

      explaining.value = true;
      explanationLoading.value = true;
      explanationError.value = '';
      aiExplanation.value = '';

      try {
        // 재무제표 데이터를 JSON 문자열로 변환
        const financialDataJson = JSON.stringify(financialData.value, null, 2);

        const response = await axios.post(`${API_BASE_URL}/financial/explain`, {
          companyName: selectedCompany.value.corpName,
          year: selectedYear.value,
          reportType: selectedReport.value,
          financialDataJson: financialDataJson
        });

        if (response.data.success) {
          aiExplanation.value = response.data.explanation;
        } else {
          explanationError.value = response.data.message || '설명 생성에 실패했습니다.';
        }
      } catch (error) {
        console.error('AI 설명 요청 오류:', error);
        explanationError.value = 'AI 설명을 생성하는 중 오류가 발생했습니다: ' + (error.response?.data?.message || error.message);
      } finally {
        explaining.value = false;
        explanationLoading.value = false;
      }
    };

    // 설명 텍스트 포맷팅 (마크다운 스타일을 HTML로 변환)
    const formatExplanation = (text) => {
      if (!text) return '';
      
      // **텍스트** -> <strong>텍스트</strong>
      let formatted = text.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>');
      
      // 숫자로 시작하는 줄을 제목으로 처리
      formatted = formatted.replace(/^(\d+\.\s+\*\*.*?\*\*)/gm, '<h4>$1</h4>');
      
      // 줄바꿈 처리
      formatted = formatted.replace(/\n\n/g, '</p><p>');
      formatted = formatted.replace(/\n/g, '<br>');
      
      return `<p>${formatted}</p>`;
    };

    return {
      searchQuery,
      companies,
      selectedCompany,
      selectedYear,
      selectedReport,
      financialData,
      loading,
      dataLoaded,
      searchCompany,
      selectCompany,
      loadFinancialData,
      getBalanceSheetData,
      getIncomeStatementData,
      getFinancialType,
      getAIExplanation,
      formatExplanation,
      aiExplanation,
      explanationLoading,
      explanationError,
      explaining
    };
  }
};
</script>

<style scoped>
.app-container {
  min-height: 100vh;
  padding: 20px;
}

.header {
  background: white;
  padding: 30px;
  border-radius: 15px;
  text-align: center;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  margin-bottom: 30px;
}

.header h1 {
  color: #667eea;
  font-size: 2.5em;
  margin-bottom: 10px;
}

.header p {
  color: #666;
  font-size: 1.1em;
}

.main-content {
  max-width: 1400px;
  margin: 0 auto;
}

.search-section {
  background: white;
  padding: 30px;
  border-radius: 15px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  margin-bottom: 30px;
}

.search-box {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.search-input {
  flex: 1;
  padding: 15px;
  font-size: 1.1em;
  border: 2px solid #667eea;
  border-radius: 10px;
  outline: none;
}

.search-input:focus {
  border-color: #764ba2;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.search-button {
  padding: 15px 40px;
  font-size: 1.1em;
  font-weight: bold;
  color: white;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 10px;
  cursor: pointer;
  transition: transform 0.2s;
}

.search-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.3);
}

.company-list h3 {
  color: #333;
  margin-bottom: 15px;
}

.company-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 15px;
}

.company-card {
  padding: 20px;
  border: 2px solid #e0e0e0;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
}

.company-card:hover {
  border-color: #667eea;
  transform: translateY(-3px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.company-card.selected {
  border-color: #667eea;
  background: #f0f4ff;
}

.company-name {
  font-size: 1.2em;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
}

.company-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
  font-size: 0.9em;
  color: #666;
}

.stock-code {
  color: #667eea;
  font-weight: bold;
}

.unlisted {
  color: #999;
}

.financial-section {
  background: white;
  padding: 30px;
  border-radius: 15px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.financial-section h2 {
  color: #667eea;
  margin-bottom: 20px;
}

.filters {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
  flex-wrap: wrap;
  align-items: end;
}

.filter-group {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.filter-group label {
  font-weight: bold;
  color: #333;
}

.select-input {
  padding: 10px 15px;
  font-size: 1em;
  border: 2px solid #667eea;
  border-radius: 8px;
  outline: none;
  background: white;
  cursor: pointer;
}

.load-button {
  padding: 10px 30px;
  font-size: 1em;
  font-weight: bold;
  color: white;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.2s;
}

.load-button:hover {
  transform: translateY(-2px);
}

.loading {
  text-align: center;
  padding: 50px;
}

.spinner {
  width: 50px;
  height: 50px;
  border: 5px solid #f3f3f3;
  border-top: 5px solid #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.data-section {
  margin-bottom: 40px;
}

.data-section h3 {
  color: #333;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 3px solid #667eea;
}

.no-data {
  text-align: center;
  padding: 50px;
  color: #999;
  font-size: 1.2em;
}

/* AI 설명 섹션 */
.ai-explanation-section {
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 25px;
  border-radius: 15px;
  margin-bottom: 30px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.explanation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.explanation-header h3 {
  color: #667eea;
  margin: 0;
}

.explain-button {
  padding: 12px 25px;
  font-size: 1em;
  font-weight: bold;
  color: white;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.explain-button:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(245, 87, 108, 0.4);
}

.explain-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.explanation-loading {
  text-align: center;
  padding: 30px;
}

.explanation-content {
  background: white;
  padding: 25px;
  border-radius: 10px;
  margin-top: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.explanation-text {
  line-height: 1.8;
  color: #333;
  font-size: 1.05em;
}

.explanation-text h4 {
  color: #667eea;
  margin-top: 20px;
  margin-bottom: 10px;
  font-size: 1.2em;
}

.explanation-text strong {
  color: #764ba2;
}

.explanation-text p {
  margin-bottom: 15px;
}

.explanation-error {
  background: #fee;
  color: #c33;
  padding: 15px;
  border-radius: 8px;
  margin-top: 20px;
  border-left: 4px solid #c33;
}
</style>

