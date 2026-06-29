<template>
  <el-container class="layout">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '72px' : '240px'" class="layout-aside">
      <div class="aside-header" @click="$router.push('/dashboard')">
        <span class="aside-logo">📚</span>
        <span v-show="!isCollapse" class="aside-title">BookLend</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        background-color="transparent"
        text-color="rgba(255,255,255,0.55)"
        active-text-color="#fff"
        router
        class="aside-menu"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataBoard /></el-icon>
          <template #title>仪表盘</template>
        </el-menu-item>
        <el-menu-item index="/users">
          <el-icon><User /></el-icon>
          <template #title>用户管理</template>
        </el-menu-item>
        <el-menu-item index="/books">
          <el-icon><Notebook /></el-icon>
          <template #title>书籍管理</template>
        </el-menu-item>
        <el-menu-item index="/borrows">
          <el-icon><Document /></el-icon>
          <template #title>借阅管理</template>
        </el-menu-item>
        <el-menu-item index="/topics">
          <el-icon><ChatDotSquare /></el-icon>
          <template #title>讨论主题</template>
        </el-menu-item>
        <el-menu-item index="/home">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页管理</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 右侧 -->
    <el-container>
      <!-- 顶部栏 -->
      <el-header class="layout-header">
        <div class="header-left" @click="isCollapse = !isCollapse">
          <el-icon :size="20" class="collapse-btn"><Fold v-if="!isCollapse"/><Expand v-else/></el-icon>
        </div>
        <div class="header-right">
          <span class="header-user">👤 管理员</span>
          <el-button text class="logout-btn" @click="handleLogout">退出</el-button>
        </div>
      </el-header>

      <!-- 内容区 -->
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { DataBoard, User, Notebook, Document, ChatDotSquare, HomeFilled, Fold, Expand } from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const isCollapse = ref(false)

const activeMenu = computed(() => route.path)

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
    localStorage.clear()
    router.push('/login')
  } catch {}
}
</script>

<style scoped>
.layout { height: 100vh; }

/* 侧边栏 */
.layout-aside {
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 100%);
  border-right: 1px solid rgba(255,255,255,0.06);
  transition: width 0.3s;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.aside-header {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  height: 64px;
  cursor: pointer;
  border-bottom: 1px solid rgba(255,255,255,0.06);
  user-select: none;
}

.aside-logo { font-size: 24px; }

.aside-title {
  color: #fff;
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 1px;
  white-space: nowrap;
}

.aside-menu {
  flex: 1;
  border-right: none !important;
  padding-top: 8px;
}

.aside-menu :deep(.el-menu-item) {
  margin: 4px 10px;
  border-radius: 10px;
  height: 44px;
  line-height: 44px;
}

.aside-menu :deep(.el-menu-item:hover) {
  background: rgba(255,255,255,0.08) !important;
}

.aside-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, rgba(99,102,241,0.35), rgba(139,92,246,0.25)) !important;
}

/* 顶栏 */
.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: rgba(26,26,46,0.95);
  border-bottom: 1px solid rgba(255,255,255,0.06);
  backdrop-filter: blur(10px);
  padding: 0 24px;
  height: 64px;
}

.collapse-btn {
  color: rgba(255,255,255,0.5);
  cursor: pointer;
  transition: color 0.2s;
}
.collapse-btn:hover { color: #6366f1; }

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-user {
  color: rgba(255,255,255,0.7);
  font-size: 14px;
}

.logout-btn {
  color: rgba(255,255,255,0.45) !important;
  font-size: 13px;
}
.logout-btn:hover { color: #f87171 !important; }

/* 内容区 */
.layout-main {
  background: #0f0f1a;
  padding: 24px;
  overflow-y: auto;
}
</style>
