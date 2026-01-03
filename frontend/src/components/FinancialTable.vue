<template>
  <div class="table-container">
    <table class="financial-table">
      <thead>
        <tr>
          <th>계정과목</th>
          <th>당기</th>
          <th>당기금액</th>
          <th>전기</th>
          <th>전기금액</th>
          <th>증감율</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="(item, index) in data" :key="index">
          <td class="account-name">{{ item.account_nm }}</td>
          <td class="period">{{ item.thstrm_nm }}</td>
          <td class="amount">{{ formatAmount(item.thstrm_amount) }}</td>
          <td class="period">{{ item.frmtrm_nm }}</td>
          <td class="amount">{{ formatAmount(item.frmtrm_amount) }}</td>
          <td class="rate" :class="getRateClass(item)">
            {{ calculateChangeRate(item) }}
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script>
export default {
  name: 'FinancialTable',
  props: {
    data: {
      type: Array,
      required: true
    }
  },
  setup() {
    const formatAmount = (amountStr) => {
      if (!amountStr) return '-';
      const amount = parseInt(amountStr.replace(/,/g, ''));
      const billion = amount / 100000000;
      return billion.toLocaleString(undefined, {
        maximumFractionDigits: 0
      }) + ' 억원';
    };

    const calculateChangeRate = (item) => {
      const current = parseInt(item.thstrm_amount?.replace(/,/g, '') || '0');
      const previous = parseInt(item.frmtrm_amount?.replace(/,/g, '') || '0');
      
      if (previous === 0) return '-';
      
      const rate = ((current - previous) / previous * 100).toFixed(2);
      return rate > 0 ? `+${rate}%` : `${rate}%`;
    };

    const getRateClass = (item) => {
      const current = parseInt(item.thstrm_amount?.replace(/,/g, '') || '0');
      const previous = parseInt(item.frmtrm_amount?.replace(/,/g, '') || '0');
      
      if (current > previous) return 'positive';
      if (current < previous) return 'negative';
      return 'neutral';
    };

    return {
      formatAmount,
      calculateChangeRate,
      getRateClass
    };
  }
};
</script>

<style scoped>
.table-container {
  overflow-x: auto;
  margin: 20px 0;
  border-radius: 10px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.financial-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
}

.financial-table thead {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.financial-table th {
  padding: 15px;
  text-align: center;
  font-weight: bold;
  font-size: 1em;
}

.financial-table tbody tr {
  border-bottom: 1px solid #e0e0e0;
  transition: background-color 0.2s;
}

.financial-table tbody tr:hover {
  background-color: #f5f7ff;
}

.financial-table tbody tr:last-child {
  border-bottom: none;
}

.financial-table td {
  padding: 12px 15px;
  text-align: center;
}

.account-name {
  font-weight: bold;
  color: #333;
  text-align: left;
}

.amount {
  font-family: 'Courier New', monospace;
  font-weight: bold;
  color: #667eea;
}

.period {
  color: #666;
  font-size: 0.9em;
}

.rate {
  font-weight: bold;
  font-size: 1.1em;
}

.rate.positive {
  color: #4caf50;
}

.rate.negative {
  color: #f44336;
}

.rate.neutral {
  color: #999;
}
</style>

