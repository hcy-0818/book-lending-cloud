<template>
  <div class="home-manage-container">
    <h2 class="page-title">首页管理</h2>

    <el-card class="manage-card" shadow="never">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- ===== 轮播图管理 ===== -->
        <el-tab-pane label="轮播图管理" name="banner">
          <div class="table-toolbar">
            <el-button type="primary" :icon="Plus" @click="openBannerDialog">
              添加轮播图
            </el-button>
          </div>
          <el-table
            :data="bannerData"
            v-loading="bannerLoading"
            border
            stripe
            style="width: 100%"
          >
            <el-table-column label="图片" width="100">
              <template #default="{ row }">
                <el-image
                  v-if="row.imageUrl"
                  :src="row.imageUrl"
                  :preview-src-list="[row.imageUrl]"
                  fit="cover"
                  style="width: 80px; height: 60px; border-radius: 4px"
                />
                <span v-else class="no-image">无图片</span>
              </template>
            </el-table-column>
            <el-table-column prop="sort" label="排序" width="80" align="center" />
            <el-table-column prop="linkUrl" label="跳转链接" min-width="160" show-overflow-tooltip />
            <el-table-column label="操作" width="120" align="center" fixed="right">
              <template #default="{ row }">
                <el-button type="danger" size="small" :icon="Delete" text @click="handleBannerDelete(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- ===== 公告管理 ===== -->
        <el-tab-pane label="公告管理" name="announcement">
          <div class="table-toolbar">
            <el-button type="primary" :icon="Plus" @click="openAnnouncementDialog(null)">
              添加公告
            </el-button>
          </div>
          <el-table
            :data="announcementData"
            v-loading="announcementLoading"
            border
            stripe
            style="width: 100%"
          >
            <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
            <el-table-column label="内容预览" width="240" show-overflow-tooltip>
              <template #default="{ row }">
                {{ truncateText(row.content, 60) }}
              </template>
            </el-table-column>
            <el-table-column prop="updateTime" label="更新时间" width="180" show-overflow-tooltip />
            <el-table-column label="操作" width="180" align="center" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" size="small" :icon="Edit" text @click="openAnnouncementDialog(row)">
                  编辑
                </el-button>
                <el-button type="danger" size="small" :icon="Delete" text @click="handleAnnouncementDelete(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- ===== 借阅须知管理 ===== -->
        <el-tab-pane label="借阅须知管理" name="rules">
          <div class="table-toolbar">
            <el-button type="primary" :icon="Plus" @click="openRulesDialog(null)">
              添加须知
            </el-button>
          </div>
          <el-table
            :data="rulesData"
            v-loading="rulesLoading"
            border
            stripe
            style="width: 100%"
          >
            <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
            <el-table-column label="内容预览" width="240" show-overflow-tooltip>
              <template #default="{ row }">
                {{ truncateText(row.content, 60) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" align="center" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" size="small" :icon="Edit" text @click="openRulesDialog(row)">
                  编辑
                </el-button>
                <el-button type="danger" size="small" :icon="Delete" text @click="handleRulesDelete(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 轮播图对话框 -->
    <el-dialog
      v-model="bannerDialogVisible"
      title="添加轮播图"
      width="500px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="bannerFormRef" :model="bannerForm" :rules="bannerFormRules" label-width="80px">
        <el-form-item label="图片URL" prop="imageUrl">
          <el-input v-model="bannerForm.imageUrl" placeholder="请输入图片URL" />
        </el-form-item>
        <el-form-item label="跳转链接" prop="linkUrl">
          <el-input v-model="bannerForm.linkUrl" placeholder="请输入跳转链接" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="bannerForm.sort" :min="0" :max="9999" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bannerDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="bannerSubmitLoading" @click="handleBannerSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 公告对话框 -->
    <el-dialog
      v-model="announcementDialogVisible"
      :title="announcementEditId ? '编辑公告' : '添加公告'"
      width="500px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="announcementFormRef" :model="announcementForm" :rules="announcementFormRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="announcementForm.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="announcementForm.content"
            type="textarea"
            :rows="5"
            placeholder="请输入公告内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="announcementDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="announcementSubmitLoading" @click="handleAnnouncementSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 借阅须知对话框 -->
    <el-dialog
      v-model="rulesDialogVisible"
      :title="rulesEditId ? '编辑须知' : '添加须知'"
      width="500px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="rulesFormRef" :model="rulesForm" :rules="rulesFormRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="rulesForm.title" placeholder="请输入须知标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="rulesForm.content"
            type="textarea"
            :rows="5"
            placeholder="请输入须知内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rulesDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="rulesSubmitLoading" @click="handleRulesSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { bannerApi, announcementApi, rulesApi } from '../api/index'

// ========= 通用工具 =========
const truncateText = (text, maxLen) => {
  if (!text) return '-'
  return text.length > maxLen ? text.slice(0, maxLen) + '...' : text
}

// ========= 轮播图管理 =========
const activeTab = ref('banner')
const bannerData = ref([])
const bannerLoading = ref(false)
const bannerDialogVisible = ref(false)
const bannerSubmitLoading = ref(false)
const bannerFormRef = ref(null)

const bannerForm = reactive({
  imageUrl: '',
  linkUrl: '',
  sort: 0
})

const bannerFormRules = {
  imageUrl: [{ required: true, message: '请输入图片URL', trigger: 'blur' }]
}

const fetchBannerData = async () => {
  bannerLoading.value = true
  try {
    const res = await bannerApi.list()
    bannerData.value = Array.isArray(res.data) ? res.data : (res.data?.records ?? [])
  } catch {
    bannerData.value = []
  } finally {
    bannerLoading.value = false
  }
}

const resetBannerForm = () => {
  bannerForm.imageUrl = ''
  bannerForm.linkUrl = ''
  bannerForm.sort = 0
}

const openBannerDialog = () => {
  resetBannerForm()
  bannerDialogVisible.value = true
}

const handleBannerSubmit = async () => {
  const valid = await bannerFormRef.value.validate().catch(() => false)
  if (!valid) return

  bannerSubmitLoading.value = true
  try {
    await bannerApi.add({ ...bannerForm })
    ElMessage.success('添加成功')
    bannerDialogVisible.value = false
    fetchBannerData()
  } catch {
    ElMessage.error('添加失败')
  } finally {
    bannerSubmitLoading.value = false
  }
}

const handleBannerDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这个轮播图吗？',
      '删除确认',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await bannerApi.delete(row.id)
    ElMessage.success('删除成功')
    fetchBannerData()
  } catch {
    // 取消删除或失败
  }
}

// ========= 公告管理 =========
const announcementData = ref([])
const announcementLoading = ref(false)
const announcementDialogVisible = ref(false)
const announcementSubmitLoading = ref(false)
const announcementFormRef = ref(null)
const announcementEditId = ref(null)

const announcementForm = reactive({
  title: '',
  content: ''
})

const announcementFormRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const fetchAnnouncementData = async () => {
  announcementLoading.value = true
  try {
    const res = await announcementApi.list()
    announcementData.value = Array.isArray(res.data) ? res.data : (res.data?.records ?? [])
  } catch {
    announcementData.value = []
  } finally {
    announcementLoading.value = false
  }
}

const resetAnnouncementForm = () => {
  announcementForm.title = ''
  announcementForm.content = ''
}

const openAnnouncementDialog = (row) => {
  if (row) {
    announcementEditId.value = row.id
    announcementForm.title = row.title ?? ''
    announcementForm.content = row.content ?? ''
  } else {
    announcementEditId.value = null
    resetAnnouncementForm()
  }
  announcementDialogVisible.value = true
}

const handleAnnouncementSubmit = async () => {
  const valid = await announcementFormRef.value.validate().catch(() => false)
  if (!valid) return

  announcementSubmitLoading.value = true
  try {
    if (announcementEditId.value) {
      await announcementApi.update({ id: announcementEditId.value, ...announcementForm })
      ElMessage.success('更新成功')
    } else {
      await announcementApi.add({ ...announcementForm })
      ElMessage.success('添加成功')
    }
    announcementDialogVisible.value = false
    fetchAnnouncementData()
  } catch {
    ElMessage.error(announcementEditId.value ? '更新失败' : '添加失败')
  } finally {
    announcementSubmitLoading.value = false
  }
}

const handleAnnouncementDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除公告"${row.title}"吗？`,
      '删除确认',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await announcementApi.delete(row.id)
    ElMessage.success('删除成功')
    fetchAnnouncementData()
  } catch {
    // 取消删除或失败
  }
}

// ========= 借阅须知管理 =========
const rulesData = ref([])
const rulesLoading = ref(false)
const rulesDialogVisible = ref(false)
const rulesSubmitLoading = ref(false)
const rulesFormRef = ref(null)
const rulesEditId = ref(null)

const rulesForm = reactive({
  title: '',
  content: ''
})

const rulesFormRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const fetchRulesData = async () => {
  rulesLoading.value = true
  try {
    const res = await rulesApi.list()
    rulesData.value = Array.isArray(res.data) ? res.data : (res.data?.records ?? [])
  } catch {
    rulesData.value = []
  } finally {
    rulesLoading.value = false
  }
}

const resetRulesForm = () => {
  rulesForm.title = ''
  rulesForm.content = ''
}

const openRulesDialog = (row) => {
  if (row) {
    rulesEditId.value = row.id
    rulesForm.title = row.title ?? ''
    rulesForm.content = row.content ?? ''
  } else {
    rulesEditId.value = null
    resetRulesForm()
  }
  rulesDialogVisible.value = true
}

const handleRulesSubmit = async () => {
  const valid = await rulesFormRef.value.validate().catch(() => false)
  if (!valid) return

  rulesSubmitLoading.value = true
  try {
    if (rulesEditId.value) {
      await rulesApi.update({ id: rulesEditId.value, ...rulesForm })
      ElMessage.success('更新成功')
    } else {
      await rulesApi.add({ ...rulesForm })
      ElMessage.success('添加成功')
    }
    rulesDialogVisible.value = false
    fetchRulesData()
  } catch {
    ElMessage.error(rulesEditId.value ? '更新失败' : '添加失败')
  } finally {
    rulesSubmitLoading.value = false
  }
}

const handleRulesDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除须知"${row.title}"吗？`,
      '删除确认',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await rulesApi.delete(row.id)
    ElMessage.success('删除成功')
    fetchRulesData()
  } catch {
    // 取消删除或失败
  }
}

// ========= 初始化 =========
const handleTabChange = (name) => {
  // 切换标签页时数据已在 onMounted 中预加载
}

onMounted(() => {
  fetchBannerData()
  fetchAnnouncementData()
  fetchRulesData()
})
</script>

<style scoped>
.home-manage-container {
  padding: 0;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #e2e8f0;
  margin: 0 0 24px 0;
}

.manage-card {
  border-radius: 8px;
}

.table-toolbar {
  margin-bottom: 16px;
}

.no-image {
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

:deep(.el-textarea__inner) {
  background: rgba(255, 255, 255, 0.06) !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
  color: #e2e8f0 !important;
}

:deep(.el-textarea__inner::placeholder) {
  color: rgba(255, 255, 255, 0.3) !important;
}

:deep(.el-input-number .el-input__wrapper) {
  background: rgba(255, 255, 255, 0.06) !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
}

:deep(.el-input-number__decrease),
:deep(.el-input-number__increase) {
  background: rgba(255, 255, 255, 0.06);
  color: rgba(255, 255, 255, 0.55);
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

:deep(.el-dialog) {
  --el-dialog-bg-color: #1a1a2e;
  --el-dialog-border-color: rgba(255, 255, 255, 0.06);
}

:deep(.el-dialog__title) {
  color: #e2e8f0;
}

:deep(.el-dialog__headerbtn .el-dialog__close) {
  color: rgba(255, 255, 255, 0.45);
}

:deep(.el-loading-mask) {
  background-color: rgba(15, 15, 26, 0.6);
}
</style>
