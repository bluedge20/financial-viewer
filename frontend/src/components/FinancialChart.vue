<template>
  <div class="chart-container">
    <canvas ref="chartCanvas"></canvas>
  </div>
</template>

<script>
import { ref, onMounted, watch } from 'vue';
import { Chart, registerables } from 'chart.js';

Chart.register(...registerables);

export default {
  name: 'FinancialChart',
  props: {
    data: {
      type: Array,
      required: true
    },
    chartType: {
      type: String,
      default: 'bar'
    },
    title: {
      type: String,
      default: '재무 데이터'
    }
  },
  setup(props) {
    const chartCanvas = ref(null);
    let chartInstance = null;

    const formatAmount = (amountStr) => {
      if (!amountStr) return 0;
      const amount = parseInt(amountStr.replace(/,/g, ''));
      return amount / 100000000; // 억 단위로 변환
    };

    const createChart = () => {
      if (!chartCanvas.value || props.data.length === 0) return;

      // 기존 차트 제거
      if (chartInstance) {
        chartInstance.destroy();
      }

      const ctx = chartCanvas.value.getContext('2d');
      
      const labels = props.data.map(item => item.account_nm);
      const currentData = props.data.map(item => formatAmount(item.thstrm_amount));
      const previousData = props.data.map(item => formatAmount(item.frmtrm_amount));

      chartInstance = new Chart(ctx, {
        type: props.chartType,
        data: {
          labels: labels,
          datasets: [
            {
              label: '당기 (억원)',
              data: currentData,
              backgroundColor: 'rgba(102, 126, 234, 0.6)',
              borderColor: 'rgba(102, 126, 234, 1)',
              borderWidth: 2
            },
            {
              label: '전기 (억원)',
              data: previousData,
              backgroundColor: 'rgba(118, 75, 162, 0.6)',
              borderColor: 'rgba(118, 75, 162, 1)',
              borderWidth: 2
            }
          ]
        },
        options: {
          responsive: true,
          maintainAspectRatio: true,
          plugins: {
            title: {
              display: true,
              text: props.title,
              font: {
                size: 18
              }
            },
            legend: {
              display: true,
              position: 'top'
            },
            tooltip: {
              callbacks: {
                label: function(context) {
                  let label = context.dataset.label || '';
                  if (label) {
                    label += ': ';
                  }
                  label += context.parsed.y.toLocaleString() + '억원';
                  return label;
                }
              }
            }
          },
          scales: {
            y: {
              beginAtZero: true,
              ticks: {
                callback: function(value) {
                  return value.toLocaleString() + '억';
                }
              }
            }
          }
        }
      });
    };

    onMounted(() => {
      createChart();
    });

    watch(() => props.data, () => {
      createChart();
    });

    return {
      chartCanvas
    };
  }
};
</script>

<style scoped>
.chart-container {
  position: relative;
  height: 400px;
  margin: 20px 0;
}
</style>

