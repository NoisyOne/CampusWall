<template>
  <div class="eye-remind-button-wrapper">
    <!-- 提醒按钮 -->
    <div
      v-if="isOwner && hasEyeUsers"
      class="eye-remind-btn"
      @click="openRemindModal"
      :title="buttonTooltip"
    >
      <svg-icon icon-class="alertCy" />
    </div>

    <!-- 提醒对话框组件 -->
    <EyeRemindModal
      ref="eyeRemindModal"
      :contentId="contentId"
      :contentType="contentType"
      @remind-sent="handleRemindSent"
    />
  </div>
</template>

<script>
import EyeRemindModal from '@/components/EyeRemindModal'

export default {
  name: 'EyeRemindButton',
  components: {
    EyeRemindModal
  },
  props: {
    // 内容ID
    contentId: {
      type: [String, Number],
      required: true
    },
    // 内容类型（1-帖子, 2-评论）
    contentType: {
      type: Number,
      required: true,
      validator: (value) => [1, 2].includes(value)
    },
    // 是否是内容发布者
    isOwner: {
      type: Boolean,
      default: false
    },
    // 是否有插眼用户
    hasEyeUsers: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      buttonTooltip: '发送提醒给插眼用户'
    }
  },
  methods: {
    // 打开提醒对话框
    openRemindModal() {
      if (this.$refs.eyeRemindModal) {
        this.$refs.eyeRemindModal.openModal()
      }
    },

    // 处理提醒发送成功事件
    handleRemindSent(response) {
      // 发送事件给父组件
      this.$emit('remind-sent', response)
    }
  }
}
</script>

<style scoped>
.eye-remind-button-wrapper {
  display: inline-block;
}

/* 提醒按钮样式 */
.eye-remind-btn {
  position: relative;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 10;
  transition: all 0.3s ease;
}

.eye-remind-btn:hover {
  transform: scale(1.2);
}

/* SVG图标样式 */
.eye-remind-btn /deep/ svg {
  width: 24px;
  height: 24px;
  color: #909399;
  transition: color 0.3s ease;
}

.eye-remind-btn:hover /deep/ svg {
  color: #409EFF;
}
</style>
