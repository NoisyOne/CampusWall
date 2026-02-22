<template>
  <div class="commen-u" style="margin-top: 5px" v-if="isDel == 0">
    <!-- 评论 -->
    <div class="comment-list">
      <!-- 评论列表 -->
      <div class="comment-item" style="margin-top: 10px">
        <div class="woo-box-flex">
          <!-- 头像 -->
          <el-avatar
            shape="circle"
            :size="40"
            :src="handleCampusUrl(commentObj.avatar)"
          ></el-avatar>
          <!-- 昵称、评论内容、时间 -->
          <div class="woo-box-item-flex" style="margin: -2px 0 0 10px">
            <div>
              <span class="comment-nick">
                {{ commentObj.userNickName }}
                <span v-if="commentObj.toUserNickName != null">
                  <i class="el-icon-caret-right" style="color: black"></i>
                  {{ commentObj.toUserNickName }}</span
                >
              </span>
              <!-- 是否是作者 -->
              <span
                class="comment-item-tag"
                style="background: rgb(254, 44, 85)"
                v-if="commentObj.userId == contentObj.userId"
                ><span>作者</span>
              </span>
            </div>

            <div style="text-align: left; margin-top: 5px" class="comment-content" @click="handleMentionClick">
              <span v-html="formattedContent"></span>
            </div>

            <div
              class="comment-info woo-box-flex woo-box-alignCenter woo-box-justifyBetween"
            >
              <div>
                <span> {{ handelTimeFormat(commentObj.createTime) }} </span>
                <span>·{{ commentObj.address }}</span>
              </div>
              <div class="woo-box-flex" style="margin-right: 20px">
                <!-- 警告按钮 -->
                <div
                  v-if="isOwnComment()"
                  class="comment-iconbed woo-box-flex woo-box-alignCenter woo-box-justifyCenter"
                  @click="onAlertButtonClick"
                >
                  <svg-icon class="comment-tool-iconbed" icon-class="alertCy" />
                </div>

                <!-- 删除按钮 -->
                <div
                  class="comment-iconbed woo-box-flex woo-box-alignCenter woo-box-justifyCenter"
                  @click="delOwnComment(commentObj.commentId)"
                >
                  <svg-icon
                    class="comment-tool-iconbed"
                    v-if="commentObj.userId == loginUserId"
                    icon-class="delete"
                  />
                </div>

                <!-- 回复按钮 -->
                <div
                  class="comment-iconbed woo-box-flex woo-box-alignCenter woo-box-justifyCenter"
                  @click="openCommentChild(commentObj.commentId)"
                >
                  <svg-icon class="comment-tool-iconbed" icon-class="comment" />
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 提醒对话框 -->
    <EyeRemindModal
      ref="eyeRemindModal"
      :contentId="commentObj.commentId"
      :contentType="2"
      @remind-sent="handleRemindSent"
    />

    <!-- 评论弹出框 -->
    <el-dialog title="回复" :visible.sync="dialog" width="600px" append-to-body>
      <div class="woo-box-item-flex" style="align-self: center">
        <MentionInput
          ref="dialogMentionInput"
          v-model="dialogText"
          placeholder="发布你的回复"
          @mentions="dialogMentions = $event"
          @eye-marker-inserted="onEyeMarkerInserted"
          @cy-icon-click="onCyIconClick"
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
  </div>
</template>

<script>
import { getToken } from "@/utils/auth";
import operateApi from "@/api/operate";
import touristApi from "@/api/tourist";
import eyeApi from "@/api/eye";
import commentRemindApi from "@/api/commentRemind";
import MentionInput from "@/components/MentionInput"; // 导入MentionInput组件
import EyeRemindModal from "@/components/EyeRemindModal"; // 导入提醒对话框组件
// 引入统一的通知服务
import { sendMentionNotifications } from "@/utils/mentionNotification";

export default {
  name: "CommentUser",
  props: ["commentObj", "contentObj"],
  components: { MentionInput, EyeRemindModal }, // 注册MentionInput和EyeRemindModal组件
  data() {
    //这里存放数据
    return {
      loginUserId: 0,
      //添加评论参数
      toCommentQuery: {
        contentId: null,
        commentId: null,
        coContent: "",
      },
      //****评论弹出框 */
      dialog: false,
      dialogText: "",
      dialogCommentId: "",
      dialogMentions: [], // 添加mentions数组
      //删除判断，1，为删除
      isDel: 0,
    };
  },
  //生命周期 - 创建完成（可以访问当前this实例）
  created() {},
  //生命周期 - 挂载完成（可以访问DOM元素）
  mounted() {
    if (getToken() !== undefined) {
      this.loginUserId = this.globalVariable.userInfoGlobal.userId;
    }
  },
  computed: {
    formattedContent() {
      // 将评论内容中的@用户名转换为可点击的链接
      if (!this.commentObj.coContent) return '';

      // 匹配 @用户名 格式的文本并将其转换为带特殊类名的span元素
      let content = this.commentObj.coContent;
      const mentionRegex = /(@[\u4e00-\u9fa5_a-zA-Z0-9]+)/g;

      return content.replace(mentionRegex, (match) => {
        const username = match.substring(1); // 去掉@符号
        return `<span class="mention-link" data-username="${username}">${match}</span>`;
      });
    }
  },
  watch: {
    commentObj: {
      immediate: true,
      handler(newValue, oldValue) {},
    },
  },
  //方法集合
  methods: {
    // 检查评论是否属于当前登录用户
    isOwnComment() {
      return this.commentObj.userId === this.loginUserId;
    },

    // 处理插眼提醒按钮点击事件
    async onAlertButtonClick() {
      try {
        // 获取当前用户的插眼列表
        const response = await eyeApi.getEyeList(1, 1000);
        console.log('插眼列表总数:', response.data.total);
        
        // 过滤出针对当前评论的插眼记录
        if (response && response.data && response.data.rows && response.data.rows.length > 0) {
          const eyeCount = response.data.rows.filter(eye => 
            eye.targetType === 2 && eye.targetId === this.commentObj.commentId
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
      // 可以在这里添加额外的处理逻辑
      this.$emit('remind-sent', response);
    },

    //处理@用户名点击事件
    handleMentionClick(event) {
      // 检查点击的元素是否是@用户名链接
      if (event.target.classList.contains('mention-link')) {
        const username = event.target.getAttribute('data-username');
        if (username) {
          this.goToUserProfile(username);
        }
      }
    },

    //跳转到用户个人资料页面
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

    //添加子评论
    openCommentChild(commentId) {
      this.dialog = true;
      this.dialogCommentId = commentId;
      this.dialogText = '';
      this.dialogMentions = [];
    },
    //删除自己的评论（支持双向同步删除）
    async delOwnComment(commentId) {
      // 检查评论内容是否包含插眼标记
      const hasEyeMarker = this.commentObj.coContent && this.commentObj.coContent.includes('👁️');

      // 判断这是哪种类型的评论：
      // - 如果parentId为null/undefined，这是一级评论（对帖子的插眼，targetType=1）
      // - 如果parentId有值，这是子评论（对评论的插眼，targetType=2）
      const isPrimaryComment = !this.commentObj.parentId; // 一级评论
      const targetType = isPrimaryComment ? 1 : 2;

      // 确定targetId：
      // - 一级评论：targetId应该是帖子ID (contentId)
      // - 子评论：targetId应该是被插眼的评论ID (commentId)
      const targetId = isPrimaryComment ? this.contentObj.contentId : commentId;

      // 构造确认消息
      const confirmMessage = hasEyeMarker
        ? `此操作将永久删除该${isPrimaryComment ? '一级' : '子'}评论，相关的插眼记录也会被同步删除，是否继续?`
        : "是否删除评论？";
      const confirmTitle = hasEyeMarker ? "双向同步删除提醒" : "提示";

      try {
        await this.$confirm(confirmMessage, confirmTitle, {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        });

        // 1. 找到要删除的一级评论对象
        const targetComment = this.commentObj;
        if (!targetComment) return;

        // 2. 删除评论
        await operateApi.delOwnComment(commentId);

        // 3. 如果包含插眼标记，同步删除插眼数据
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
          message: hasEyeMarker ? "评论删除成功，相关插眼已同步删除" : "删除成功!"
        });

        // 同步到父组件
        this.$emit('update-comment-total', "refresh");
        this.isDel = 1;
        this.$emit('call-get-comment-list');
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除评论失败:', error);
          this.$message.error('删除失败，请重试');
        } else {
          this.$message({ type: "info", message: "已取消删除" });
        }
      }
    },
    //添加评论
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
            await this.saveEyeData(2, this.dialogCommentId, response.commentId, eyeRemark);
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

        // 发送评论提醒给被回复的评论作者
        try {
          const commentRemindData = {
            senderId: sender.userId,
            senderName: sender.nickName,
            senderAvatar: sender.avatar,
            commentId: createdCommentId,
            parentCommentId: this.dialogCommentId,
            contentId: this.contentObj.contentId,
            content: this.dialogText
          };
          
          console.log('发送子评论提醒:', commentRemindData);
          await commentRemindApi.sendCommentRemind(commentRemindData);
          console.log('子评论提醒发送成功');
        } catch (error) {
          console.error('发送子评论提醒失败:', error);
          // 不中断流程，评论已发布
        }

        this.dialogText = "";

        // 重置插眼状态
        if (dialogInput) {
          dialogInput.resetEyeState();
        }

        this.$emit("update-comment-total", "refresh");
        this.$emit("co-success", response);
      } catch (error) {
        console.error('评论失败:', error);
        this.$message.error('评论失败，请重试');
      }
    },

    // 处理CY图标点击事件
    onCyIconClick() {
      console.log('子评论框中的CY图标被点击了！');
      // 这里可以添加具体的交互逻辑
      // 例如：插入特定文本、显示菜单等
      this.insertCyText();
    },

    // 插入CY相关的文本或功能
    insertCyText() {
      // 在当前评论框中插入特定文本
      this.dialogText += ' [插眼]';
    },

    // 处理插眼标记插入事件
    onEyeMarkerInserted() {
      console.log('插眼标记已插入');
    },

    // 保存插眼数据
    async saveEyeData(targetType, targetId, commentId, remark) {
      try {
        const response = await eyeApi.insertEye(targetType, targetId, commentId, remark);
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
  margin: 0 0 0 10px;
  position: relative;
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
