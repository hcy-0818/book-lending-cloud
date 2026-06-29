<template>
  <div class="dashboard">
    <h2 class="page-title">仪表盘</h2>

    <el-row :gutter="20">
      <el-col :xs="24" :sm="12" :lg="6" v-for="card in cards" :key="card.label">
        <div class="stat-card">
          <div class="stat-icon" :style="{ background: card.bg }">
            <el-icon :size="24" color="#fff"><component :is="card.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ card.value }}</div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { Notebook, Coin, User, ChatDotSquare } from '@element-plus/icons-vue'
import { bookApi, borrowApi, userApi, discussApi } from '../api/index'

const cards = reactive([
  { label: '书籍总数', value: 0, icon: Notebook, bg: 'linear-gradient(135deg, #6366f1, #818cf8)' },
  { label: '借阅中', value: 0, icon: Coin, bg: 'linear-gradient(135deg, #10b981, #34d399)' },
  { label: '用户数', value: 0, icon: User, bg: 'linear-gradient(135deg, #f59e0b, #fbbf24)' },
  { label: '讨论主题', value: 0, icon: ChatDotSquare, bg: 'linear-gradient(135deg, #ec4899, #f472b6)' }
])

onMounted(async () => {
  try {
    const [b, r, u, t] = await Promise.all([
      bookApi.list({ pageNum: 1, pageSize: 1 }),
      borrowApi.current(),
      userApi.list({ pageNum: 1, pageSize: 1 }),
      discussApi.topicList({ pageNum: 1, pageSize: 1 })
    ])
    cards[0].value = b.data?.total ?? 0
    cards[1].value = Array.isArray(r.data) ? r.data.length : (r.data?.total ?? 0)
    cards[2].value = u.data?.total ?? 0
    cards[3].value = t.data?.total ?? 0
  } catch {}
})
</script>

<style scoped>
.dashboard { padding: 0; }

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #e2e8f0;
  margin: 0 0 24px 0;
}

.stat-card {
  background: rgba(255,255,255,0.03);
  border: 1px solid rgba(255,255,255,0.06);
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  transition: all 0.3s;
  cursor: default;
}

.stat-card:hover {
  background: rgba(255,255,255,0.06);
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(0,0,0,0.3);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-value {
  font-size: 30px;
  font-weight: 700;
  color: #e2e8f0;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: rgba(255,255,255,0.4);
  margin-top: 6px;
}
</style>
