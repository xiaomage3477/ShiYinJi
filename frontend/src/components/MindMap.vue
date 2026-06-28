<template>
  <div class="mind-map-container" ref="chartContainer"></div>
</template>

<script>
import * as echarts from 'echarts'
export default {
  name: 'MindMap',
  props: { data: { type: [String, Object], default: null } },
  data() { return { chart: null } },
  mounted() { this.renderChart() },
  watch: { data() { this.renderChart() } },
  beforeDestroy() { if (this.chart) this.chart.dispose() },
  methods: {
    renderChart() {
      let treeData
      try {
        treeData = typeof this.data === 'string' ? JSON.parse(this.data) : this.data
      } catch (e) { return }
      if (!treeData || !treeData.name) return

      this.$nextTick(() => {
        if (!this.$refs.chartContainer) return
        if (this.chart) this.chart.dispose()
        this.chart = echarts.init(this.$refs.chartContainer)
        this.chart.setOption({
          tooltip: { trigger: 'item', triggerOn: 'mousemove' },
          series: [{
            type: 'tree',
            data: [treeData],
            top: '10%',
            left: '15%',
            bottom: '10%',
            right: '25%',
            symbolSize: 10,
            label: { position: 'left', verticalAlign: 'middle', align: 'right', fontSize: 13, color: '#303133' },
            leaves: { label: { position: 'right', verticalAlign: 'middle', align: 'left' } },
            expandAndCollapse: true,
            initialTreeDepth: 3,
            lineStyle: { color: '#c0c4cc', width: 1.5, curveness: 0.5 },
            itemStyle: { color: '#409EFF', borderColor: '#409EFF' },
            animationDuration: 550,
            animationDurationUpdate: 750
          }]
        })
        window.addEventListener('resize', () => { this.chart && this.chart.resize() })
      })
    }
  }
}
</script>

<style scoped>
.mind-map-container { width: 100%; height: 350px; }
</style>
