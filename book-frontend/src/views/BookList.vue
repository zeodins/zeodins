<template>
  <div class="book-page">
    <!-- 顶部操作栏 -->
    <div class="page-toolbar">
      <div class="search-box">
        <el-input v-model="searchKeyword" placeholder="搜索书名、作者或ISBN..."
          size="large" clearable @keyup.enter="handleSearch" class="search-input">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
      </div>
      <div class="toolbar-actions">
        <el-radio-group v-model="viewMode" size="default">
          <el-radio-button value="table"><el-icon><List /></el-icon></el-radio-button>
          <el-radio-button value="card"><el-icon><Grid /></el-icon></el-radio-button>
        </el-radio-group>
        <el-button type="primary" size="large" @click="showAddDialog">
          <el-icon><Plus /></el-icon>新增图书
        </el-button>
      </div>
    </div>

    <!-- 表格视图 -->
    <div v-if="viewMode === 'table'" class="table-card">
      <el-table :data="tableData" stripe v-loading="loading" style="width: 100%"
        :header-cell-style="{ background: '#fafafa', color: '#333', fontWeight: 600 }">
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column label="封面" width="70" align="center">
          <template #default="{ row }">
            <img v-if="row.coverUrl" :src="row.coverUrl" class="table-cover" />
            <el-icon v-else :size="24" color="#ddd"><Notebook /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="书名" min-width="180">
          <template #default="{ row }">
            <span class="book-title-cell">{{ row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="author" label="作者" width="120" />
        <el-table-column prop="isbn" label="ISBN" width="150" />
        <el-table-column prop="publisher" label="出版社" width="140" />
        <el-table-column label="价格" width="90" sortable prop="price">
          <template #default="{ row }">
            <span class="price-cell">￥{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column label="库存" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.stock > 0 ? 'success' : 'danger'" size="small" effect="plain">
              {{ row.stock }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-switch :model-value="row.status === 1" active-color="#13ce66"
              @change="() => toggleStatus(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="showEditDialog(row)">编辑</el-button>
            <el-button size="small" type="warning" link @click="handleBorrow(row)">借阅</el-button>
            <el-popconfirm title="确定删除该图书？" confirm-button-text="删除"
              cancel-button-text="取消" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination v-model:current-page="page" :page-size="size" :total="total"
          layout="total, sizes, prev, pager, next" :page-sizes="[5, 10, 20, 50]"
          background @size-change="handleSizeChange" @current-change="loadData" />
      </div>
    </div>

    <!-- 卡片视图 -->
    <div v-else class="card-grid" v-loading="loading">
      <div class="book-card" v-for="book in tableData" :key="book.id">
        <div class="card-cover" :style="book.coverUrl ? {} : {}">
          <img v-if="book.coverUrl" :src="book.coverUrl" class="card-cover-img" />
          <el-icon v-else :size="36"><Notebook /></el-icon>
        </div>
        <div class="card-body">
          <h4 class="card-title">{{ book.title }}</h4>
          <p class="card-author">{{ book.author }}</p>
          <div class="card-meta">
            <span>{{ book.publisher || '未知出版社' }}</span>
            <span class="card-isbn">{{ book.isbn || '-' }}</span>
          </div>
          <div class="card-footer">
            <span class="card-price">￥{{ book.price }}</span>
            <div class="card-tags">
              <el-tag :type="book.stock > 0 ? 'success' : 'danger'" size="small" effect="plain">
                库存 {{ book.stock }}
              </el-tag>
              <el-tag :type="book.status === 1 ? '' : 'info'" size="small" effect="plain">
                {{ book.status === 1 ? '上架' : '下架' }}
              </el-tag>
            </div>
          </div>
          <div class="card-actions">
            <el-button size="small" round @click="showEditDialog(book)">编辑</el-button>
            <el-button size="small" round type="warning" @click="handleBorrow(book)">借阅</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(book.id)">
              <template #reference>
                <el-button size="small" round type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </div>
        </div>
      </div>
      <el-empty v-if="!loading && tableData.length === 0" description="暂无图书数据" />
      <div class="pagination-wrap" v-if="total > size">
        <el-pagination v-model:current-page="page" :page-size="size" :total="total"
          layout="total, prev, pager, next" background @current-change="loadData" />
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="isEdit ? '编辑图书' : '新增图书'" v-model="dialogVisible" width="620px"
      destroy-on-close :close-on-click-modal="false">
      <el-form :model="form" label-width="80px" :rules="rules" ref="formRef">
        <el-row :gutter="20">
          <el-col :span="14">
            <el-form-item label="书名" prop="title">
              <el-input v-model="form.title" placeholder="请输入书名" />
            </el-form-item>
          </el-col>
          <el-col :span="10">
            <el-form-item label="作者" prop="author">
              <el-input v-model="form.author" placeholder="请输入作者" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="ISBN">
              <el-input v-model="form.isbn" placeholder="ISBN编号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类">
              <el-select v-model="form.categoryId" placeholder="选择分类" clearable style="width:100%">
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="14">
            <el-form-item label="出版社">
              <el-input v-model="form.publisher" placeholder="出版社名称" />
            </el-form-item>
          </el-col>
          <el-col :span="10">
            <el-form-item label="出版日期">
              <el-date-picker v-model="form.publishDate" type="date" placeholder="选择日期"
                value-format="YYYY-MM-DD" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="10">
            <el-form-item label="价格">
              <el-input-number v-model="form.price" :precision="2" :step="1" :min="0"
                style="width:100%" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="10">
            <el-form-item label="库存">
              <el-input-number v-model="form.stock" :step="1" :min="0" style="width:100%"
                controls-position="right" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" rows="3" placeholder="图书简介" />
        </el-form-item>
        <el-form-item label="封面" v-if="isEdit">
          <div class="cover-upload">
            <img v-if="form.coverUrl" :src="form.coverUrl" class="cover-preview" />
            <el-upload :show-file-list="false" :before-upload="(f) => handleCoverUpload(f, form.id)"
              accept="image/*" :action="''">
              <el-button type="primary" size="small" :loading="coverUploading">
                {{ form.coverUrl ? '更换封面' : '上传封面' }}
              </el-button>
            </el-upload>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false" size="large">取消</el-button>
        <el-button type="primary" @click="handleSave" size="large">保存</el-button>
      </template>
    </el-dialog>

    <!-- 借阅对话框 -->
    <el-dialog title="借阅图书" v-model="borrowVisible" width="420px" :close-on-click-modal="false">
      <div class="borrow-dialog">
        <div class="borrow-book-info">
          <el-icon :size="40" color="#667eea"><Notebook /></el-icon>
          <div>
            <h4>{{ borrowBookTitle }}</h4>
            <p>请确认借阅信息</p>
          </div>
        </div>
        <el-input v-model="borrowUserName" placeholder="请输入借阅人姓名" size="large" style="margin-top: 20px">
          <template #prefix><el-icon><User /></el-icon></template>
        </el-input>
      </div>
      <template #footer>
        <el-button @click="borrowVisible = false" size="large">取消</el-button>
        <el-button type="primary" @click="handleBorrowConfirm" size="large" :disabled="!borrowUserName">
          确认借阅
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getBookList, addBook, updateBook, deleteBook, searchBooks, getCategories, borrowBook, uploadCover } from '../api'

const coverUploading = ref(false)
const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const viewMode = ref('table')
const categories = ref([])

const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({})
const formRef = ref(null)

const rules = {
  title: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }]
}

const borrowVisible = ref(false)
const borrowBookId = ref(null)
const borrowBookTitle = ref('')
const borrowUserName = ref('')

const loadData = async () => {
  loading.value = true
  try {
    const res = await getBookList(page.value, size.value)
    const d = res.data.data
    tableData.value = d.records || []
    total.value = d.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = async () => {
  if (!searchKeyword.value) { loadData(); return }
  loading.value = true
  try {
    const res = await searchBooks({ keyword: searchKeyword.value, page: page.value, size: size.value })
    const d = res.data.data
    tableData.value = d.records || []
    total.value = d.total || 0
  } finally { loading.value = false }
}

const handleSizeChange = (s) => { size.value = s; loadData() }

const showAddDialog = () => {
  isEdit.value = false
  form.value = { price: 0, stock: 0 }
  dialogVisible.value = true
}

const showEditDialog = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    if (isEdit.value) {
      await updateBook(form.value.id, form.value)
      ElMessage.success('修改成功')
    } else {
      await addBook(form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (id) => {
  try {
    await deleteBook(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) { ElMessage.error('删除失败') }
}

const toggleStatus = async (row) => {
  try {
    row.status = row.status === 1 ? 0 : 1
    await updateBook(row.id, { ...row, status: row.status })
    ElMessage.success(row.status === 1 ? '已上架' : '已下架')
  } catch (e) { ElMessage.error('操作失败') }
}

const handleBorrow = (row) => {
  borrowBookId.value = row.id
  borrowBookTitle.value = row.title
  borrowUserName.value = ''
  borrowVisible.value = true
}

const handleCoverUpload = async (file, bookId) => {
  coverUploading.value = true
  try {
    const res = await uploadCover(file, bookId)
    if (res.data.code === 200) {
      form.value.coverImageId = res.data.data.id
      form.value.coverUrl = '/api/cover/' + res.data.data.id
      ElMessage.success('封面上传成功，等待审核')
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (e) { ElMessage.error('上传失败') }
  finally { coverUploading.value = false }
  return false
}

const handleBorrowConfirm = async () => {
  if (!borrowUserName.value) {
    ElMessage.warning('请输入借阅人姓名')
    return
  }
  try {
    await borrowBook(borrowBookId.value, borrowUserName.value)
    ElMessage.success('借阅成功')
    borrowVisible.value = false
    loadData()
  } catch (e) { ElMessage.error('借阅失败，库存不足') }
}

onMounted(async () => {
  loadData()
  try {
    const res = await getCategories()
    categories.value = res.data.data || []
  } catch (e) { /* ignore */ }
})
</script>

<style scoped>
.book-page { max-width: 1400px; margin: 0 auto; }

.page-toolbar {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.search-box { flex: 1; max-width: 480px; }

.search-input :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}

.toolbar-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
}

/* 表格卡片 */
.table-card {
  background: #fff;
  border-radius: 12px;
  padding: 4px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}

.table-card :deep(.el-table) { border-radius: 12px; overflow: hidden; }

.book-title-cell {
  font-weight: 500;
  color: #333;
}

.price-cell {
  font-weight: 600;
  color: #e74c3c;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 20px 0 8px;
}

/* 卡片视图 */
.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.book-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.04);
  transition: transform 0.2s, box-shadow 0.2s;
}

.book-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 30px rgba(0,0,0,0.1);
}

.card-cover {
  height: 120px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255,255,255,0.8);
}

.card-body { padding: 16px; }

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a2e;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-author { font-size: 13px; color: #888; margin: 4px 0 8px; }

.card-meta {
  font-size: 12px;
  color: #aaa;
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.card-isbn {
  font-family: 'SF Mono', 'Consolas', monospace;
  font-size: 11px;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 0;
  border-top: 1px solid #f0f0f0;
}

.card-price {
  font-size: 20px;
  font-weight: 700;
  color: #e74c3c;
}

.card-tags { display: flex; gap: 4px; }

.card-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}
.card-actions .el-button { flex: 1; }

/* 借阅对话框 */
.borrow-dialog { text-align: center; }

.borrow-book-info {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 10px;
  text-align: left;
}

.borrow-book-info h4 { font-size: 16px; color: #333; }

.borrow-book-info p { font-size: 13px; color: #999; margin-top: 4px; }

/* 封面 */
.table-cover {
  width: 40px; height: 56px; object-fit: cover;
  border-radius: 4px; box-shadow: 0 2px 6px rgba(0,0,0,0.1);
}

.card-cover-img {
  width: 100%; height: 100%; object-fit: cover;
  position: absolute; top: 0; left: 0;
}

.card-cover { position: relative; overflow: hidden; }

.cover-upload { display: flex; align-items: center; gap: 12px; }

.cover-preview {
  width: 80px; height: 112px; object-fit: cover;
  border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}
</style>
