import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers['X-Token'] = token
  }
  return config
})

api.interceptors.response.use(
  response => response,
  error => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

// 登录
export const login = (username, password) =>
  api.post('/login', { username, password })

// 图书相关
export const getBookList = (page = 1, size = 10) =>
  api.get('/books', { params: { page, size } })

export const getBook = (id) =>
  api.get(`/books/${id}`)

export const addBook = (data) =>
  api.post('/books', data)

export const updateBook = (id, data) =>
  api.put(`/books/${id}`, data)

export const deleteBook = (id) =>
  api.delete(`/books/${id}`)

export const searchBooks = (data) =>
  api.post('/books/search', data)

export const topBooks = () =>
  api.get('/books/top')

// 分类相关
export const getCategories = () =>
  api.get('/categories')

export const addCategory = (name, parentId) =>
  api.post('/categories', null, { params: { name, parentId } })

// 借阅相关
export const borrowBook = (bookId, userName) =>
  api.post(`/borrow/${bookId}`, null, { params: { userName } })

export const returnBook = (recordId) =>
  api.post(`/return/${recordId}`)

export const getBorrowRecords = (page = 1, size = 10) =>
  api.get('/borrow/records', { params: { page, size } })

// 封面相关
export const uploadCover = (file, bookId) => {
  const formData = new FormData()
  formData.append('file', file)
  if (bookId) formData.append('bookId', bookId)
  return api.post('/cover/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export const getBookCover = (bookId) =>
  api.get(`/cover/book/${bookId}`)

export const getPendingCovers = () =>
  api.get('/cover/pending')

export const auditCover = (id, status) =>
  api.post(`/cover/audit/${id}`, null, { params: { status } })

export default api
