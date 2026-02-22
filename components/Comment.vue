<template>
  <div class="Comment">
    <div style="margin: 15px 20px 0"><!----></div>

    <!-- 评论框 -->
    <div class="woo-box-flex" style="margin: 0 10px">
      <div>
        <el-avatar
          class="content-box-avatar"
          shape="circle"
          :size="40"
          :src="handleCampusUrl(contentObj.params.avatar)"
        ></el-avatar>
      </div>

      <div class="woo-box-item-flex">
        <div>
          <div class="woo-box-item-flex" style="align-self: center">
            <MentionInput
              ref="mainMentionInput"
              v-model="toCommentQuery.coContent"
              placeholder="发布你的评论"
              contentType="comment"
              :contentId="contentObj.id"
              @mentions="currentMentions = $event"
              @eye-marker-inserted="onEyeMarkerInserted"
            />
          </div>

          <div style="margin-top: 10px">
            <div class="woo-box-flex woo-box-alignCenter">
              <div class="woo-box-item-flex" style="align-self: center"></div>
              <el-button
                type="primary"
                round:disabled="toCommentQuery.coContent.length <= 0"
                @click="addComment()"
              >
                评论
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="comment-list">
      <!-- 评论列表 -->
      <div
        class="comment-item"
        v-for="(item, keys) in commentOneLevelList"
        :key="keys"
        style="margin-top: 20px"
      >
        <div class="woo-box-flex">
          <!-- 头像 -->
          <el-avatar
            shape="circle"
            :size="40"
            :src="handleCampusUrl(item.avatar)"
          ></el-avatar>
          <!-- 昵称、评论内容、时间 -->
          <div class="woo-box-item-flex" style="margin: -2px 0 0 10px">
            <div>
              <span class="comment-nick"> {{ item.userNickName }}</span>
              <!-- 是否是作者 -->
              <span
                class="comment-item-tag"
                v-if="item.userId == contentObj.userId"
                style="background: rgb(254, 44, 85)"
                ><span>作者</span>
              </span>
            </div>

            <div style="margin-top: 4px" class="comment-content" @click="handleMentionClick">
              <span v-html="formatCommentContent(item.coContent)"></span>
            </div>

            <div
              class="comment-info woo-box-flex woo-box-alignCenter woo-box-justifyBetween"
            >
              <div>
                <span> {{ handelTimeFormat(item.createTime) }} </span>
                <span>·{{ item.address }}</span>
              </div>
              <!-- 删除 回复 -->
              <div class="woo-box-flex" style="margin-right: 20px">
                <!-- 插眼提醒按钮 -->
                <div
                  v-if="isOwnComment(item)"
                  class="comment-iconbed woo-box-flex woo-box-alignCenter woo-box-justifyCenter"
                  @click="onAlertButtonClick(item.commentId)"
                >
                  <svg-icon class="comment-tool-iconbed" icon-class="alertCy" />
                </div>

                <div
                  class="comment-iconbed woo-box-flex woo-box-alignCenter woo-box-justifyCenter"
                  @click="delOwnComment(item.commentId)"
                >
                  <svg-icon
                    class="comment-tool-iconbed"
                    v-if="item.userId == loginUserId"
                    icon-class="delete"
                  />
                </div>
                <!-- 添加子评论 -->
                <div
                  class="comment-iconbed woo-box-flex woo-box-alignCenter woo-box-justifyCenter"
                  @click="openCommentChild(item.commentId)"
                >
                  <svg-icon class="comment-tool-iconbed" icon-class="comment" />
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 更多回复 -->
        <div class="comment-more-replies">
          <div class="comment-more-list">
            <div class="comment-more-item">
              <!-- 作者评论内容 - 显示所有子评论 -->
              <div v-if="item.children !== undefined">
                <CommentUser
                  v-for="childComment in item.children"
                  :key="childComment.commentId"
                  :commentObj="childComment"
                  :contentObj="contentObj"
                  @co-success="commentSuccess"
                  @call-get-comment-list="getCommentList"
                  @update-comment-total="delta => {
    commentTotal += delta;  // 接收子评论删除的数量变化（-1）
    $emit('update-comment-total', commentTotal);  // 同步到 ContentBottom
  }"
                ></CommentUser>
              </div>
            </div>

            <!-- 更多评论的数量 -->
            <div
              class="comment-more-item"
              v-if="item.childrenCount > 0"
              @click="showChildren(item)"
            >
              <div style="color: #eb7350; text-align: left">
                <span>共{{ item.childrenCount }}条回复</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <!-- 查看全部回复 -->
    <div v-if="this.$route.name == 'index' && commentTotal != 0">
      <div
        class="woo-divider-main woo-divider-x"
        style="margin: 7px 20px 0 20px"
      >
        <!---->
      </div>
      <nuxt-link :to="'/c/' + contentObj.contentId">
        <div
          class="woo-box-flex woo-box-alignCenter woo-box-justifyCenter CommentFeed_more"
        >
          <div>查看全部{{ commentTotal }}条评论</div>
          <i class="woo-font woo-font--angleRight"></i>
        </div>
      </nuxt-link>
    </div>
    <!-- 暂无评论 -->
    <div v-if="commentTotal == 0"></div>

    <!-- 分页 -->
    <div class="fenye" v-if="this.$route.name == 'c-contentId'">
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

    <!-- 主评论提醒对话框 -->
    <EyeRemindModal
      ref="mainCommentRemindModal"
      :contentId="currentRemindCommentId"
      :contentType="2"
      @remind-sent="handleMainCommentRemindSent"
    />

    <!-- 评论弹出框 -->
    <el-dialog title="回复" :visible.sync="dialog" width="600px">
      <div class="woo-box-item-flex" style="align-self: center">
        <MentionInput
          ref="dialogMentionInput"
          v-model="dialogText"
          placeholder="发布你的回复"
          @mentions="dialogMentions = $event"
          @eye-marker-inserted="onEyeMarkerInserted"
        />
      </div>
      <div class="woo-box-flex woo-box-alignCenter">
        <div class="woo-box-item-flex" style="align-self: center"></div>
        <el-button
          type="primary"
          round
          style="margin-top: 15px"
          :disabled="dialogText.length <= 0"
          @click="addCommentChild()"
        >
          回复
        </el-button>
      </div>
    </el-dialog>

    <!-- 子评论内容弹出框 -->
    <el-dialog title="回复列表" :visible.sync="dialogChildren" width="600px">
      <div>
        <CommentChild
          v-if="dialogChildren"
          :commentObj="commentOneLevelObj"
          :contentObj="contentObj"
        ></CommentChild>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import touristApi from "@/api/tourist";
import operateApi from "@/api/operate";
import eyeApi from "@/api/eye";
import commentRemindApi from "@/api/commentRemind";

import { getToken } from "@/utils/auth";
// 引入统一的通知服务
import { sendMentionNotifications } from "@/utils/mentionNotification";
//组件
import CommentUser from "@/components/CommentUser";
import CommentChild from "@/components/CommentChild";
import MentionInput from "@/components/MentionInput";
import EyeRemindModal from "@/components/EyeRemindModal";
import Vue from "vue";

export default {
  name: "Comment",
  props: ["contentObj"],
  components: { CommentUser, CommentChild, MentionInput, EyeRemindModal },
  data() {
    //这里存放数据
    return {
      commentOneLevelList: null,
      //评论请求参数
      commentQuery: {
        contentId: "",
        pageNum: 1,
      },
      //添加评论参数
      toCommentQuery: {
        contentId: null,
        commentId: null,
        coContent: "",
      },
      //登录账户的用户id
      loginUserId: 0,
      //评论总数量
      commentTotal: 0,
      //****无限滚动,后续更改 */
      scrollLoading: false,
      scrollNoMore: false,
      //****分页 */
      total: 0, //一级评论数量
      currentPage: 1,
      //****评论弹出框 */
      dialog: false,
      dialogText: "",
      dialogCommentId: "",
      //子评论列表弹出框
      dialogChildren: false,
      //一级评论内容
      commentOneLevelObj: {},
      currentMentions: [],
      dialogMentions: [],
      // 插眼提醒相关
      currentRemindCommentId: null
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
    // 添加事件监听器
    this.$nextTick(() => {
      document.addEventListener('click', this.handleMentionClick);
    });
  },
  beforeDestroy() {
    // 移除事件监听器
    document.removeEventListener('click', this.handleMentionClick);
  },
  //方法集合
  methods: {
    // 检查评论是否属于当前登录用户
    isOwnComment(comment) {
      return comment.userId === this.loginUserId;
    },

    // 处理插眼提醒按钮点击事件
    async onAlertButtonClick(commentId) {
      console.log('一级评论插眼提醒按钮被点击，commentId:', commentId);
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
            if (this.$refs.mainCommentRemindModal) {
              this.$refs.mainCommentRemindModal.openModal();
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

    // 处理主评论提醒发送成功事件
    handleMainCommentRemindSent(response) {
      console.log('主评论提醒发送成功:', response);
      this.$message.success('提醒发送成功');
    },

    //加载一级评论
    async getCommentList(currentPage) {
      this.commentQuery.contentId = this.contentObj.contentId;
      this.commentQuery.pageNum = currentPage;

      try {
        const response = await touristApi.getOneLevelComment(this.commentQuery);
        this.commentOneLevelList = this.handleTree(response.rows, "commentId");

        // 获取当前用户的所有插眼记录
        let userEyeMap = {};
        try {
          const eyeListResponse = await eyeApi.getEyeList(1, 1000); // 获取所有插眼记录
          if (eyeListResponse && eyeListResponse.rows) {
            // 创建一个映射：targetId -> remark
            eyeListResponse.rows.forEach(eye => {
              if (eye.targetType === 2) { // 只处理评论类型的插眼
                userEyeMap[eye.targetId] = eye.remark;
              }
            });
            console.log('用户插眼映射:', userEyeMap);
          }
        } catch (error) {
          console.error('获取插眼列表失败:', error);
        }

        // 处理数据
        for (let i = 0; i < this.commentOneLevelList.length; i++) {
          const comment = this.commentOneLevelList[i];

          // 检查这条评论是否是插眼评论
          if (userEyeMap[comment.commentId]) {
            // 是插眼评论，在内容前加上emoji
            const remark = userEyeMap[comment.commentId];
            comment.coContent = `👁️ ${remark}`;
            console.log('插眼评论显示:', comment.commentId, comment.coContent);
          }

          // 处理子评论
          if (comment.children !== undefined) {
            // 调试信息：检查后端返回的childrenCount和实际children数量
            console.log(`评论 ${comment.commentId} - 后端childrenCount: ${comment.childrenCount}, 实际children数量: ${comment.children.length}`);

            // 如果后端没有返回childrenCount，则使用children.length
            if (!comment.childrenCount) {
              comment.childrenCount = comment.children.length;
            }

            // 同样检查子评论是否是插眼评论
            comment.children.forEach(child => {
              if (userEyeMap[child.commentId]) {
                const remark = userEyeMap[child.commentId];
                child.coContent = `👁️ ${remark}`;
                console.log('子评论插眼显示:', child.commentId, child.coContent);
              }
            });
          } else {
            comment.childrenCount = 0;
          }

          Vue.set(this.commentOneLevelList, i, comment);
        }

        this.commentTotal = parseInt(response.allTotal);
        this.total = parseInt(response.total);

        this.$emit('update-comment-total', this.commentTotal);
        console.log("Comment.vue 中 commentTotal 赋值后：", this.commentTotal);
      } catch (error) {
        console.error('获取评论列表失败:', error);
      }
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
    //添加评论
    async addComment() {
      this.toCommentQuery.commentId = null;
      this.toCommentQuery.contentId = this.contentObj.contentId;

      // 检查是否是插眼评论（通过检查输入框内容是否以emoji开头）
      const mainInput = this.$refs.mainMentionInput;
      const inputText = mainInput ? mainInput.getPlainText() : '';
      const isEyeComment = inputText.startsWith('👁️');

      console.log('输入框内容:', inputText);
      console.log('是否是插眼评论:', isEyeComment);

      // 如果是插眼评论，提取纯文本备注（不含emoji）
      let eyeRemark = '';
      if (isEyeComment) {
        // 移除开头的emoji和空格，获取纯文本备注
        if (inputText.startsWith('👁️ ')) {
          eyeRemark = inputText.substring(3).trim();
        } else if (inputText.startsWith('👁️')) {
          eyeRemark = inputText.substring(2).trim();
        }

        console.log('提取的备注内容（不含emoji）:', eyeRemark);

        // 检查是否已经插眼过
        try {
          const eyeStatus = await eyeApi.checkEyeStatus(1, this.contentObj.contentId);
          if (eyeStatus && eyeStatus.data && eyeStatus.data.hasEye) {
            this.$message.warning('您已经插眼过了');
            // 重置插眼状态
            if (mainInput) {
              mainInput.resetEyeState();
            }
            return;
          }
        } catch (error) {
          console.error('检查插眼状态失败:', error);
          // 继续提交，不中断流程
        }
      }

      const payload = {
        ...this.toCommentQuery,
        mentionUserIds: (this.currentMentions || []).filter(m=>m && m.id).map(m=>m.id),
        mentionTexts: (this.currentMentions || []).map(m=>m && m.text)
      };

      try {
        const response = await operateApi.toComment(payload);

        this.$message({
          type: "success",
          message: "评论成功!",
        });

        // 如果是插眼评论，保存插眼数据（只保存备注，不含emoji）
        if (isEyeComment && eyeRemark) {
          console.log('保存插眼数据 - targetType: 1, targetId:', this.contentObj.contentId, ', remark:', eyeRemark);

          try {
            await this.saveEyeData(1, this.contentObj.contentId, response.commentId,eyeRemark);
            console.log('插眼数据保存成功');
          } catch (error) {
            console.error('插眼数据保存失败:', error);
            this.$message.warning('插眼保存失败，但评论已发布');
          }
        }

        // 使用统一的通知服务发送@通知
        const sender = (this.globalVariable.userInfoGlobal) || {};
        const createdCommentId = response.commentId || null;
        console.log("commentId:", createdCommentId);
        sendMentionNotifications({
          sender,
          mentions: this.currentMentions,
          contentType: 'comment',
          messageType:'mention',
          contentId: this.contentObj.contentId,
          parentCommentId: null,
          commentContent: response.coContent,
          createdCommentId: createdCommentId
        });

        // 发送评论提醒给帖子作者
        try {
          const commentRemindData = {
            senderId: sender.userId,
            senderName: sender.nickName,
            senderAvatar: sender.avatar,
            commentId: createdCommentId,
            parentCommentId: null,
            contentId: this.contentObj.contentId,
            content: this.toCommentQuery.coContent
          };
          
          console.log('发送评论提醒:', commentRemindData);
          await commentRemindApi.sendCommentRemind(commentRemindData);
          console.log('评论提醒发送成功');
        } catch (error) {
          console.error('发送评论提醒失败:', error);
          // 不中断流程，评论已发布
        }

        this.toCommentQuery.coContent = "";
        this.currentMentions = [];

        // 重置插眼状态
        if (mainInput) {
          mainInput.resetEyeState();
        }

        this.getCommentList(1);
      } catch (error) {
        console.error('评论失败:', error);
        this.$message.error('评论失败，请重试');
      }
    },
    //删除自己的评论
    delOwnComment(commentId) {
      this.$confirm("是否删除评论？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(async () => {
          // 1. 找到要删除的一级评论对象
          const targetComment = this.commentOneLevelList.find(
            item => item.commentId === commentId
          );
          if (!targetComment) return;

          // 2. 检查评论内容是否包含插眼标记
          const hasEyeMarker = targetComment.coContent && targetComment.coContent.includes('👁️');

          // 3. 删除评论
          try {
            await operateApi.delOwnComment(commentId);

            // 4. 如果包含插眼标记，同步删除插眼数据
            if (hasEyeMarker) {
              try {
                await eyeApi.cancelEye(commentId);
                console.log('插眼数据已同步删除');
              } catch (error) {
                console.error('删除插眼数据失败:', error);
              }
            }

            this.$message({
              type: "success",
              message: "删除成功!",
            });

            // 同步到父组件
            this.$emit('update-comment-total');
            this.commentOneLevelList = this.commentOneLevelList.filter(
              item => item.commentId !== commentId
            );

            // 5. 重新获取评论列表（确保与后端数据一致）
            await this.getCommentList(this.currentPage);
          } catch (error) {
            console.error('删除评论失败:', error);
            this.$message.error('删除失败，请重试');
          }
        })
        .catch(() => {
          this.$message({
            type: "info",
            message: "已取消删除",
          });
        });
    },
    //添加子评论
    openCommentChild(commentId) {
      this.dialog = true;
      this.dialogCommentId = commentId;
      this.dialogText = '';
      this.dialogMentions = [];
    },
    async addCommentChild() {
      // 创建临时对象用于提交，避免影响主评论框
      const tempCommentData = {
        commentId: this.dialogCommentId,
        contentId: null,
        coContent: this.dialogText
      };

      // 检查是否是插眼评论（通过检查输入框内容是否以emoji开头）
      const dialogInput = this.$refs.dialogMentionInput;
      const inputText = dialogInput ? dialogInput.getPlainText() : '';
      const isEyeComment = inputText.startsWith('👁️');

      console.log('子评论 - 输入框内容:', inputText);
      console.log('子评论 - 是否是插眼评论:', isEyeComment);

      // 如果是插眼评论，提取纯文本备注（不含emoji）
      let eyeRemark = '';
      if (isEyeComment) {
        // 移除开头的emoji和空格，获取纯文本备注
        if (inputText.startsWith('👁️ ')) {
          eyeRemark = inputText.substring(3).trim();
        } else if (inputText.startsWith('👁️')) {
          eyeRemark = inputText.substring(2).trim();
        }

        console.log('提取的备注内容（不含emoji）:', eyeRemark);

        // 检查是否已经插眼过
        try {
          const eyeStatus = await eyeApi.checkEyeStatus(2, this.dialogCommentId);
          if (eyeStatus && eyeStatus.data && eyeStatus.data.hasEye) {
            this.$message.warning('您已经插眼过了');
            // 重置插眼状态
            if (dialogInput) {
              dialogInput.resetEyeState();
            }
            return;
          }
        } catch (error) {
          console.error('检查插眼状态失败:', error);
          // 继续提交，不中断流程
        }
      }

      this.dialog = false;
      const payload = {
        ...tempCommentData,
        mentionUserIds: (this.dialogMentions || []).filter(m=>m && m.id).map(m=>m.id),
        mentionTexts: (this.dialogMentions || []).map(m=>m && m.text)
      };

      try {
        const response = await operateApi.toComment(payload);

        this.$message({
          type: "success",
          message: "评论成功!",
        });

        // 如果是插眼评论，保存插眼数据（只保存备注，不含emoji）
        // 注意：targetId应该是被插眼的评论ID（this.dialogCommentId），而不是新创建的评论ID
        if (isEyeComment && eyeRemark) {
          try {
            await this.saveEyeData(2, this.dialogCommentId, response.commentId,eyeRemark);
            console.log('插眼数据保存成功');
          } catch (error) {
            console.error('插眼数据保存失败:', error);
            this.$message.warning('插眼保存失败，但评论已发布');
          }
        }

        // 使用统一的通知服务发送@通知
        const sender = (this.globalVariable && this.globalVariable.userInfoGlobal) || {};
        const createdCommentId = response.commentId || null;
        sendMentionNotifications({
          sender,
          mentions: this.dialogMentions,
          contentType: 'comment',
          contentId: this.contentObj.contentId,
          commentId: this.dialogCommentId,
          content: this.dialogText,
          createdCommentId: createdCommentId
        });

        this.dialogText = "";

        // 重置插眼状态
        if (dialogInput) {
          dialogInput.resetEyeState();
        }

        this.currentPage = 1;
        this.getCommentList(this.currentPage);
      } catch (error) {
        console.error('评论失败:', error);
        this.$message.error('评论失败，请重试');
      }
    },
    //查看子评论
    showChildren(commentObj) {
      this.commentOneLevelObj = commentObj;
      this.dialogChildren = true;
    },

    // 处理插眼标记插入事件
    onEyeMarkerInserted() {
      console.log('插眼标记已插入');
    },

    // 处理主评论框CY图标点击事件
    onMainCyIconClick() {
      this.insertMainCyText();
    },

    // 处理评论弹出框CY图标点击事件
    onDialogCyIconClick() {
      this.insertDialogCyText();
    },

    // 插入CY相关的文本到主评论框
    insertMainCyText() {
      // 在当前评论框中插入特定文本
      this.toCommentQuery.coContent += ' [插眼]';
    },

    // 插入CY相关的文本到弹出评论框
    insertDialogCyText() {
      // 在当前评论框中插入特定文本
      this.dialogText += ' [插眼]';
    },

    // 格式化评论内容，将@用户名转换为可点击的链接
    formatCommentContent(content) {
      if (!content) return '';

      // 匹配 @用户名 格式的文本并将其转换为带特殊类名的span元素
      const mentionRegex = /(@[\u4e00-\u9fa5_a-zA-Z0-9]+)/g;

      return content.replace(mentionRegex, (match) => {
        const username = match.substring(1); // 去掉@符号
        return `<span class="mention-link" data-username="${username}">${match}</span>`;
      });
    },

    // 处理@用户名点击事件
    handleMentionClick(event) {
      // 检查点击的元素是否是@用户名链接
      if (event.target.classList.contains('mention-link')) {
        const username = event.target.getAttribute('data-username');
        if (username) {
          this.goToUserProfile(username);
        }
      }
    },

    // 跳转到用户个人资料页面
    goToUserProfile(username) {
      // 首先需要根据用户名查找用户ID
      this.findUserIdByUsername(username).then(userId => {
        if (userId) {
          // 跳转到用户个人主页
          this.$router.push(`/user/home?userId=${userId}`);
        } else {
          this.$message.warning(`用户 ${username} 不存在`);
        }
      });
    },

    // 根据用户名查找用户ID
    async findUserIdByUsername(username) {
      try {
        // 使用touristApi搜索用户
        const response = await touristApi.searchUser(username, 1, 1);
        if (response && response.rows && response.rows.length > 0) {
          return response.rows[0].userId;
        }
        return null;
      } catch (error) {
        console.error('查找用户失败:', error);
        return null;
      }
    },

    // 保存插眼数据
    async saveEyeData(targetType, targetId, commentId,remark) {
      try {
        const response = await eyeApi.insertEye(targetType, targetId, commentId,remark);
        console.log('插眼保存成功:', response);
        return response;
      } catch (error) {
        console.error('插眼保存失败:', error);
        throw error;
      }
    }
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
  text-decoration: none !important;
}

.CommentFeed_more:hover {
  color: #eb7350;
  text-decoration: none;
}

/* nuxt-link 默认样式覆盖 */
.nuxt-link-exact-active,
.nuxt-link-active,
nuxt-link {
  text-decoration: none;
}
/* 分页 */
.fenye {
  width: 100%;
  margin: 0 auto;
  text-align: center;
}

/* @用户链接样式 */
.mention-link {
  color: #409EFF !important;
  font-weight: bold;
  text-decoration: none;
  cursor: pointer;
  margin-right: 2px;
}

.mention-link:hover {
  color: #66b1ff !important;
  text-decoration: none;
}
</style>
