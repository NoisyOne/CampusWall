<template>
  <el-dialog
    title="发送提醒"
    :visible.sync="visible"
    width="400px"
    @close="handleClose"
  >
    <!-- 提醒内容输入框 -->
    <div class="form-group">
      <label class="form-label">提醒内容</label>
      <el-input
        v-model="remindContent"
        type="textarea"
        :rows="4"
        placeholder="输入提醒内容（最多500字符）"
        maxlength="500"
        show-word-limit
        @input="validateInput"
      ></el-input>
      <div v-if="errors.content" class="error-message">{{ errors.content }}</div>
    </div>

    <!-- 链接输入框 -->
    <div class="form-group">
      <label class="form-label">后续内容链接（可选）</label>
      <el-input
        v-model="linkUrl"
        placeholder="输入后续内容链接"
        @input="validateInput"
      ></el-input>
      <div v-if="errors.link" class="error-message">{{ errors.link }}</div>
    </div>

    <!-- 底部按钮 -->
    <span slot="footer" class="dialog-footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button
        type="primary"
        :loading="loading"
        @click="sendRemind"
        :disabled="!isFormValid"
      >
        发送
      </el-button>
    </span>
  </el-dialog>
</template>

<script>
import eyeApi from '@/api/eye'

export default {
  name: 'EyeRemindModal',
  props: {
    contentId: {
      type: [String, Number],
      required: true
    },
    contentType: {
      type: Number,
      required: true,
      validator: (value) => [1, 2].includes(value) // 1-帖子, 2-评论
    }
  },
  data() {
    return {
      visible: false,
      remindContent: '',
      linkUrl: '',
      loading: false,
      errors: {
        content: '',
        link: ''
      }
    }
  },
  computed: {
    // 检查表单是否有效
    isFormValid() {
      return this.remindContent.trim().length > 0 && !this.errors.content && !this.errors.link
    }
  },
  methods: {
    // 打开对话框
    openModal() {
      this.visible = true
      this.resetForm()
    },

    // 关闭对话框
    closeModal() {
      this.visible = false
      this.resetForm()
    },

    // 处理关闭事件
    handleClose() {
      this.closeModal()
    },

    // 重置表单
    resetForm() {
      this.remindContent = ''
      this.linkUrl = ''
      this.errors = {
        content: '',
        link: ''
      }
      this.loading = false
    },

    // 验证输入
    validateInput() {
      this.errors = {
        content: '',
        link: ''
      }

      // 验证提醒内容
      if (this.remindContent.trim().length === 0) {
        this.errors.content = '提醒内容不能为空'
      } else if (this.remindContent.length > 500) {
        this.errors.content = '提醒内容不能超过500字符'
      }

      // 验证链接（如果提供了链接）
      if (this.linkUrl.trim().length > 0) {
        if (!this.isValidUrl(this.linkUrl)) {
          this.errors.link = '请输入有效的链接'
        }
      }
    },

    // 检查是否是有效的URL
    isValidUrl(url) {
      try {
        // 如果不以http开头，添加http://前缀进行验证
        const urlToCheck = url.startsWith('http') ? url : `http://${url}`
        new URL(urlToCheck)
        return true
      } catch (e) {
        return false
      }
    },

    // 发送提醒
    async sendRemind() {
      // 再次验证表单
      this.validateInput()
      if (!this.isFormValid) {
        return
      }

      this.loading = true
      try {
        // 获取当前用户信息
        const userInfo = this.globalVariable?.userInfoGlobal || {}
        
        // 检查用户是否已登录
        if (!userInfo.userId) {
          this.$message.error('请先登录')
          this.loading = false
          return
        }
        
        // 根据后端 API 文档构建请求数据
        // 参考文档第3.1节 sendEyeRemind 接口
        const data = {
          senderId: userInfo.userId,
          senderName: userInfo.nickName || userInfo.userName || '用户',
          targetType: this.contentType,  // 1-帖子, 2-评论
          targetId: this.contentId,
          content: this.remindContent.trim(),
          linkUrl: this.linkUrl.trim() || undefined,  // 可选字段
          senderAvatar: userInfo.avatar || ''
        }

        console.log('发送提醒请求数据:', data)
        const response = await eyeApi.sendEyeRemind(data)

        // 发送成功
        this.$message.success('提醒发送成功')
        this.$emit('remind-sent', response)
        this.closeModal()
      } catch (error) {
        // 处理错误 - 参考文档第3.1节错误响应
        let errorMsg = '发送失败，请重试'
        
        if (error.response?.data?.msg) {
          errorMsg = error.response.data.msg
        } else if (error.response?.data?.message) {
          errorMsg = error.response.data.message
        } else if (error.message) {
          errorMsg = error.message
        }
        
        // 根据错误码提供更具体的提示
        if (error.response?.data?.code === 500) {
          // 业务逻辑错误（无权限、未找到插眼用户等）
          errorMsg = errorMsg || '无权限发送插眼提醒或未找到插眼用户'
        } else if (error.response?.data?.code === 400) {
          // 参数校验失败
          errorMsg = errorMsg || '参数校验失败，请检查输入'
        }
        
        this.$message.error(errorMsg)
        console.error('发送提醒失败:', error)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.form-group {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #303133;
  font-size: 14px;
}

.error-message {
  color: #f56c6c;
  font-size: 12px;
  margin-top: 4px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>
