<template>
  <!-- 消息盒子 -->
  <div class="content-box" :style="contentWidth">
    <!-- 右上角图标 - 提醒按钮 -->
    <div 
      v-if="isOwner && hasEyeUsers"
      class="content-icon-badge"
      @click="openRemindModal"
      :title="'发送提醒给插眼用户'"
    >
      <svg-icon icon-class="alertCy" />
    </div>
    <!-- 头像，用户名 -->
    <div class="content-box-top box--flex">
      <el-avatar
        class="content-box-avatar"
        shape="circle"
        :size="50"
        :src="handleCampusUrl(contentObj.params.avatar)"
        @click="goToUserProfile(contentObj.params.userId)"
        style="cursor: pointer;"
      ></el-avatar>
      <div
        class="box--flex"
        style="height: 100%; justify-content: center; flex-direction: column"
      >
        <div class="box--flex" style="margin-bottom: 7px; font-weight: bolder">
          <span class="nickName">
            {{ contentObj.params.nickName }}
          </span>
        </div>
        <div class="box--flex">
          <div class="content-category-tag">
            <div>{{ contentObj.params.categoryName }}</div>
          </div>
          <span class="content-box-time">
            {{ parseTime(contentObj.createTime, "{y}-{m}-{d} {h}:{i}") }}
          </span>
        </div>
      </div>
    </div>
    <!-- 内容 -->
    <div
      class="content-feed-content"
      style="padding-left: 60px; margin: 0px 10px 0 0"
    >
      <div class="content-feed-ogText">
        <!-- 文字 -->
        <div style="white-space: pre-wrap">{{ contentObj.content }}</div>
      </div>
      <!-- 信息墙的图片/视频 -->
      <div style="margin-top: 10px">
        <ContentFile
          v-if="contentObj.type != 0"
          :fileUrls="contentObj.fileUrl"
          :contentType="contentObj.type"
        ></ContentFile>
      </div>
    </div>

    <!-- 信息墙底部 -->
    <ContentBottom
      :zanBoolean="zanBoolean"
      :contentObj="contentObj"
    ></ContentBottom>

    <!-- 插眼提醒按钮 - 放在底部 -->
    <div v-if="isOwner" class="eye-remind-button-container">
      <el-button 
        type="primary" 
        size="small"
        @click="openRemindModal"
        icon="el-icon-bell"
      >
        发送插眼提醒
      </el-button>
    </div>

    <!-- 提醒对话框 -->
    <EyeRemindModal
      ref="eyeRemindModal"
      :contentId="contentObj.contentId"
      :contentType="1"
      @remind-sent="handleRemindSent"
    />
  </div>
</template>

<script>
//组件
import ContentBottom from "@/components/ContentBottom";
import ContentFile from "@/components/ContentFile";
import EyeRemindModal from "@/components/EyeRemindModal";

import { getToken, setToken, removeToken } from "@/utils/auth";
import eyeApi from "@/api/eye";

export default {
  name: "Content",
  props: ["contentObj", "loveContentIds"],
  //import引入的组件需要注入到对象中才能使用
  components: { ContentBottom, ContentFile, EyeRemindModal },
  data() {
    //这里存放数据
    return {
      //是否点赞
      zanBoolean: false,
      contentWidth: "width:605px;",
    };
  },
  computed: {
    // 判断当前用户是否是内容发布者
    isOwner() {
      const currentUserId = this.$store?.state?.user?.userInfo?.userId || 
                           this.globalVariable?.userInfoGlobal?.userId;
      return currentUserId && this.contentObj?.params?.userId === currentUserId;
    },
    
    // 判断是否有插眼用户
    hasEyeUsers() {
      return this.contentObj?.eyeCount > 0;
    }
  },
  //生命周期 - 创建完成（可以访问当前this实例）
  created() {
    let width = document.documentElement.clientWidth;
    if (width < 642) {
      this.contentWidth = "";
    }
    this.isZan(this.contentObj.contentId);
  },
  watch: {
    contentObj: {
      handler(newVal, oldVal) {
        // console.log(newVal);
        this.isZan(newVal.contentId);
      },
      deep: true,
      immediate: true,
    },
    // 添加对loveContentIds的监听
    loveContentIds: {
      handler(newVal, oldVal) {
        this.isZan(this.contentObj.contentId);
      },
      deep: true,
      immediate: true,
    },
  },
  mounted() {
    // 监听来自ContentBottom的点赞状态变更事件
    this.$on('zan-change', (contentId, isLiked) => {
      this.isZan(contentId);
    });
  },
  //生命周期 - 挂载完成（可以访问DOM元素）
  mounted() {},
  //方法集合
  methods: {
    //判断是否被点赞
    isZan(contentId) {
      if (!contentId) {
        console.warn('contentId为空');
        this.zanBoolean = false;
        return;
      }
      
      const index = this.loveContentIds.indexOf(contentId);
      
      if (index === -1) {
        this.zanBoolean = false;
      } else {
        this.zanBoolean = true;
      }
    },
    
    // 跳转到用户个人资料页面
    goToUserProfile(userId) {
      if (userId) {
        // 跳转到用户个人主页
        this.$router.push(`/user/home?userId=${userId}`);
      }
    },

    // 打开提醒对话框
    async openRemindModal() {
      try {
        // 获取当前用户的插眼列表
        const response = await eyeApi.getEyeList(1, 1000);
        
        // 过滤出针对当前帖子的插眼记录
        if (response && response.data && response.data.rows && response.data.rows.length > 0) {
          const eyeCount = response.data.rows.filter(eye => 
            eye.targetType === 1 && eye.targetId === this.contentObj.contentId
          ).length;
          
          if (eyeCount > 0) {
            // 有插眼用户，打开提醒对话框
            if (this.$refs.eyeRemindModal) {
              this.$refs.eyeRemindModal.openModal();
            }
          } else {
            this.$message.warning('暂无插眼用户，无法发送提醒');
          }
        } else {
          this.$message.warning('暂无插眼用户，无法发送提醒');
        }
      } catch (error) {
        console.error('获取插眼列表失败:', error);
        let errorMsg = '获取插眼列表失败，请重试';
        if (error.response?.data?.msg) {
          errorMsg = error.response.data.msg;
        }
        this.$message.error(errorMsg);
      }
    },

    // 处理提醒发送成功事件
    handleRemindSent(response) {
      // 可以在这里添加额外的处理逻辑，比如刷新数据或显示提示
      console.log('提醒发送成功:', response);
      // 可选：发送事件给父组件
      this.$emit('remind-sent', response);
    }
  },
};
</script>
<style>
.content-box {
  /* box-shadow: 0 10px 12px 0 rgba(0, 0, 0, 0.2); */
  margin: 0 0 20px 0;
  padding: 20px 20px 0;
  background-color: #fff;
  box-shadow: 0px 0px 25px rgb(0 0 0 / 10%);
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-right: 1px solid rgba(255, 255, 255, 0.2);
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  position: relative;
}

/* 帖子右上角图标 */
.content-icon-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10;
}
.box--flex {
  display: flex;
}
.content-box-top {
  height: 50px;
}
.content-feed-ogText {
  color: #333;
  font-size: 14px;
  line-height: 24px;
}
.content-footer {
  height: 40px;
  line-height: 40px;
  margin: 0 15px;
}
.nickName {
  font-size: 15px;
  font-weight: bold;
}
.content-box-time {
  font-size: 12px;
  color: darkgrey;
}
.content-category-tag {
  margin-right: 4px;
  font-size: 12px;
  display: inline-block;
  min-width: 26px;
  height: 13px;
  border: 1px solid #ccc;
  border-radius: 2px;
  line-height: 13px;
  color: #939393;
  text-align: center;
}

.content-box-avatar {
  margin-right: 10px;
}

/* 提醒按钮样式 */
.content-icon-badge {
  cursor: pointer;
  transition: all 0.3s ease;
}

.content-icon-badge:hover {
  transform: scale(1.2);
}

.content-icon-badge:hover /deep/ svg {
  color: #409EFF;
}

/* 插眼提醒按钮容器 */
.eye-remind-button-container {
  padding: 10px 20px;
  border-top: 1px solid #f0f0f0;
  text-align: right;
}
</style>
