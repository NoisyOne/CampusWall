<template>
  <div class="ContentBottom">
    <div
      class="content-bootom-svg woo-box-flex woo-box-alignCenter"
      style="margin: 10px 15px 15px 0px"
    >
      <!-- 分享链接 -->
      <div class="woo-box-item-flex">
        <el-popover
          placement="top"
          trigger="click"
          popper-class="share-popover"
        >
          <div class="share-list">
            <el-button type="text" class="share-item" @click="copys($event, contentObj.contentId)">分享链接</el-button>
            <el-button type="text" class="share-item" @click="quote()">引用</el-button>
          </div>
          <div
            slot="reference"
            class="content-bottom-hover woo-box-flex woo-box-alignCenter woo-box-justifyCenter"
          >
            <div class="woo-pop-wrap">
              <img width="20" height="20" src="~/assets/images/fenxiang.png" />
              <span>分享</span>
            </div>
          </div>
        </el-popover>
      </div>
      <!-- 评论 -->
      <div class="woo-box-item-flex">
        <div
          class="content-bottom-hover woo-box-flex woo-box-alignCenter woo-box-justifyCenter"
          @click="clickComment()"
        >
          <div class="woo-pop-wrap">
            <img width="20" height="20" src="~/assets/images/pinlun.png" />
            <!-- <svg-icon style="width: 18; height: 18" icon-class="comment" /> -->
            <span>评论</span>
            <span class="comment_num">{{this.commentTotal }}</span>
          </div>
        </div>
      </div>
      <!-- 赞 -->
      <div class="woo-box-item-flex">
        <div
          class="content-bottom-hover woo-box-flex woo-box-alignCenter woo-box-justifyCenter"
          @click="setZan(contentObj.contentId)"
        >
          <div class="woo-pop-wrap">
            <img width="20" height="20" :src="zanImg" />
            <span class="zan-num">{{ contentObj.loveCount }}</span>
          </div>
        </div>
      </div>
    </div>
    <!-- 评论列表 -->
    <div v-if="showComment">
      <Comment :contentObj="contentObj" @update-comment-total="handleCommentTotal" ></Comment>
    </div>
  </div>
</template>

<script>
const dzNotImage = require("~/assets/images/dz.png");
const dzImage = require("~/assets/images/dz1.png");

import operateApi from "@/api/operate";
import touristApi from "@/api/tourist";
import { globalStore } from '@/store';

//复制
import Clipboard from "clipboard";
//认证
import { getToken, setToken, removeToken } from "@/utils/auth";
//组件
import Comment from "@/components/Comment";

export default {
  name: "ContentBottom",
  props: ["zanBoolean", "contentObj"],
  components: { Comment },
  data() {
    //这里存放数据
    return {
      //点赞/没点赞的图片地址
      zanImg: "",
      //是否显示评论
      showComment: false,
      isZanBoo: false,
      commentTotal: 0,
      commentFunction: null
    };
  },
  //生命周期 - 创建完成（可以访问当前this实例）
  created() {
    this.getCommentCount();
  },
  //生命周期 - 挂载完成（可以访问DOM元素）
  mounted() {
    if (this.$route.name == "c-contentId") {
      this.showComment = true;
    }

  },
  watch: {
    zanBoolean: {
      handler(newVal, oldVal) {
        // console.log(newVal, oldVal)
        this.isZanBoo = this.zanBoolean;
        this.isZan();
      },
      deep: true,
      immediate: true,
    },
  },
  //方法集合
  methods: {
    getCommentCount(){
      touristApi.getCommentCount(this.contentObj.contentId).then((response) => {
        this.commentTotal = response.totalCount;
      });
    },
    handleCommentTotal(newTotal) {
      if (newTotal === "refresh") {
        this.getCommentCount();
      } else if (typeof newTotal === 'number') {
        this.commentTotal = newTotal;
      } else {
        this.getCommentCount();
      }
    },
    //判断是否被点赞
    isZan() {
      if (this.isZanBoo == false) {
        this.zanImg = dzNotImage;
        return false;
      } else {
        this.zanImg = dzImage;
        return true;
      }
    },
    //点击评论
    clickComment() {
      this.showComment = !this.showComment;
    },
    //点赞
    setZan(contentId) {
      // 添加防抖机制，防止用户快速点击
      if (this.isProcessingZan) {
        return; // 如果正在处理点赞请求，则忽略新的请求
      }
      
      if (getToken() === undefined) {
        this.$router.push({ path: "/userlogin", query: { id: "1" } });
      } else {
        this.isProcessingZan = true; // 设置处理标志
        
        // 记录操作前的状态，用于接口失败时回滚
        const prevZanStatus = this.isZanBoo;
        const prevLoveCount = this.contentObj.loveCount;

        if (this.isZanBoo) {
          // 取消点赞
          this.isZanBoo = false;
          this.contentObj.loveCount--;
          // 从全局store中移除
          globalStore.removeLoveId(contentId);
        } else {
          // 点赞
          this.isZanBoo = true;
          this.contentObj.loveCount++;
          // 添加到全局store
          globalStore.addLoveId(contentId);
        }
        this.isZan(contentId);

        // 调用接口
        operateApi.zanContent(contentId).then((response) => {
          if (response.data === 1 || response.data === 0) {
            // 接口成功后，通知父组件更新点赞状态
            this.$parent.$emit('zan-change', contentId, this.isZanBoo);
          }
        }).catch((error) => {
          // 接口失败回滚状态
          if (prevZanStatus) {
            globalStore.addLoveId(contentId); // 如果之前是点赞状态，恢复
          } else {
            globalStore.removeLoveId(contentId); // 如果之前不是点赞状态，移除
          }
          
          this.isZanBoo = prevZanStatus;
          this.contentObj.loveCount = prevLoveCount;
          this.isZan(contentId); // 回滚图标状态
          this.$notify({
            title: "错误",
            message: "网络异常，点赞失败",
            type: "error"
          });
        }).finally(() => {
          // 无论成功或失败，都要清除处理标志
          this.isProcessingZan = false;
        });
      }
    },
    //复制分享链接
    copys(e, contentId) {
      const hostname = window.location.origin;
      const clipboard = new Clipboard(e.target, {
        text: () => hostname + "/c/" + contentId,
      });
      clipboard.on("success", (e) => {
        const h = this.$createElement;
        this.$notify({
          title: "复制成功：",
          message: h("i", { style: "color: teal" }, "快去分享给好盆友吧!"),
        });
        // 释放内存
        clipboard.destroy();
      });

      clipboard.on("error", (e) => {
        // 不支持复制
        this.$message({
          message: "该浏览器不支持自动复制",
          type: "warning",
        });
        // 释放内存
        clipboard.destroy();
      });
    },
    //引用帖子
    quote(){
      
    }
  },
};
</script>
<style>
.content-bootom-svg {
  font-size: 10px;
  font-weight: bolder;
  color: rgb(110, 110, 110);
}
.zan-num {
  font-weight: bolder;
  cursor: pointer;
  font-size: 10px;
  margin-left: 5px;
}
.content-bottom-hover {
  cursor: pointer;
  color: rgb(110, 110, 110);
}
.content-bottom-hover:hover {
  color: coral;
}
/* 分享弹层样式 */
.share-popover {
  padding: 8px 0;
}
.share-list {
  display: flex;
  flex-direction: column;
}
.share-item {
  padding: 6px 12px;
  text-align:justify;
  width:fit-content
}
</style>