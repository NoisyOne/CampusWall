<template>
  <div class="search-result">
    <!-- 搜索标签栏 -->
    <div class="search-tab">
      <a
        v-for="(tab, index) in tabs"
        :key="index"
        :href="`#${tab.toLowerCase().replace(' ', '-')}`"
        :class="{ active: activeTab === index }"
        @click.prevent="switchTab(index)"
      >
        {{ tab }}
      </a>
    </div>
    
    <!-- 加载状态 -->
    <div class="loading" v-if="loading">加载中...</div>
    
    <!-- 错误状态 -->
    <div v-if="error" class="error">搜索失败：{{ error }}</div>
    
    <!-- 空结果状态 -->
    <div v-if="!loading && !error && hasSearched && result.length === 0" class="no-result">
      <div class="no-result-content">
        <i class="el-icon-search" style="font-size: 48px; color: #c0c4cc; margin-bottom: 16px;"></i>
        <p>未找到匹配的内容</p>
        <p class="no-result-tip">请尝试其他关键词或检查拼写</p>
      </div>
    </div>
    
    <!-- 搜索结果 -->
    <div class="posts-container" v-else-if="!loading && !error && result.length > 0">
      <Content
        v-for="(item, index) in result"
        :key="`${item.contentId}-${index}`"
        :contentObj="item"
        :loveContentIds="loveContentIds"
        @zan-change="updateLoveStatus"
      ></Content>
    </div>
    
    <!-- 初始状态 -->
    <div v-if="!loading && !error && !hasSearched" class="initial-state">
      <div class="initial-content">
        <i class="el-icon-search" style="font-size: 48px; color: #c0c4cc; margin-bottom: 16px;"></i>
        <p>请输入关键词开始搜索</p>
      </div>
    </div>
  </div>
</template>


<script>
import Content from "@/components/Content";
import touristApi from "@/api/tourist";
// 导入全局状态
import { globalStore } from '@/store';

export default {
  components: { Content },
  data() {
    return {
      keyword: "",
      result: [],
      loading: false,
      error: "",
      loveContentIds: [],
      activeTab: 0,  // 改为数字索引，与标签数组对应
      tabs: ['内容', '用户'],  // 移到data中，确保模板可以访问
      hasSearched: false, // 新增：用于判断是否已经搜索过
      storeInterval: null, // 定时器ID
      lastStoreLength: 0, // 上次记录的全局store长度
      previousStoreIds: [] // 上次记录的全局store内容
    };
  },
  created() {
    // 从路由参数获取关键词
    this.keyword = this.$route.query.keyword || "";
    if (this.keyword) {
      this.fetchSearchResult(); // 调用接口获取结果
    }
    // 监听全局store的点赞状态变化
    this.setupGlobalStoreListener();
  },
  // 添加路由监听
  watch: {
    // 监听路由参数变化
    '$route.query.keyword': {
      handler(newKeyword, oldKeyword) {
        if (newKeyword !== oldKeyword) {
          this.keyword = newKeyword || "";
          this.clearResults(); // 清除之前的结果
          if (this.keyword) {
            this.fetchSearchResult(); // 重新搜索
          } else {
            this.hasSearched = false; // 重置搜索状态
          }
        }
      },
      immediate: true
    }
  },
  methods: {
    // 更新点赞状态列表
    updateLoveContentIds() {
      this.loveContentIds = [...globalStore.loveContentIds];
    },
    // 设置全局store监听器
    setupGlobalStoreListener() {
      // 使用一个标志位来避免不必要的更新循环
      let isUpdating = false;
      
      // 定义一个函数来处理全局store的变化
      const handleStoreChange = () => {
        if (isUpdating) return; // 避免无限循环
        
        isUpdating = true;
        this.updateLoveContentIds();
        
        // 在下一个tick重置标志位
        this.$nextTick(() => {
          isUpdating = false;
        });
      };
      
      // 监听全局store变化，使用定时器轮询方式替代深度监听
      this.storeInterval = setInterval(() => {
        // 检查全局store是否有变化（通过长度和内容比较）
        const currentIds = [...globalStore.loveContentIds].sort();
        const previousIds = (this.previousStoreIds || []).sort();
        
        if (currentIds.length !== (this.previousStoreIds || []).length || 
            JSON.stringify(currentIds) !== JSON.stringify(previousIds)) {
          this.previousStoreIds = [...globalStore.loveContentIds];
          handleStoreChange();
        }
      }, 300); // 每300毫秒检查一次，提高响应速度
    },
    // 清除搜索结果
    clearResults() {
      this.result = [];
      this.error = "";
      // 只在全新搜索时才清除点赞状态，切换标签时不应该清除
    },
    
    // 修改切换标签页的方法，接收索引参数
    switchTab(index) {
      // 如果点击的是当前已激活的标签，不执行任何操作
      if (this.activeTab === index) {
        return;
      }
      
      this.activeTab = index;
      // 根据选中的标签调用不同的搜索接口
      if (this.keyword) {
        this.fetchSearchResultForTab();
      }
    },
    // 更新点赞状态
    updateLoveStatus(contentId, isLove) {
      if (isLove) {
        // 点赞：添加到数组
        if (!this.loveContentIds.includes(contentId)) {
          this.loveContentIds.push(contentId);
        }
      } else {
        // 取消点赞：从数组中移除
        this.loveContentIds = this.loveContentIds.filter(id => id !== contentId);
      }
    },
    fetchSearchResult() {
      // 这次新的搜索时，保留之前的点赞状态，但清空结果
      this.result = [];
      this.error = "";
      this.loading = true;
      this.hasSearched = true; // 标记已搜索
      
      // 根据当前选中的标签调用不同的API
      if (this.activeTab === 0) {
        // 内容搜索
        touristApi.searchContent(this.keyword)
          .then(response => {
            this.handleSearchResponse(response);
          })
          .catch(err => {
            this.handleSearchError(err);
          });
      } else {
        // 用户搜索
        touristApi.searchByUser(this.keyword)
          .then(response => {
            this.handleSearchResponse(response);
          })
          .catch(err => {
            this.handleSearchError(err);
          });
      }
    },
    // 专门为切换标签设计的搜索方法
    fetchSearchResultForTab() {
      // 切换标签时保留所有点赞状态
      this.result = [];
      this.error = "";
      this.loading = true;
      this.hasSearched = true; // 标记已搜索
      
      // 根据当前选中的标签调用不同的API
      if (this.activeTab === 0) {
        // 内容搜索
        touristApi.searchContent(this.keyword)
          .then(response => {
            this.handleSearchResponseForTab(response);
          })
          .catch(err => {
            this.handleSearchError(err);
          });
      } else {
        // 用户搜索
        touristApi.searchByUser(this.keyword)
          .then(response => {
            this.handleSearchResponseForTab(response);
          })
          .catch(err => {
            this.handleSearchError(err);
          });
      }
    },
    // 处理搜索成功的响应
    handleSearchResponse(response) {
      this.loading = false;
      this.error = ""; // 清除错误状态
      this.result = response.rows || [];
      
      // 保存当前的点赞状态
      const currentLoveIds = [...this.loveContentIds];
      
      // 获取API返回的初始点赞状态
      const apiLoveContentIds = this.result
        .filter(item => item.isLove)
        .map(item => item.contentId);
      
      // 合并状态：保留用户的当前操作状态，同时考虑API返回的初始状态
      // 优先保留用户的当前操作状态
      this.loveContentIds = [...new Set([...currentLoveIds, ...apiLoveContentIds])];
    },
    // 专门处理标签切换时的响应
    handleSearchResponseForTab(response) {
      this.loading = false;
      this.error = ""; // 清除错误状态
      this.result = response.rows || [];
      
      // 保存当前的点赞状态
      const currentLoveIds = [...this.loveContentIds];
      
      // 获取API返回的初始点赞状态
      const apiLoveContentIds = this.result
        .filter(item => item.isLove)
        .map(item => item.contentId);
      
      // 合并状态：保留用户的当前操作状态，同时考虑API返回的初始状态
      // 优先保留用户的当前操作状态
      this.loveContentIds = [...new Set([...currentLoveIds, ...apiLoveContentIds])];
    },
    // 处理搜索错误
    handleSearchError(err) {
      this.loading = false;
      this.error = "获取搜索结果失败，请重试";
      this.result = []; // 清除结果
      this.loveContentIds = []; // 清除点赞状态
      console.error("搜索接口错误：", err);
    }
  },
  // 组件销毁时清理定时器
  beforeDestroy() {
    if (this.storeInterval) {
      clearInterval(this.storeInterval);
    }
  }
};
</script>

<style scoped>
.loading {
  text-align: center;
  font-size: large;
  padding: 20px;
}

.search-box {
  display: flex;
  margin-bottom: 20px;
  gap: 10px;
}

.search-input {
  flex: 1;
  padding: 10px 15px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 16px;
}

.search-btn {
  padding: 0 20px;
  background-color: #0084ff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.search-btn:hover {
  background-color: #0066cc;
}

/* 重点：标签栏样式 */
.search-tab {
  display: flex;
  border-bottom: 1px solid #ebeef5;
  overflow-x: auto;
  padding-bottom: 5px;
  margin-bottom: 20px;
  scrollbar-width: thin;
  margin-left: 313px;
  margin-top: -10px;
}

.search-tab::-webkit-scrollbar {
  height: 6px;
}

.search-tab::-webkit-scrollbar-thumb {
  background-color: #ddd;
  border-radius: 3px;
}

.search-tab a {
  text-decoration: none;
  color: #303133;
  padding: 10px 16px;
  margin-right: 8px;
  border-bottom: 2px solid transparent;
  white-space: nowrap;
  transition: all 0.3s ease;
  font-size: 14px;
}

.search-tab a.active {
  color: #0084ff;
  border-bottom: 2px solid #0084ff;
  font-weight: 500;
}

.search-tab a:hover:not(.active) {
  color: #0084ff;
  border-bottom-color: #e5e9f2;
}

/* 内容区域样式 */
.search-result {
  padding: 20px;
}

/* 帖子容器居中核心样式 */
.posts-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 15px;
}

.error {
  color: #f56c6c;
  text-align: center;
  padding: 20px;
}

/* 新增样式 */
.no-result {
  text-align: center;
  padding: 60px 0;
  color: #606266;
  max-width: 800px;
  margin: 0 auto;
}

.no-result-content {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.no-result-content p {
  margin: 8px 0;
  font-size: 16px;
}

.no-result-tip {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}

.initial-state {
  text-align: center;
  padding: 60px 0;
  color: #606266;
  max-width: 800px;
  margin: 0 auto;
}

.initial-content {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.initial-content p {
  margin: 8px 0;
  font-size: 16px;
}
</style>
