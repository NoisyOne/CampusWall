<template>
  <div class="user-home-container">
    <div class="user-profile-card">
      <div class="user-avatar-section box--flex">
        <el-avatar
          :size="100"
          :src="handleImageUrl(user.avatar)"
          class="user-avatar"
        ></el-avatar>
        <div class="box--flex" style="height: 100%; justify-content: center; flex-direction: column">
          <div class="box--flex" style="margin-bottom: 20px; font-weight: bolder">
            <h2 class="user-nickname">
              {{ user.nickName || user.userName || '暂无昵称' }}
            </h2>
          </div>
          <div class="box--flex">
            <p class="user-username" v-if="user.userName" style="font-size: 16px; color: darkgrey; margin-top: -20px;">@{{ user.userName }}</p>
          </div>
        </div>
      </div>

      <div class="my-watch-section">
        <!-- 添加导航栏 -->
        <div class="navigation-bar">
          <div
            class="nav-item"
            :class="{ 'nav-active': activeTab === 'publish' }"
            @click="switchTab('publish')"
          >
            我的发布
          </div>
          <div
            class="nav-item"
            :class="{ 'nav-active': activeTab === 'watch' }"
            @click="switchTab('watch')"
          >
            我的插眼
          </div>
          <div
            class="nav-item"
            :class="{ 'nav-active': activeTab === 'comments' }"
            @click="switchTab('comments')"
          >
            我评论的
          </div>
        </div>
      </div>
    </div>

    <!-- 用户发布内容列表 -->
    <div class="user-posts-section" v-if="activeTab === 'publish' && posts.length > 0">
      <div class="posts-list">
        <Content
          v-for="post in posts"
          :key="post.contentId"
          :contentObj="post"
          :loveContentIds="loveContentIds" />
      </div>
    </div>

    <!-- 插眼内容列表 -->
    <div class="user-eyes-section" v-if="activeTab === 'watch'">
      <div v-loading="eyeLoading" class="eyes-list">
        <div
          v-for="eye in eyeList"
          :key="eye.eyeId"
          class="eye-item"
        >
          <!-- 第一行：我的头像、昵称、插眼时间 -->
          <div class="eye-header">
            <el-avatar
              :size="40"
              :src="handleImageUrl(user.avatar)"
              class="eye-user-avatar"
            ></el-avatar>
            <div class="eye-user-info">
              <span class="eye-user-nickname">{{ user.nickName || user.userName }}</span>
              <span class="eye-time">{{ parseTime(eye.createTime) }}</span>
            </div>
            <!-- 删除按钮 -->
            <div class="eye-delete-btn" @click="deleteEye(eye.targetType, eye.targetId, eye.commentId)">
              <svg-icon icon-class="delete" class="delete-icon" />
            </div>
          </div>

          <!-- 第二行：插眼图标 + 插眼备注 -->
          <div class="eye-remark-section">
            <img :src="require('@/assets/images/cy.png')" class="eye-icon-img" alt="插眼" />
            <span class="eye-remark-text">{{ eye.remark || '无备注' }}</span>
          </div>

          <!-- 第三行：被插眼的内容条目 -->
          <div class="eye-target-card">
            <!-- 如果插眼的是帖子 (targetType === 1) -->
            <div v-if="eye.targetType === 1" class="eye-target-content">
              <div class="target-content-layout">
                <!-- 左侧图片 -->
                <div class="target-image-wrapper">
                  <img
                    :src="handleImageUrl(eye.postImageUrl)"
                    class="target-image"
                    alt="帖子图片"
                  />
                </div>
                <!-- 右侧昵称和内容 -->
                <div class="target-text-wrapper">
                  <div class="target-nickname">{{ eye.postAuthorNickname || '未知用户' }}：</div>
                  <div class="target-text">{{ eye.postContent || '内容加载失败' }}</div>
                </div>
              </div>
            </div>

            <!-- 如果插眼的是评论 (targetType === 2) -->
            <div v-if="eye.targetType === 2" class="eye-target-comment">
              <!-- 第一行：评论发布者昵称和评论内容预览 -->
              <div class="comment-header-line">
                <span class="comment-author">{{ eye.commentAuthorNickname || '未知用户' }}：</span>
                <span class="comment-content-preview">{{ eye.commentContent || '内容加载失败' }}</span>
              </div>
              <!-- 第二行：图片和原帖内容（与帖子插眼相同布局） -->
              <div class="target-content-layout">
                <!-- 左侧图片 -->
                <div class="target-image-wrapper">
                  <img
                    :src="handleImageUrl(eye.postImageUrl)"
                    class="target-image"
                    alt="帖子图片"
                  />
                </div>
                <!-- 右侧昵称和内容 -->
                <div class="target-text-wrapper">
                  <div class="target-nickname">{{ eye.postAuthorNickname || '未知用户' }}：</div>
                  <div class="target-text">{{ eye.postContent || '内容加载失败' }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 空状态提示 -->
        <div v-if="eyeList.length === 0 && !eyeLoading" class="no-eyes-message">
          <p>还没有插眼任何内容</p>
        </div>
      </div>
    </div>

    <!-- 我的评论列表 -->
    <div class="user-comments-section" v-if="activeTab === 'comments'">
      <div v-loading="commentLoading" class="comments-list">
        <div
          v-for="comment in commentList"
          :key="comment.commentId"
          class="comment-item"
        >
          <!-- 插眼提醒图标 -->
          <div class="comment-icon-badge" @click="onAlertButtonClick(comment.commentId)">
            <svg-icon icon-class="alertCy" />
          </div>
          <!-- 第一行：我的头像、昵称、评论时间 -->
          <div class="comment-header">
            <el-avatar
              :size="40"
              :src="handleImageUrl(user.avatar)"
              class="comment-user-avatar"
            ></el-avatar>
            <div class="comment-user-info">
              <span class="comment-user-nickname">{{ user.nickName || user.userName }}</span>
              <span class="comment-time">{{ parseTime(comment.createTime) }}</span>
            </div>
          </div>

          <!-- 第二行：评论内容 -->
          <div class="comment-content-section">
            <div class="comment-content-text">{{ comment.commentContent || '内容加载失败' }}</div>
          </div>

          <!-- 第三行：关联的帖子信息（包含父评论信息） -->
          <div class="comment-target-card">
            <!-- 如果有父评论，显示父评论信息 -->
            <div v-if="comment.parentCommentContent && comment.parentCommentAuthorNickname" class="comment-target-comment">
              <!-- 第一行：父评论发布者昵称和评论内容预览 -->
              <div class="comment-header-line">
                <span class="comment-author">{{ comment.parentCommentAuthorNickname }}：</span>
                <span class="comment-content-preview">{{ comment.parentCommentContent }}</span>
              </div>
              <!-- 第二行：图片和原帖内容（与帖子插眼相同布局） -->
              <div class="target-content-layout">
                <!-- 左侧图片 -->
                <div class="target-image-wrapper">
                  <img
                    :src="handleImageUrl(comment.postImageUrl)"
                    class="target-image"
                    alt="帖子图片"
                  />
                </div>
                <!-- 右侧昵称和内容 -->
                <div class="target-text-wrapper">
                  <div class="target-nickname">{{ comment.postAuthorNickname || '未知用户' }}：</div>
                  <div class="target-text">{{ comment.postContentSummary || '内容加载失败' }}</div>
                </div>
              </div>
            </div>

            <!-- 如果没有父评论，显示普通的帖子信息 -->
            <div v-else class="comment-target-content">
              <div class="target-content-layout">
                <!-- 左侧图片 -->
                <div class="target-image-wrapper">
                  <img
                    :src="handleImageUrl(comment.postImageUrl)"
                    class="target-image"
                    alt="帖子图片"
                  />
                </div>
                <!-- 右侧昵称和内容 -->
                <div class="target-text-wrapper">
                  <div class="target-nickname">{{ comment.postAuthorNickname || '未知用户' }}：</div>
                  <div class="target-text">{{ comment.postContentSummary || '内容加载失败' }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 空状态提示 -->
        <div v-if="commentList.length === 0 && !commentLoading" class="no-comments-message">
          <p>还没有发表任何评论</p>
        </div>

        <!-- 分页 -->
        <div v-if="commentList.length > 0" class="comment-pagination">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="commentPagination.total"
            :current-page="commentPagination.currentPage"
            :page-size="commentPagination.pageSize"
            @current-change="handleCommentPageChange"
          />
        </div>
      </div>
    </div>

    <!-- 提醒对话框 -->
    <EyeRemindModal
      ref="commentRemindModal"
      :contentId="currentRemindCommentId"
      :contentType="2"
      @remind-sent="handleRemindSent"
    />

    <!-- 当没有内容时的提示 -->
    <div class="no-posts-section" v-if="activeTab === 'publish' && posts.length === 0">
      <p class="no-posts-message">还没有发布任何内容</p>
    </div>
  </div>
</template>

<script>
import userInfoApi from "@/api/userInfo";
import operateApi from "@/api/operate";
import touristApi from "@/api/tourist";
import eyeApi from "@/api/eye";
import { parseTime } from '@/utils/ruoyi';
// 导入Content组件
import Content from "@/components/Content";
// 导入全局状态
import { globalStore } from '@/store';
import commentApi from "@/api/comment"
import EyeRemindModal from "@/components/EyeRemindModal";

export default {
  name: "UserHome",
  components: {
    Content,
    EyeRemindModal
  },
  data() {
    return {
      user: {},
      watchCount: 0, // 插眼个数，默认为0
      activeTab: 'publish', // 当前激活的标签，默认为'publish'
      posts: [], // 用户发布的帖子列表
      loveContentIds: [], // 用户点赞的内容ID列表
      eyeList: [], // 插眼内容列表
      eyeLoading: false, // 插眼加载状态
      commentList: [], // 我的评论列表
      commentLoading: false, // 评论加载状态
      commentPagination: {
        currentPage: 1,
        pageSize: 10,
        total: 0,
        pages: 0
      },
      currentRemindCommentId: null
    };
  },
  created() {
    this.getUserProfile();
    this.switchTab('publish'); // 默认显示我的发布内容
    // 获取全局点赞状态
    this.updateLoveContentIds();
    // 监听全局store的点赞状态变化
    this.setupGlobalStoreListener();
    // 页面加载时获取最新的点赞状态
    this.initializeLoveStatus();
  },
  methods: {
    parseTime,

    async getUserProfile() {
      try {
        const response = await userInfoApi.getUserProfile();
        this.user = response.data || response.user || {};
      } catch (error) {
        console.error("获取用户信息失败:", error);
        this.$message.error("获取用户信息失败");
      }
    },

    handleImageUrl(avatar) {
      if (!avatar) return require("@/assets/images/no.png"); // 返回默认图片
      // 如果是完整的http/https链接，直接返回
      if (avatar.startsWith('http')) {
        return avatar;
      }
      // 如果是相对路径，拼接后端服务的基础URL
      const baseUrl = 'http://localhost:8160';
      // 确保路径拼接正确，避免出现双斜杠
      const path = avatar.startsWith('/') ? avatar : `/${avatar}`;
      return `${baseUrl}${path}`;
    },

    // 获取图片URL（支持单个字符串或数组）
    getImageUrl(imageData) {
      if (!imageData) {
        return require("@/assets/images/no.png");
      }
      // 如果是数组，取第一个
      if (Array.isArray(imageData)) {
        return imageData.length > 0 ? imageData[0] : require("@/assets/images/no.png");
      }
      // 如果是字符串，直接返回
      return imageData;
    },

    // 从图片数组中获取第一张图片
    getFirstImage(imageUrls) {
      if (!imageUrls || imageUrls.length === 0) {
        return require("@/assets/images/no.png");
      }
      return imageUrls[0];
    },

    viewWatches() {
      // 查看插眼功能（暂时只做提示）
      this.$message.info(`您当前有 ${this.watchCount} 个插眼`);
    },

    // 切换标签页
    switchTab(tabName) {
      this.activeTab = tabName;

      if (tabName === 'publish') {
        // 显示我的发布内容
        this.getUserPosts();
      } else if (tabName === 'watch') {
        // 显示我的插眼内容
        this.getEyeList();
      } else if (tabName === 'comments') {
        // 显示我的评论
        this.getMyComments();
      }
    },

    // 获取我的评论列表
    async getMyComments(pageNum = 1) {
      this.commentLoading = true;
      try {
        const response = await commentApi.getMyCommentList(pageNum, this.commentPagination.pageSize);

        if (response && response.data) {
          // 根据后端实际返回的数据结构进行处理
          this.commentList = response.data.rows || [];
          this.commentPagination.total = response.data.total || 0;
          this.commentPagination.currentPage = pageNum;
          // 根据total和pageSize计算总页数
          this.commentPagination.pages = Math.ceil(response.data.total / this.commentPagination.pageSize) || 0;

          // 简化调试输出，仅展示关键统计信息
          console.log(`加载评论列表: ${this.commentList.length}条记录, 总计${this.commentPagination.total}条`);
        } else {
          this.commentList = [];
          this.commentPagination.total = 0;
        }
      } catch (error) {
        console.error('获取我的评论失败:', error);
        this.$message.error('获取我的评论失败');
        this.commentList = [];
      } finally {
        this.commentLoading = false;
      }
    },

    // 评论分页改变
    handleCommentPageChange(pageNum) {
      this.commentPagination.currentPage = pageNum;
      this.getMyComments(pageNum);
    },

    async getUserPosts() {
      try {
        const response = await operateApi.getOwnContent();
        console.log('getOwnContent API响应:', response); // 调试信息

        // 根据后端实际返回的数据结构进行处理
        if (response && response.data) {
          // 如果response.data直接就是数组
          if (Array.isArray(response.data)) {
            this.posts = response.data;
            console.log('使用response.data作为数组:', this.posts);
          } else {
            // 如果response.data是包含rows的对象
            this.posts = response.data.rows || response.data || [];
            console.log('使用response.data.rows或response.data:', this.posts);
          }
        } else if (response && response.rows) {
          // 如果直接返回的是rows
          this.posts = response.rows;
          console.log('使用response.rows:', this.posts);
        } else {
          // 默认为空数组
          this.posts = [];
          console.log('使用默认空数组:', this.posts);
        }

        // 从后端获取最新的点赞状态
        this.refreshLoveStatus();
      } catch (error) {
        console.error("获取用户发布的帖子失败:", error);
        this.$message.error("获取用户发布的帖子失败");
      }
    },

    // 初始化点赞状态
    async initializeLoveStatus() {
      try {
        // 调用主页面的接口来获取点赞状态
        const response = await touristApi.getContentList(1, 1);

        // 从响应中提取点赞状态
        if (response && response.loveContentIds && Array.isArray(response.loveContentIds)) {
          globalStore.loveContentIds = [...response.loveContentIds];
          this.loveContentIds = [...response.loveContentIds];
          console.log('初始化点赞状态:', this.loveContentIds);
        }
      } catch (error) {
        console.error('初始化点赞状态失败:', error);
      }
    },

    // 从后端刷新点赞状态
    async refreshLoveStatus() {
      try {
        // 调用获取用户信息的接口，该接口应该返回用户的点赞列表
        const response = await touristApi.getContentList(1, 1);

        // 如果后端返回了点赞状态，更新全局store
        if (response && response.loveContentIds && Array.isArray(response.loveContentIds)) {
          globalStore.loveContentIds = [...response.loveContentIds];
          this.loveContentIds = [...response.loveContentIds];
          console.log('从后端刷新点赞状态:', this.loveContentIds);
        }
      } catch (error) {
        console.error('刷新点赞状态失败:', error);
      }
    },

    // 同步全局点赞状态到帖子列表
    syncLoveStatusToPosts() {
      if (!this.posts || this.posts.length === 0) {
        return;
      }

      // 遍历所有帖子，根据全局点赞状态更新每个帖子的点赞标记
      this.posts.forEach(post => {
        if (post && post.contentId) {
          // 检查该帖子是否在全局点赞列表中
          post.isLove = this.loveContentIds.includes(post.contentId);
          console.log(`帖子 ${post.contentId} 点赞状态同步: ${post.isLove}`);
        }
      });
    },

    // 获取插眼列表
    async getEyeList() {
      this.eyeLoading = true;
      try {
        const response = await eyeApi.getEyeList();
        console.log('getEyeList API完整响应:', response);

        // 根据后端返回的数据结构处理
        if (response && response.rows) {
          this.eyeList = response.rows;
        } else if (response && response.data) {
          this.eyeList = Array.isArray(response.data) ? response.data : (response.data.rows || []);
        } else {
          this.eyeList = [];
        }

        console.log('插眼列表数据:', this.eyeList);

        // 检查数据结构
        if (this.eyeList.length > 0) {
          console.log('第一条插眼数据示例:', this.eyeList[0]);
          console.log('数据字段:', Object.keys(this.eyeList[0]));
        }
      } catch (error) {
        console.error('获取插眼列表失败:', error);
        this.$message.error('获取插眼列表失败');
        this.eyeList = [];
      } finally {
        this.eyeLoading = false;
      }
    },

    // 删除插眼（同时删除对应的评论）
    async deleteEye(targetType, targetId, commentId) {
      try {
        // 根据targetType构造提示信息
        const targetTypeText = targetType === 1 ? '帖子' : '评论';
        await this.$confirm(`确定要取消对该${targetTypeText}的插眼吗？注意：这将同时删除您发表的对应评论`, '双向删除提醒', {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'warning'
        });
console.log('commentId:',commentId);
        // 乐观更新：立即从列表中移除
        const originalList = [...this.eyeList];
        this.eyeList = this.eyeList.filter(
          eye => !(eye.targetType === targetType && eye.targetId === targetId)
        );

        try {
          // 1. 先取消插眼
          await eyeApi.cancelEye(commentId);

          // 2. 使用commentId删除对应的评论（这是关键修改）
          try {
            await operateApi.delOwnComment(commentId);
            console.log('对应的评论已同步删除，commentId:', commentId);
          } catch (commentError) {
            console.error('删除对应评论失败:', commentError);
            // 评论删除失败不应该影响插眼取消的结果
          }

          this.$message.success('插眼取消成功，对应评论已同步删除');
        } catch (error) {
          // 失败时回滚
          this.eyeList = originalList;
          console.error('取消插眼失败:', error);
          this.$message.error('取消插眼失败');
        }
      } catch (error) {
        // 用户取消操作
        if (error !== 'cancel') {
          console.error('操作失败:', error);
        }
      }
    },

    // 更新点赞状态列表
    updateLoveContentIds() {
      this.loveContentIds = [...globalStore.loveContentIds];
      console.log('更新点赞状态列表:', this.loveContentIds);
    },

    // 处理插眼提醒按钮点击事件
    async onAlertButtonClick(commentId) {
      try {
        // 获取当前用户的插眼列表
        const response = await eyeApi.getEyeList(1, 1000);
        console.log('插眼列表总数:', response.data.total);
        
        // 过滤出针对当前评论的插眼记录
        if (response && response.data && response.data.rows && response.data.rows.length > 0) {
          const eyeCount = response.data.rows.filter(eye => 
            eye.targetType === 2 && eye.targetId === commentId
          ).length;
          
          if (eyeCount > 0) {
            // 有插眼用户，打开提醒对话框
            this.currentRemindCommentId = commentId;
            if (this.$refs.commentRemindModal) {
              this.$refs.commentRemindModal.openModal();
            }
          } else {
            this.$message.warning('暂无插眼用户，无法发送提醒');
          }
        } else {
          this.$message.warning('暂无插眼用户，无法发送提醒');
        }
      } catch (error) {
        console.error('获取插眼列表失败:', error);
        // 根据错误类型提供更具体的提示
        let errorMsg = '获取插眼列表失败，请重试';
        if (error.response?.data?.msg) {
          errorMsg = error.response.data.msg;
        }
        this.$message.error(errorMsg);
      }
    },

    // 处理提醒发送成功事件
    handleRemindSent(response) {
      console.log('提醒发送成功:', response);
      this.$message.success('提醒发送成功');
    },

    // 设置全局store监听器
    setupGlobalStoreListener() {
      // 使用Vue的$watch方法监听全局store变化，更高效
      this.unwatchStore = this.$watch(
        () => [...globalStore.loveContentIds],
        (newIds, oldIds) => {
          // 只有当内容发生变化时才更新
          if (JSON.stringify(newIds.sort()) !== JSON.stringify(oldIds.sort())) {
            this.updateLoveContentIds();
          }
        },
        { deep: true }
      );
    },
  },
  // 组件销毁时清理监听器
  beforeDestroy() {
    if (this.unwatchStore) {
      this.unwatchStore(); // 取消监听器
    }
  }
};
</script>

<style scoped>
.user-home-container {
  max-width: 605px;
  margin: 20px auto;
  padding: 0;
}

.user-profile-card {
  margin: 0 0 20px 0;
  padding: 20px 20px 0;
  background-color: #fff;
  box-shadow: 0px 0px 25px rgb(0 0 0 / 10%);
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-right: 1px solid rgba(255, 255, 255, 0.2);
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  width: 100%;
  max-width: 605px;
  margin-left: auto;
  margin-right: auto;
}

.box--flex {
  display: flex;
}

.user-avatar-section {
  height: 100px;
  margin-bottom: 20px;
}

.user-avatar {
  margin-right: 20px;
  width: 100px;
  height: 100px;
}

.user-nickname {
  font-size: 30px;
  font-weight: bold;
  margin: 0;
}

.user-username {
  margin: 0;
  color: #999;
  font-size: 24px;
}

.my-watch-section {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

/* 导航栏样式 */
.navigation-bar {
  display: flex;
  width: 100%;
  border-bottom: 1px solid #ebeef5;
  margin-top: 20px;
}

.nav-item {
  flex: 1;
  text-align: center;
  padding: 10px 16px;
  border-bottom: 2px solid transparent;
  white-space: nowrap;
  transition: all 0.3s ease;
  font-size: 14px;
  color: #303133;
  cursor: pointer;
}

.nav-item:not(:last-child) {
  margin-right: 0;
}

.nav-item.nav-active {
  color: #0084ff;
  border-bottom: 2px solid #0084ff;
  font-weight: 500;
}

.nav-item:hover:not(.nav-active) {
  color: #0084ff;
  border-bottom-color: #e5e9f2;
}

.user-posts-section {
  margin-top: 0;
}

.posts-list {
  min-height: 100px;
  padding: 0;
}

.no-posts-section {
  margin-top: 20px;
  text-align: center;
}

.no-posts-message {
  color: #909399;
  font-size: 16px;
}

/* 插眼列表样式 */
.user-eyes-section {
  margin-top: 0;
  max-width: 605px; /* 与个人信息栏等宽 */
  width: 100%;
}

.eyes-list {
  min-height: 200px;
}

.eye-item {
  background: #fff;
  border-radius: 10px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0px 0px 15px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  max-width: 605px; /* 确保条目宽度一致 */
  width: 100%;
}

.eye-item:hover {
  box-shadow: 0px 0px 20px rgba(0, 0, 0, 0.1);
}

/* 第一行：头像、昵称、时间 */
.eye-header {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  position: relative;
}

.eye-user-avatar {
  margin-right: 12px;
}

.eye-user-info {
  display: flex;
  flex-direction: column;
  flex: 1;
}

.eye-user-nickname {
  font-size: 14px;
  font-weight: bold;
  color: #333;
  margin-bottom: 4px;
}

.eye-time {
  font-size: 12px;
  color: #909399;
}

/* 删除按钮 */
.eye-delete-btn {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.eye-delete-btn:hover {
  background: #f5f7fa;
}

.delete-icon {
  width: 16px;
  height: 16px;
  color: #909399;
}

.eye-delete-btn:hover .delete-icon {
  color: #f56c6c;
}

/* 第二行：插眼图标 + 备注 */
.eye-remark-section {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 6px;
  margin-bottom: 12px;
}

.eye-icon-img {
  width: 20px;
  height: 20px;
  margin-right: 8px;
}

.eye-remark-text {
  font-size: 14px;
  color: #606266;
  flex: 1;
}

/* 第三行：被插眼的内容条目 */
.eye-target-card {
  background: #fafafa;
  border-radius: 6px;
  padding: 10px;
  border: 1px solid #ebeef5;
  font-size: 12px; /* 缩小字体 */
}

/* 帖子类型和评论类型：水平布局 */
.eye-target-content .target-content-layout,
.eye-target-comment .target-content-layout {
  display: flex;
  gap: 10px;
}

.target-image-wrapper {
  flex-shrink: 0;
  width: 60px; /* 从80px缩小到60px */
  height: 60px; /* 从80px缩小到60px */
  border-radius: 4px;
  overflow: hidden;
  background: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.target-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.target-text-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.target-nickname {
  font-size: 12px; /* 从13px缩小到12px */
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 4px;
}

.target-text {
  font-size: 12px; /* 从13px缩小到12px */
  color: #606266;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  word-break: break-all;
}

.no-eyes-message {
  text-align: center;
  padding: 40px 0;
  color: #909399;
  font-size: 14px;
}

/* 我的评论样式 */
.user-comments-section {
  margin-top: 0;
  max-width: 605px;
  margin-left: auto;
  margin-right: auto;
}

.comments-list {
  min-height: 100px;
  width: 647px;
  padding: 0;
}

.comment-item {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border: 1px solid #ebeef5;
  position: relative; /* 为绝对定位的图标提供参考 */
}

/* 评论列表图标样式 */
.comment-icon-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10;
  cursor: pointer;
  transition: all 0.3s ease;
}

.comment-icon-badge:hover {
  transform: scale(1.2);
}

.comment-icon-badge:hover /deep/ svg {
  color: #409EFF;
}

/* 第一行：我的头像、昵称、评论时间 */
.comment-header {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.comment-user-avatar {
  margin-right: 12px;
}

.comment-user-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.comment-user-nickname {
  font-size: 14px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

/* 评论内容 */
.comment-content-section {
  margin-bottom: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 6px;
}

.comment-content-text {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  word-break: break-all;
}

/* 第三行：关联的帖子信息 */
.comment-target-card {
  background: #fafafa;
  border-radius: 6px;
  padding: 10px;
  border: 1px solid #ebeef5;
  font-size: 12px;
}

.comment-target-card .target-content-layout {
  display: flex;
  gap: 10px;
}

.no-comments-message {
  text-align: center;
  padding: 40px 0;
  color: #909399;
  font-size: 14px;
}

.comment-pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding-bottom: 20px;
}

/* 评论插眼的第一行：评论者昵称和评论内容预览 */
.comment-header-line {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 1px solid #ebeef5;
}

.comment-author {
  font-size: 12px;
  font-weight: bold;
  color: #409EFF;
  flex-shrink: 0;
}

.comment-content-preview {
  font-size: 12px;
  color: #606266;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  word-break: break-all;
  flex: 1;
}
</style>
