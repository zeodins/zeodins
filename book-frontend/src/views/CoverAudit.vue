<template>
  <div class="audit-page">
    <div class="page-toolbar">
      <h2>封面审核</h2>
      <el-tag type="warning" size="large" effect="plain">{{ pendingCount }} 张待审核</el-tag>
    </div>

    <div class="audit-grid" v-loading="loading">
      <div class="audit-card" v-for="item in list" :key="item.id">
        <div class="audit-cover">
          <img :src="'/api/cover/' + item.id" @error="onImgError" />
        </div>
        <div class="audit-info">
          <div class="audit-meta">
            <span class="audit-file">{{ item.fileName }}</span>
            <span class="audit-size">{{ formatSize(item.fileSize) }}</span>
          </div>
          <div class="audit-book">图书ID: {{ item.bookId || '未关联' }}</div>
          <div class="audit-time">{{ item.uploadTime }}</div>
          <div class="audit-actions">
            <el-button type="success" @click="doAudit(item.id, 1)" :loading="auditing === item.id">
              <el-icon><Select /></el-icon>通过
            </el-button>
            <el-button type="danger" @click="doAudit(item.id, 2)" :loading="auditing === item.id">
              <el-icon><CloseBold /></el-icon>拒绝
            </el-button>
          </div>
        </div>
      </div>
      <el-empty v-if="!loading && list.length === 0" description="暂无待审核封面">
        <el-icon :size="60" color="#ddd"><Picture /></el-icon>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getPendingCovers, auditCover } from '../api'

const list = ref([])
const loading = ref(false)
const auditing = ref(null)
const pendingCount = ref(0)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getPendingCovers()
    list.value = res.data.data || []
    pendingCount.value = list.value.length
  } finally {
    loading.value = false
  }
}

const doAudit = async (id, status) => {
  auditing.value = id
  try {
    await auditCover(id, status)
    ElMessage.success(status === 1 ? '审核通过' : '已拒绝')
    loadData()
  } catch (e) {
    ElMessage.error('操作失败')
  } finally {
    auditing.value = null
  }
}

const formatSize = (bytes) => {
  if (!bytes) return '0 B'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1048576) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / 1048576).toFixed(1) + ' MB'
}

const onImgError = (e) => {
  e.target.style.display = 'none'
}

onMounted(loadData)
</script>

<style scoped>
.audit-page { max-width: 1400px; margin: 0 auto; }

.page-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.page-toolbar h2 { font-size: 18px; font-weight: 600; color: #1a1a2e; }

.audit-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.audit-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  transition: transform 0.2s;
}

.audit-card:hover { transform: translateY(-2px); }

.audit-cover {
  height: 200px;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.audit-cover img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.audit-info { padding: 16px; }

.audit-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.audit-file {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 180px;
}

.audit-size {
  font-size: 12px;
  color: #999;
}

.audit-book { font-size: 13px; color: #666; margin-bottom: 4px; }

.audit-time { font-size: 12px; color: #bbb; margin-bottom: 12px; }

.audit-actions { display: flex; gap: 10px; }

.audit-actions .el-button { flex: 1; }
</style>
