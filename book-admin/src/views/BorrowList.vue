<template>
  <div class="borrow-list-container">
    <h2 class="page-title">借阅管理</h2>

    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="搜索">
          <el-input
            v-model="searchForm.keyword"
            placeholder="书名 / 借阅人"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">
            搜索
          </el-button>
          <el-button :icon="RefreshRight" @click="handleReset">
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Tabs 切换 -->
    <el-card class="table-card" shadow="never">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="借阅中" name="current" />
        <el-tab-pane label="借阅历史" name="history" />
      </el-tabs>

      <el-table
        :data="filteredData"
        v-loading="loading"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="bookName" label="书籍名" min-width="160" show-overflow-tooltip />
        <el-table-column label="封面" width="80" align="center">
          <template #default="{ row }">
            <el-image v-if="row.bookImage" :src="row.bookImage" :preview-src-list="[row.bookImage]" fit="cover" style="width:48px;height:64px;border-radius:4px"/>
            <span v-else style="color:#666;font-size:12px">无</span>
          </template>
        </el-table-column>
        <el-table-column prop="userOpenid" label="OpenID" width="180" show-overflow-tooltip />
        <el-table-column prop="borrowTime" label="借阅时间" width="180" show-overflow-tooltip />
        <el-table-column prop="returnTime" label="归还时间" width="180" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.returnTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0 || activeTab === 'current'" type="warning" size="small">借阅中</el-tag>
            <el-tag v-else type="success" size="small">已归还</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="currentPageSize"
          :page-sizes="[10, 20, 50]"
          :total="filteredTotal"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleLocalPageChange"
          @current-change="handleLocalPageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Search, RefreshRight } from '@element-plus/icons-vue'
import { borrowApi } from '../api/index'

const loading = ref(false)
const activeTab = ref('current')
const currentData = ref([])
const historyData = ref([])

const searchForm = reactive({
  keyword: ''
})

// 分页（前端分页，因为 borrow API 无分页参数）
const currentPage = ref(1)
const currentPageSize = ref(10)

// 当前 tab 对应的数据
const currentTabData = computed(() => {
  return activeTab.value === 'current' ? currentData.value : historyData.value
})

// 前端过滤 + 分页切片
const filteredData = computed(() => {
  let list = currentTabData.value
  const kw = searchForm.keyword?.trim().toLowerCase()
  if (kw) {
    list = list.filter(item => {
      const title = (item.bookName || '').toLowerCase()
      const userName = (item.userName || '').toLowerCase()
      return title.includes(kw) || userName.includes(kw)
    })
  }
  const start = (currentPage.value - 1) * currentPageSize.value
  return list.slice(start, start + currentPageSize.value)
})

const filteredTotal = computed(() => {
  let list = currentTabData.value
  const kw = searchForm.keyword?.trim().toLowerCase()
  if (kw) {
    list = list.filter(item => {
      const title = (item.bookName || '').toLowerCase()
      const userName = (item.userName || '').toLowerCase()
      return title.includes(kw) || userName.includes(kw)
    })
  }
  return list.length
})

const fetchCurrent = async () => {
  loading.value = true
  try {
    const res = await borrowApi.current()
    currentData.value = Array.isArray(res.data) ? res.data : (res.data?.records ?? [])
  } catch {
    currentData.value = []
  } finally {
    loading.value = false
  }
}

const fetchHistory = async () => {
  loading.value = true
  try {
    const res = await borrowApi.history()
    historyData.value = Array.isArray(res.data) ? res.data : (res.data?.records ?? [])
  } catch {
    historyData.value = []
  } finally {
    loading.value = false
  }
}

const handleTabChange = (name) => {
  currentPage.value = 1
  if (name === 'current') {
    fetchCurrent()
  } else {
    fetchHistory()
  }
}

const handleSearch = () => {
  currentPage.value = 1
}

const handleReset = () => {
  searchForm.keyword = ''
  handleSearch()
}

const handleLocalPageChange = () => {
  // 前端分页，通过 computed 自动处理
}

onMounted(() => {
  fetchCurrent()
})
</script>

<style scoped>
.borrow-list-container {
  padding: 0;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #e2e8f0;
  margin: 0 0 24px 0;
}

.search-card {
  margin-bottom: 16px;
}

.search-card :deep(.el-card__body) {
  padding-bottom: 0;
}

.table-card {
  border-radius: 8px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.no-cover {
  color: rgba(255, 255, 255, 0.35);
  font-size: 12px;
}

/* ===== 暗色主题 ===== */
:deep(.el-card) {
  background: rgba(255, 255, 255, 0.03);
  border-color: rgba(255, 255, 255, 0.06);
}

/* el-tabs 暗色 */
:deep(.el-tabs__nav-wrap::after) {
  background-color: rgba(255, 255, 255, 0.06);
}

:deep(.el-tabs__item) {
  color: rgba(255, 255, 255, 0.5);
}

:deep(.el-tabs__item.is-active) {
  color: #ffffff;
}

:deep(.el-tabs__active-bar) {
  background-color: var(--el-color-primary);
}

:deep(.el-tabs__item:hover) {
  color: rgba(255, 255, 255, 0.75);
}

:deep(.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-border-color: rgba(255, 255, 255, 0.06);
  --el-table-text-color: #e2e8f0;
  --el-table-header-text-color: rgba(255, 255, 255, 0.55);
  --el-table-header-bg-color: rgba(255, 255, 255, 0.04);
}

:deep(.el-table td) {
  border-bottom-color: rgba(255, 255, 255, 0.04) !important;
}

:deep(.el-table th.el-table__cell) {
  background: rgba(255, 255, 255, 0.04);
}

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td.el-table__cell) {
  background: rgba(255, 255, 255, 0.02);
}

:deep(.el-table__body tr:hover > td.el-table__cell) {
  background: rgba(255, 255, 255, 0.05) !important;
}

:deep(.el-pagination) {
  --el-pagination-text-color: rgba(255, 255, 255, 0.55);
  --el-pagination-bg-color: transparent;
}

:deep(.el-pagination .btn-prev),
:deep(.el-pagination .btn-next) {
  background: rgba(255, 255, 255, 0.06) !important;
  color: rgba(255, 255, 255, 0.55) !important;
}

:deep(.el-pagination .el-pager li) {
  background: rgba(255, 255, 255, 0.06) !important;
  color: rgba(255, 255, 255, 0.55) !important;
}

:deep(.el-pagination .el-pager li.is-active) {
  background: var(--el-color-primary) !important;
  color: #fff !important;
}

:deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.06) !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
  box-shadow: none !important;
}

:deep(.el-input__inner) {
  color: #e2e8f0 !important;
}

:deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.3) !important;
}

:deep(.el-button--default) {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(255, 255, 255, 0.1);
  color: #e2e8f0;
}

:deep(.el-button--default:hover) {
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.2);
  color: #e2e8f0;
}

:deep(.el-form-item__label) {
  color: rgba(255, 255, 255, 0.65);
}

/* 状态标签颜色 */
:deep(.el-tag--warning) {
  --el-tag-bg-color: rgba(249, 115, 22, 0.15);
  --el-tag-border-color: rgba(249, 115, 22, 0.3);
  --el-tag-text-color: #fb923c;
}

:deep(.el-tag--success) {
  --el-tag-bg-color: rgba(16, 185, 129, 0.12);
  --el-tag-border-color: rgba(16, 185, 129, 0.25);
  --el-tag-text-color: #34d399;
}

:deep(.el-tag--danger) {
  --el-tag-bg-color: rgba(239, 68, 68, 0.12);
  --el-tag-border-color: rgba(239, 68, 68, 0.25);
  --el-tag-text-color: #f87171;
}

:deep(.el-tag--info) {
  --el-tag-bg-color: rgba(255, 255, 255, 0.06);
  --el-tag-border-color: rgba(255, 255, 255, 0.1);
  --el-tag-text-color: rgba(255, 255, 255, 0.5);
}

:deep(.el-loading-mask) {
  background-color: rgba(15, 15, 26, 0.6);
}
</style>
