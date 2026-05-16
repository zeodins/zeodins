<template>
  <div class="borrow-page">
    <div class="page-toolbar">
      <h2>借阅管理</h2>
      <div class="toolbar-actions">
        <el-tag size="large" type="info" effect="plain">{{ stats.borrowing }} 本借出中</el-tag>
        <el-tag size="large" type="success" effect="plain">{{ stats.returned }} 本已归还</el-tag>
        <el-button @click="loadData"><el-icon><Refresh /></el-icon>刷新</el-button>
      </div>
    </div>

    <div class="table-card">
      <el-table :data="tableData" stripe v-loading="loading"
        :header-cell-style="{ background: '#fafafa', color: '#333', fontWeight: 600 }">
        <el-table-column prop="id" label="编号" width="70" align="center" />
        <el-table-column label="图书" min-width="200">
          <template #default="{ row }">
            <div class="borrow-book-cell">
              <el-icon :size="18" color="#667eea"><Notebook /></el-icon>
              <span>{{ row.bookTitle || '未知图书' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="借阅人" width="120">
          <template #default="{ row }">
            <div class="user-cell">
              <el-icon><User /></el-icon>
              <span>{{ row.userName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="borrowTime" label="借阅时间" width="180" />
        <el-table-column label="归还时间" width="180">
          <template #default="{ row }">
            <span v-if="row.returnTime">{{ row.returnTime }}</span>
            <span v-else style="color: #ccc">--</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'warning' : 'success'" effect="plain" round>
              {{ row.status === 0 ? '借出中' : '已归还' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="primary" size="small"
              @click="handleReturn(row.id)" round>
              确认归还
            </el-button>
            <span v-else style="color: #ccc; font-size: 13px">已完成</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination v-model:current-page="page" :page-size="size" :total="total"
          layout="total, sizes, prev, pager, next" :page-sizes="[5, 10, 20]"
          background @size-change="handleSizeChange" @current-change="loadData" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getBorrowRecords, returnBook } from '../api'

const tableData = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const stats = reactive({ borrowing: 0, returned: 0 })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getBorrowRecords(page.value, size.value)
    const d = res.data.data
    tableData.value = d.records || []
    total.value = d.total || 0
    stats.borrowing = (d.records || []).filter(r => r.status === 0).length
    stats.returned = (d.records || []).filter(r => r.status === 1).length
  } finally { loading.value = false }
}

const handleSizeChange = (s) => { size.value = s; loadData() }

const handleReturn = async (recordId) => {
  try {
    await returnBook(recordId)
    ElMessage.success('归还成功')
    loadData()
  } catch (e) { ElMessage.error('归还失败') }
}

onMounted(loadData)
</script>

<style scoped>
.borrow-page { max-width: 1400px; margin: 0 auto; }

.page-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.page-toolbar h2 { font-size: 18px; font-weight: 600; color: #1a1a2e; }

.toolbar-actions { display: flex; align-items: center; gap: 12px; }

.table-card {
  background: #fff;
  border-radius: 12px;
  padding: 4px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}

.borrow-book-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 6px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 20px 0 8px;
}
</style>
