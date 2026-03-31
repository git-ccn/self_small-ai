<template>
  <div class="back-button-container">
    <el-button 
      type="primary" 
      :icon="ArrowLeft" 
      @click="handleBack"
      class="back-button"
    >
      返回
    </el-button>
  </div>
</template>

<script>
import { ArrowLeft } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

export default {
  name: 'BackButton',
  components: {
    ArrowLeft
  },
  setup() {
    const router = useRouter()

    const handleBack = () => {
      // 检查是否有历史记录
      if (window.history.length > 1) {
        router.go(-1) // 返回上一页
      } else {
        // 如果没有历史记录，返回控制台
        router.push('/dashboard')
      }
    }

    return {
      handleBack
    }
  }
}
</script>

<style scoped>
.back-button-container {
  margin-bottom: 20px;
}

.back-button {
  border-radius: 6px;
  font-weight: 500;
}

.back-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  transition: all 0.3s ease;
}
</style>
