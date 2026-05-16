<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card" v-for="stat in stats" :key="stat.label">
        <div class="stat-icon" :style="{ background: stat.bg }">
          <el-icon :size="22"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-row">
      <div class="chart-card">
        <div class="chart-header">
          <h3>热门图书 Top 6</h3>
          <el-tag size="small" type="info">借阅排行</el-tag>
        </div>
        <div class="top-books" v-loading="topLoading">
          <div class="top-book-item" v-for="(book, idx) in topBooks" :key="book.id">
            <div class="rank" :class="'rank-' + (idx + 1)">
              <span v-if="idx < 3" class="rank-medal">{{ ['🥇','🥈','🥉'][idx] }}</span>
              <span v-else class="rank-num">{{ idx + 1 }}</span>
            </div>
            <div class="book-info">
              <div class="book-title">{{ book.title }}</div>
              <div class="book-meta">{{ book.author }} · {{ book.publisher }}</div>
            </div>
            <el-progress :percentage="Math.min((idx < 3 ? 90 - idx*15 : 60 - idx*5), 95)"
              :stroke-width="6" :show-text="false" :color="progressColor(idx)" />
          </div>
          <el-empty v-if="!topLoading && topBooks.length === 0" description="暂无数据" />
        </div>
      </div>

      <div class="chart-card">
        <div class="chart-header">
          <h3>最新上架</h3>
          <el-tag size="small" type="success">最近添加</el-tag>
        </div>
        <div class="recent-books" v-loading="recentLoading">
          <div class="recent-item" v-for="book in recentBooks" :key="book.id">
            <div class="recent-cover">
              <el-icon :size="20"><Notebook /></el-icon>
            </div>
            <div class="recent-info">
              <div class="recent-title">{{ book.title }}</div>
              <div class="recent-meta">{{ book.author }}</div>
              <div class="recent-price">￥{{ book.price }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { getBookList, topBooks as fetchTopBooks } from '../api'

const stats = reactive([
  { label: '图书总数', value: 0, icon: 'Notebook', bg: 'linear-gradient(135deg, #667eea, #764ba2)' },
  { label: '在库可借', value: 0, icon: 'CircleCheck', bg: 'linear-gradient(135deg, #43e97b, #38f9d7)' },
  { label: '借出中', value: 0, icon: 'Clock', bg: 'linear-gradient(135deg, #fa709a, #fee140)' },
  { label: '分类数量', value: 5, icon: 'FolderOpened', bg: 'linear-gradient(135deg, #a18cd1, #fbc2eb)' }
])

const topBooks = ref([])
const recentBooks = ref([])
const topLoading = ref(true)
const recentLoading = ref(true)

const progressColor = (idx) => {
  const colors = ['#667eea', '#764ba2', '#43e97b', '#38f9d7', '#a18cd1', '#fa709a']
  return colors[idx] || '#667eea'
}

onMounted(async () => {
  try {
    const res = await getBookList(1, 100)
    const all = res.data.data.records || []
    stats[0].value = all.length
    stats[1].value = all.filter(b => b.stock > 0).length
    recentBooks.value = all.slice(0, 5)
  } catch (e) { /* ignore */ }
  recentLoading.value = false

  try {
    const res = await fetchTopBooks()
    topBooks.value = (res.data.data || []).slice(0, 6)
  } catch (e) { /* ignore */ }
  topLoading.value = false
})
</script>

<style scoped>
.dashboard { max-width: 1400px; margin: 0 auto; }

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 18px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  transition: transform 0.2s, box-shadow 0.2s;
  cursor: pointer;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0,0,0,0.08);
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.stat-value {
  font-size: 30px;
  font-weight: 700;
  color: #1a1a2e;
  line-height: 1;
}

.stat-label {
  font-size: 13px;
  color: #999;
  margin-top: 6px;
}

/* 图表区域 */
.charts-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.chart-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}

.chart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.chart-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
}

/* 热门图书 */
.top-books { min-height: 260px; }

.top-book-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 0;
  border-bottom: 1px solid #f5f5f5;
}

.top-book-item:last-child { border-bottom: none; }

.rank { width: 36px; text-align: center; flex-shrink: 0; }

.rank-medal { font-size: 24px; }

.rank-num {
  font-size: 14px;
  font-weight: 700;
  color: #bbb;
}

.book-info { flex: 1; min-width: 0; }

.book-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.book-meta { font-size: 12px; color: #aaa; margin-top: 2px; }

/* 最新上架 */
.recent-books { min-height: 260px; }

.recent-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 0;
  border-bottom: 1px solid #f5f5f5;
  cursor: pointer;
  transition: background 0.2s;
}

.recent-item:hover { background: #fafafa; border-radius: 6px; padding-left: 8px; }

.recent-item:last-child { border-bottom: none; }

.recent-cover {
  width: 44px;
  height: 56px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.recent-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.recent-meta { font-size: 12px; color: #999; margin-top: 2px; }

.recent-price {
  font-size: 16px;
  font-weight: 700;
  color: #e74c3c;
  margin-top: 4px;
}
</style>
