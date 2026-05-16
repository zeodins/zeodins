<template>
  <div class="category-page">
    <div class="page-toolbar">
      <h2>分类管理</h2>
      <el-button type="primary" @click="showAddDialog">
        <el-icon><Plus /></el-icon>新增分类
      </el-button>
    </div>

    <div class="category-grid" v-loading="loading">
      <div class="cate-card" v-for="c in tableData" :key="c.id">
        <div class="cate-icon">
          <el-icon :size="28"><FolderOpened /></el-icon>
        </div>
        <div class="cate-info">
          <h4>{{ c.name }}</h4>
          <p>父级ID: {{ c.parentId || '-' }} · 排序: {{ c.sort }}</p>
        </div>
        <el-tag size="small" effect="plain" type="info">ID: {{ c.id }}</el-tag>
      </div>
      <el-empty v-if="!loading && tableData.length === 0" description="暂无分类" />
    </div>

    <el-dialog title="新增分类" v-model="dialogVisible" width="420px" :close-on-click-modal="false">
      <el-form :model="form" label-width="80px">
        <el-form-item label="分类名称">
          <el-input v-model="form.name" placeholder="请输入分类名称" size="large" />
        </el-form-item>
        <el-form-item label="父分类ID">
          <el-input-number v-model="form.parentId" :min="0" :step="1" style="width:100%" size="large" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false" size="large">取消</el-button>
        <el-button type="primary" @click="handleSave" size="large" :disabled="!form.name">
          确认添加
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getCategories, addCategory } from '../api'

const tableData = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = ref({ parentId: 0 })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getCategories()
    tableData.value = res.data.data || []
  } finally { loading.value = false }
}

const showAddDialog = () => {
  form.value = { name: '', parentId: 0 }
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!form.value.name) { ElMessage.warning('请输入分类名称'); return }
  try {
    await addCategory(form.value.name, form.value.parentId)
    ElMessage.success('添加成功')
    dialogVisible.value = false
    loadData()
  } catch (e) { ElMessage.error('添加失败') }
}

onMounted(loadData)
</script>

<style scoped>
.category-page { max-width: 1400px; margin: 0 auto; }

.page-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.page-toolbar h2 { font-size: 18px; font-weight: 600; color: #1a1a2e; }

.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 16px;
}

.cate-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  transition: transform 0.2s, box-shadow 0.2s;
}

.cate-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0,0,0,0.08);
}

.cate-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  background: linear-gradient(135deg, #a18cd1, #fbc2eb);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.cate-info { flex: 1; min-width: 0; }

.cate-info h4 {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
}

.cate-info p {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}
</style>
