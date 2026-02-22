<template>
  <div class="index-bg woo-box-flex">
    <!-- 菜单 -->
    <CampusMenu
      class="hidden-xs-only"
      v-if="categoryObj != null"
      :categoryObj="categoryObj"
      @handleCategory="selectCatrgory"
    ></CampusMenu>

    <div class="campus-main">
      <div class="woo-box-flex" :style="{ 'min-height': mainMinHeight + 'px' }">
        <!-- 消息盒子 -->
        <div class="content-t" v-loading="loading">
          <!-- 有内容时显示 -->
          <template v-if="!loading && contentObj.length > 0">
            <Content
              v-for="(item, key) in contentObj"
              :key="key"
              :contentObj="item"
              :loveContentIds="loveContentIds"
            ></Content>
            <!-- 分页 -->
            <div class="fenye">
              <el-pagination
                :hide-on-single-page="true"
                background
                layout="prev, pager, next"
                :total="total"
                :current-page="currentPage"
                :page-size="5"
                @current-change="handleCurrentChange"
              >
              </el-pagination>
            </div>
          </template>

        <!-- 空状态显示 -->
        <div v-if="!loading && contentObj.length === 0" class="empty-state">
            <div class="empty-content">
              <i class="el-icon-folder-opened empty-icon"></i>
              <p class="empty-text">页面空空如也</p>
              <p class="empty-subtext">这里还没有内容，快来发布第一条吧！</p>
            </div>
          </div>
        </div>

        <!-- 侧边栏内容 -->
         <div class="sidebar_container">
          <CampusSide class="hidden-xs-only"></CampusSide>
         </div>
      </div>
    </div>
  </div>
</template>

<script>
//api
import touristApi from "@/api/tourist";
import operateApi from "@/api/operate";

import cookie from "js-cookie";

import { getToken, setToken, removeToken } from "@/utils/auth";
//引用组件
import Content from "@/components/Content";
import CampusMenu from "@/components/Menu";
import CampusSide from "@/components/CampusSide";
// 导入全局状态
import { globalStore } from '@/store';

export default {
  components: { Content, CampusMenu },
  data() {
    return {
      //菜单分类
      categoryObj: null,
      //墙内容
      contentObj: [],
      //点赞的墙列表
      loveContentIds: [],
      contentVo: {
        pageNum: 1,
        categoryId: null,
      },
      //最低高度
      mainMinHeight: "",
      //是否加载
      loading: true,
      total: 0,
      currentPage: 1,
    };
  },

  //创建的时候自动调用
  created() {

    this.getAllCategorys();
    this.getContent(this.contentVo);
  },
  //创建后
  mounted() {
    this.mainMinHeight = document.documentElement.clientHeight - 45;
    this.contentVo.pageNum = 1;
    // this.contentVo.categoryId = 0;
  },
  methods: {
    //点击菜单后（子组件传递数据）
    selectCatrgory(data) {
      this.contentVo.categoryId = data;
      this.getContent(this.contentVo);
    },

    //获取全部分类
    getAllCategorys() {
      touristApi
        .getCategoryList()
        .then((response) => {
          this.categoryObj = response.data;
        })
        .catch();
    },
    //获取所有内容
    getContent(contentVo) {
      this.loading = true;
      touristApi
        .getContent(contentVo)
        .then((response) => {
          this.contentObj = response.rows;
          this.total = parseInt(response.total);
          this.loveContentIds = response.loveContentIds;
          
          // 同步点赞状态到globalStore
          if (response.loveContentIds && Array.isArray(response.loveContentIds)) {
            globalStore.loveContentIds = [...response.loveContentIds];
            console.log('主界面 - 同步点赞状态到globalStore:', globalStore.loveContentIds);
          }
          
          this.loading = false;
        })
        .catch((response) => {});
    },
    //当页数改变的时候
    handleCurrentChange(val) {
      this.contentVo.pageNum = val;
      this.currentPage = this.contentVo.pageNum;
      this.getContent(this.contentVo);
    },
  },
};
</script>

<style>
.index-bg {
  /* box-shadow: 0 25px 45px rgb(0 0 0 / 10%); */
  /* border: 1px solid rgba(255, 255, 255, 0.5); */
  border-right: 1px solid rgba(255, 255, 255, 0.2);
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 10px;

  max-width: 1122px;
  margin: auto;
}

/* 主内容区域布局 */
.main-content-wrapper {
  display: flex;
  gap: 32px;
  padding-top: 80px; /* 为固定头部留出空间 */
}

/* 内容区域 - 固定宽度 */
.content-t {
  flex: 1;
  max-width: 800px;
  margin: 0 auto;
  padding: 0;
  min-height: 400px; /* 确保有最小高度 */
}

/* 侧边栏容器 - 固定宽度 */
.sidebar-container {
  width: 280px;
  flex-shrink: 0; /* 防止收缩 */
}

/* 空状态样式 */
.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  text-align: center;
  color: #909399;
}

.empty-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.empty-icon {
  font-size: 64px;
  color: #c0c4cc;
  margin-bottom: 16px;
}

.empty-text {
  font-size: 18px;
  font-weight: 500;
  color: #606266;
  margin: 0;
}

.empty-subtext {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.tag-group {
  text-align: center;
}
/* 分页 */
.fenye {
  width: 100%;
  margin: 0 auto;
  text-align: center;
}
/* 标签 */
.clickable {
  margin-top: 5px;
  cursor: pointer;
}
/* 响应式设计 */
@media (max-width: 768px) {
  .main-content-wrapper {
    flex-direction: column;
    gap: 16px;
    padding-top: 70px;
  }

  .content-t {
    padding: 16px 0;
  }

  .sidebar-container {
    width: 100%;
  }
}
/* 双列布局：左内容 + 右侧栏（热度榜） */
.campus-main > .woo-box-flex {
  display: flex;
  align-items: flex-start;
  gap: 24px;
}

/* 内容列固定宽度/最小高度，空内容时不塌陷 */
.campus-main > .woo-box-flex .content-t {
  flex: 0 0 650px;   /* 固定列宽，按你页面宽度可改 720~820 */
  max-width: 800px;
  min-height: 400px; /* 让空状态有可视高度 */
  display: flex;
  flex-direction: column;
  margin-top: 20px; /* 与侧边栏顶部对齐 */
}

/* 右侧栏（热度榜）固定宽度，不随内容列塌陷左移 */
.campus-main > .woo-box-flex .hidden-xs-only {
  flex: 0 0 280px;  /* 与 CampusSide.vue 的宽度一致 */
  max-width: 280px;
  align-self: flex-start;
  margin-top: 20px; /* 与内容区域顶部对齐 */
}
.content-t {
  margin: 0;
}
</style>
