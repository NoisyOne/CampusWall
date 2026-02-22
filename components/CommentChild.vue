<template>
  <div class="comment-child">
    <div style="margin: 15px 20px 0"><!----></div>

    <div class="comment-children">
      <!-- 一级评论 -->
      <CommentUser
        :commentObj="commentObj"
        :contentObj="contentObj"
        @co-success="commentSuccess"
        @call-get-comment-list="getCommentList"
        @update-comment-total="$emit('update-comment-total', $event)"
      ></CommentUser>
      
      <!-- 子评论列表 -->
      <div class="comment-more-replies">
        <div class="comment-more-list">
          <div class="comment-more-item">
            <!-- 子评论列表 -->
            <div v-if="commentChildren != null && commentChildren.length > 0">
              <div v-for="(item, index) in commentChildren" :key="item.commentId || index">
                <CommentUser
                  :commentObj="item"
                  :contentObj="contentObj"
                  @co-success="commentSuccess"
                  @call-get-commentChild-list="getCommentList"
                  @update-comment-total="$emit('update-comment-total', $event)"
                ></CommentUser>
              </div>
            </div>
            <!-- 无子评论提示 -->
            <div v-else-if="commentChildren != null && commentChildren.length === 0" style="padding: 10px; color: #909399; text-align: center;">
              暂无回复
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 暂无评论 -->
    <div v-if="total == 0"></div>

    <!-- 分页 -->
    <!-- <div class="fenye" v-if="this.$route.name == 'c-contentId'"> -->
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
  </div>
</template>

<script>
import touristApi from "@/api/tourist";
import operateApi from "@/api/operate";

import { getToken } from "@/utils/auth";
//组件
import CommentUser from "@/components/CommentUser";

export default {
  name: "CommentChild",
  props: ["contentObj", "commentObj"],
  components: { CommentUser },
  data() {
    //这里存放数据
    return {
      commentChildren: null,
      //评论请求参数
      commentQuery: {
        contentId: "",
        pageNum: 1,
        pageSize: 5, // 添加pageSize参数
      },

      //登录账户的用户id
      loginUserId: 0,
      //****分页 */
      total: 0, //一级评论数量
      currentPage: 1,
    };
  },
  //生命周期 - 创建完成（可以访问当前this实例）
  created() {
    this.getCommentList(this.currentPage);
  },
  //生命周期 - 挂载完成（可以访问DOM元素）
  mounted() {
    if (getToken() !== undefined) {
      this.loginUserId = this.globalVariable.userInfoGlobal.userId;
    }
  },
  //方法集合
  methods: {
    //加载子评论
    getCommentList(currentPage) {
      this.commentQuery.commentId = this.commentObj.commentId;
      this.commentQuery.contentId = this.contentObj.contentId; // 添加contentId
      this.commentQuery.pageNum = currentPage;
      touristApi.getCommentChildren(this.commentQuery).then((response) => {
        this.commentChildren = response.rows;
        this.total = parseInt(response.total);
      });
    },
    //当页数改变的时候
    handleCurrentChange(val) {
      this.currentPage = val;
      this.getCommentList(this.currentPage);
    },
    //评论成功后
    commentSuccess(response) {
      this.handleCurrentChange(1);
    },
  },
};
</script>
<style>
.comment-nick {
  font-weight: bolder;
  font-size: 12px;
  color: #eb7350;
  text-align: left;
}
.comment-list {
  font-size: 12px;
  /* font-weight: bolder; */
  line-height: 20px;
  color: #333;
}
.comment-info {
  height: 22px;
  margin: 1px 0 0;
  color: #939393;
}
.comment-iconbed {
  width: 22px;
  height: 22px;
  margin: 0 0 0 10px;
}
.comment-more-replies {
  position: relative;
  margin: 6px 0 2px 44px;
}
.comment-more-replies::before {
  content: "";
  position: absolute;
  top: 4px;
  bottom: 4px;
  left: 0;
  border-left: 2px solid #f2f2f2;
}
.comment-more-list {
  padding: 0 0 0px 10px;
  line-height: 20px;
  font-size: 12px;
}
.composer_btn {
  width: 68px;
  padding-left: 0 !important;
  padding-right: 0 !important;
}
/* 作者标签 */
.comment-item-tag {
  flex-shrink: 0;
  font-size: 10px;
  height: 16px;
  margin-left: 8px;
  color: #fff;

  align-items: center;
  border-radius: 4px;
  display: inline-flex;
  font-weight: 500;
  justify-content: center;
  line-height: 20px;
  padding: 0 4px;
}
/* 工具栏图标 */
.comment-tool-iconbed {
  font-size: 14px;
  color: grey;
}
.CommentFeed_more {
  height: 44px;
  background: #fff;
  font-size: 14px;
  color: #333;
  cursor: pointer;
}
.CommentFeed_more:hover {
  color: #eb7350;
}
/* 分页 */
.fenye {
  width: 100%;
  margin: 0 auto;
  text-align: center;
}
</style>
