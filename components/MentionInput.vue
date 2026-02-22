<template>
  <div class="mention-wrapper" @click="focusEditable">
    <div
      class="mention-editable"
      ref="editable"
      contenteditable="true"
      :data-placeholder="placeholder"
      @input="onInput"
      @keyup="onKeyup"
      @keydown.down.prevent="move(1)"
      @keydown.up.prevent="move(-1)"
      @keydown.enter.prevent="confirmActive"
      @keydown.backspace="onBackspace"
      @keydown.delete="onDelete"
    ></div>
    <div class="cy-icon-container">
      <el-tooltip content="插眼" placement="top" effect="light">
        <svg-icon 
          class="cy-svg-icon" 
          :class="{ 'cy-icon-active': eyeIconActive }"
          icon-class="cy" 
          @click="onCyIconClick" 
        />
      </el-tooltip>
    </div>
    <div v-if="panelVisible" class="mention-panel" :style="panelStyle">
      <div
        v-for="(user, idx) in suggestions"
        :key="user.userId || user.id || idx"
        class="mention-item"
        :class="{ active: idx === activeIndex }"
        @mousedown.prevent="selectUser(user)"
      >
        <el-avatar :size="24" :src="handleCampusUrl(user.avatar)" style="margin-right:8px" />
        <span>{{ user.nickName || user.userNickName || user.userName }}</span>
      </div>
      <div v-if="suggestions.length === 0" class="mention-empty">未找到相关用户</div>
    </div>
  </div>
</template>

<script>
import touristApi from "@/api/tourist";
import mentionApi from "@/api/mention";
import { globalStore } from "@/store";

export default {
  name: "MentionInput",
  props: {
    value: { type: String, default: "" },
    placeholder: { type: String, default: "发布你的评论" },
    sendOnSelect: { type: Boolean, default: false },
    contentType: { type: String, default: "comment" }, // 内容类型：comment 或 publish
    contentId: { type: [String, Number], default: null }, // 内容ID
    commentId: { type: [String, Number], default: null }, // 评论ID（如果是回复评论）
  },
  data() {
    return {
      htmlSnapshot: "",
      suggestions: [],
      panelVisible: false,
      panelStyle: { left: "0px", top: "0px" },
      query: "",
      activeIndex: 0,
      mentionStartOffset: null, // 用于替换 @ 查询片段
      debouncer: null,
      // 分页相关属性
      currentPage: 1,
      pageSize: 5,
      totalUsers: 0,
      // @通知相关
      currentMentions: [], // 当前输入框中的@用户列表
      // 插眼功能相关
      eyeIconActive: false,  // 插眼图标激活状态
      hasEyeMarker: false    // 当前输入是否包含插眼标记
    };
  },
  mounted() {
    this.setHTMLFromValue(this.value);
    // 添加全局点击事件监听器
    document.addEventListener('click', this.handleDocumentClick);
    
    // 添加光标位置监听（用于插眼模式下的光标限制）
    if (this.$refs.editable) {
      this.$refs.editable.addEventListener('keyup', this.checkCursorPosition);
      this.$refs.editable.addEventListener('click', this.checkCursorPosition);
      this.$refs.editable.addEventListener('mouseup', this.checkCursorPosition);
    }
  },
  beforeDestroy() {
    // 移除全局点击事件监听器
    document.removeEventListener('click', this.handleDocumentClick);
    
    // 移除光标位置监听
    if (this.$refs.editable) {
      this.$refs.editable.removeEventListener('keyup', this.checkCursorPosition);
      this.$refs.editable.removeEventListener('click', this.checkCursorPosition);
      this.$refs.editable.removeEventListener('mouseup', this.checkCursorPosition);
    }
  },
  watch: {
    value(val) {
      if (this.getPlainText() !== val) {
        this.setHTMLFromValue(val);
      }
    },
  },
  methods: {
    focusEditable() {
      this.$refs.editable && this.$refs.editable.focus();
    },
    setHTMLFromValue(text) {
      // 处理已存在的@用户，转换为mention元素
      const html = (text || "").replace(/(^|\s)@(\S+)/g, (match, prefix, username) => {
        return `${prefix}<span class="mention-tag" contenteditable="false" data-text="@${username}">@<span class="mention-username">${username}</span></span>&nbsp;`;
      });
      this.$refs.editable.innerHTML = html;
      this.emitValue();
    },
    getPlainText() {
      return this.$refs.editable ? this.$refs.editable.innerText.replace(/\u00A0/g, ' ').trimEnd() : "";
    },
    onInput() {
      // 检查插眼标记是否被删除
      if (this.eyeIconActive) {
        const text = this.getPlainText();
        
        // 检查是否还包含插眼emoji标记
        if (!text.startsWith('👁️')) {
          // 插眼标记被删除，自动取消激活状态
          console.log('插眼标记被删除，自动取消激活状态');
          this.eyeIconActive = false;
          this.hasEyeMarker = false;
        }
      }
      
      this.emitValue();
    },
    // 处理退格键删除
    onBackspace(e) {
      const selection = window.getSelection();
      if (selection.rangeCount === 0) return;

      const range = selection.getRangeAt(0);
      const { startContainer, startOffset } = range;

      // 检查是否要删除插眼标记
      if (this.eyeIconActive && this.hasEyeMarker) {
        const text = this.getPlainText();
        
        // 如果文本以插眼emoji开头，且光标在emoji后面
        if (text.startsWith('👁️')) {
          // 检查光标位置是否在emoji之后（位置0-2之间）
          if (startContainer.nodeType === Node.TEXT_NODE) {
            const textBefore = startContainer.textContent.substring(0, startOffset);
            
            // 如果光标在emoji内部或刚好在emoji后面
            if (textBefore.length <= 3) { // emoji + 空格 = 3个字符
              // 删除整个插眼标记，自动取消激活状态
              e.preventDefault();
              this.eyeIconActive = false;
              this.hasEyeMarker = false;
              
              // 清空输入框
              const editable = this.$refs.editable;
              if (editable) {
                editable.innerHTML = '';
                this.emitValue();
              }
              return;
            }
          }
        }
      }

      // 检查是否在mention标签旁边或内部
      let mentionElement = null;

      // 情况1: 光标在mention元素后面
      if (startContainer.nodeType === Node.TEXT_NODE && startOffset === 0) {
        const prevSibling = startContainer.previousSibling;
        if (prevSibling && prevSibling.classList && prevSibling.classList.contains('mention-tag')) {
          mentionElement = prevSibling;
        }
      }

      // 情况2: 光标在mention元素内部
      if (startContainer.nodeType === Node.ELEMENT_NODE) {
        let current = startContainer;
        while (current && current !== this.$refs.editable) {
          if (current.classList && current.classList.contains('mention-tag')) {
            mentionElement = current;
            break;
          }
          current = current.parentNode;
        }
      }

      // 情况3: 选中了mention元素或其子元素
      if (!mentionElement && selection.toString()) {
        const commonAncestor = range.commonAncestorContainer;
        if (commonAncestor.nodeType === Node.ELEMENT_NODE) {
          const mentionTags = commonAncestor.querySelectorAll('.mention-tag');
          for (let tag of mentionTags) {
            if (selection.containsNode(tag, true)) {
              mentionElement = tag;
              break;
            }
          }
        }
      }

      if (mentionElement) {
        e.preventDefault();
        // 删除整个mention元素
        const nextSibling = mentionElement.nextSibling;
        mentionElement.remove();

        // 如果下一个元素是空格，也删除掉
        if (nextSibling && nextSibling.nodeType === Node.TEXT_NODE && nextSibling.textContent.startsWith('\u00A0')) {
          nextSibling.textContent = nextSibling.textContent.substring(1);
        }

        this.emitValue();
        this.focusEditable();
      }
    },

    // 处理Delete键删除
    onDelete(e) {
      const selection = window.getSelection();
      if (selection.rangeCount === 0) return;

      const range = selection.getRangeAt(0);
      const { startContainer, startOffset } = range;

      // 检查是否在mention标签前面
      if (startContainer.nodeType === Node.TEXT_NODE) {
        const nextSibling = startContainer.nextSibling;
        if (nextSibling && nextSibling.classList && nextSibling.classList.contains('mention-tag')) {
          e.preventDefault();
          nextSibling.remove();
          this.emitValue();
        }
      }
    },

    emitValue() {
      // 如果包含插眼标记，发送HTML内容；否则发送纯文本
      const editable = this.$refs.editable;
      if (!editable) return;
      
      const text = this.getPlainText();
      const hasEyeMarker = text.startsWith('👁️');
      
      if (hasEyeMarker) {
        // 包含插眼标记，发送HTML内容
        const htmlContent = editable.innerHTML;
        this.$emit("input", htmlContent);
      } else {
        // 不包含插眼标记，发送纯文本
        this.$emit("input", text);
      }
      
      // 提取所有 mention 的显示名与ID
      if (this.$refs.editable) {
        const mentions = Array.from(this.$refs.editable.querySelectorAll('.mention-tag')).map(n => ({
          text: n.getAttribute('data-text'),
          id: n.getAttribute('data-id') || null,
          nickName: n.querySelector('.mention-username')?.textContent || n.getAttribute('data-text').substring(1)
        }));
        this.currentMentions = mentions;
        this.$emit("mentions", mentions);
      }
    },
    onKeyup(e) {
      // 检测当前光标处的 @ 触发词
      const sel = window.getSelection();
      if (!sel || sel.rangeCount === 0) return;
      const range = sel.getRangeAt(0);
      const { node, offset } = this.locateTextNodeAndOffset(range);
      if (!node) { this.panelVisible = false; return; }
      const textBefore = node.textContent.slice(0, offset);
      // 修改正则表达式，确保在任何位置输入@都能触发
      const match = /(^|\s)@(\S*)$/.exec(textBefore);
      if (match) {
        this.query = match[2] || "";
        this.mentionStartOffset = offset - (this.query.length + 1);
        this.positionPanel();
        this.debounceFetch();
      } else {
        // 特殊处理：检查是否是直接在文本后输入@
        const directMatch = /@(\S*)$/.exec(textBefore);
        if (directMatch) {
          this.query = directMatch[1] || "";
          this.mentionStartOffset = offset - (this.query.length + 1);
          this.positionPanel();
          this.debounceFetch();
        } else {
          this.panelVisible = false;
        }
      }
    },
    locateTextNodeAndOffset(range) {
      let node = range.startContainer;
      let offset = range.startOffset;
      if (node.nodeType === Node.ELEMENT_NODE) {
        if (node.childNodes.length > 0) {
          node = node.childNodes[Math.max(0, offset - 1)] || node.firstChild;
          offset = node && node.nodeType === Node.TEXT_NODE ? node.textContent.length : 0;
        } else {
          return { node: null, offset: 0 };
        }
      }
      if (node.nodeType !== Node.TEXT_NODE) return { node: null, offset: 0 };
      return { node, offset };
    },
    positionPanel() {
      const rect = this.$refs.editable.getBoundingClientRect();
      this.panelStyle = { left: rect.left + 'px', top: (rect.top - 8) + 'px' };
    },
    debounceFetch() {
      clearTimeout(this.debouncer);
      this.debouncer = setTimeout(() => this.fetchUsers(), 200);
    },
    fetchUsers() {
      // 允许空查询展示最近/热门（这里简单为空时展示空列表）
      if (!this.query) {
        this.suggestions = [];
        this.panelVisible = true;
        this.activeIndex = 0;
        return;
      }
      console.log("keyword:", this.query);
      touristApi.searchUser(this.query, this.currentPage, this.pageSize).then(res => {
        const rows = res.rows || [];
        this.suggestions = rows.map(r => ({
          userId: r.userId,
          avatar: r.avatar,
          nickName: r.nickName,
        }));
        this.panelVisible = true;
        this.activeIndex = 0;
      }).catch(() => {
        this.suggestions = [];
        this.panelVisible = true;
        this.activeIndex = 0;
      });
    },
    // 处理上下键事件，支持分页导航
    handleKeyDown(direction) {
      if (!this.panelVisible) return;

      // 如果在第一条且按上键，跳转到上一页
      if (direction === 'up' && this.activeIndex === 0 && this.currentPage > 1) {
        this.handlePageChange(this.currentPage - 1);
        return;
      }

      // 如果在最后一条且按下键，跳转到下一页
      if (direction === 'down' && this.activeIndex === this.suggestions.length - 1 &&
        this.currentPage < Math.ceil(this.totalUsers / this.pageSize)) {
        this.handlePageChange(this.currentPage + 1);
        return;
      }

      // 正常上下移动选择
      const step = direction === 'up' ? -1 : 1;
      const n = this.suggestions.length;
      if (n > 0) {
        this.activeIndex = (this.activeIndex + step + n) % n;
      }
    },
    confirmActive() {
      if (!this.panelVisible) return;
      const u = this.suggestions[this.activeIndex];
      if (u) this.selectUser(u);
    },
    selectUser(user) {
      const sel = window.getSelection();
      if (!sel || sel.rangeCount === 0) return;
      const range = sel.getRangeAt(0);
      const { node } = this.locateTextNodeAndOffset(range);
      if (!node) return;

      const text = node.textContent;
      const before = text.slice(0, this.mentionStartOffset);
      const after = text.slice(range.startOffset);

      // 创建mention标签元素
      const mentionTag = document.createElement('span');
      mentionTag.className = 'mention-tag';
      mentionTag.contentEditable = 'false'; // 防止编辑mention内容
      mentionTag.innerHTML = `@<span class="mention-username">${user.nickName}</span>`;

      // 设置数据属性
      mentionTag.setAttribute('data-text', `@${user.nickName}`);
      mentionTag.setAttribute('data-id', user.userId);

      // 创建文档片段进行替换
      const parent = node.parentNode;
      const frag = document.createDocumentFragment();

      if (before) {
        frag.appendChild(document.createTextNode(before));
      }

      frag.appendChild(mentionTag);
      frag.appendChild(document.createTextNode('\u00A0')); // 添加不间断空格

      if (after) {
        frag.appendChild(document.createTextNode(after));
      }

      parent.replaceChild(frag, node);

      // 将光标定位到mention标签后面
      this.placeCaretAfterElement(mentionTag);
      this.panelVisible = false;
      this.emitValue();

      // 触发mentions事件，让父组件知道有新的@用户
      this.$emit('mention', user);
    },

    placeCaretAfterElement(element) {
      this.$refs.editable.focus();
      const range = document.createRange();
      range.selectNodeContents(element);
      range.collapse(false);
      const sel = window.getSelection();
      sel.removeAllRanges();
      sel.addRange(range);
    },

    placeCaretAtEnd(el) {
      el.focus();
      const range = document.createRange();
      range.selectNodeContents(el);
      range.collapse(false);
      const sel = window.getSelection();
      sel.removeAllRanges();
      sel.addRange(range);
    },

    // 处理全局点击事件，点击输入框外部时隐藏面板
    handleDocumentClick(e) {
      if (!this.$refs.editable?.contains(e.target) && !e.target.closest('.mention-panel')) {
        this.panelVisible = false;
      }
    },

    // 处理分页变化
    handlePageChange(page) {
      this.currentPage = page;
      this.fetchUsers();
      // 页面变化后自动聚焦到第一个选项
      this.$nextTick(() => {
        this.activeIndex = 0;
      });
    },
    move(step) {
      if (!this.panelVisible || this.suggestions.length === 0) return;
      const n = this.suggestions.length;
      this.activeIndex = (this.activeIndex + step + n) % n;
    },

    // 处理头像URL
    handleCampusUrl(avatarUrl) {
      if (!avatarUrl) return '';
      // 如果是完整的http/https链接，直接返回
      if (avatarUrl.startsWith('http')) {
        return avatarUrl;
      }
      // 如果是相对路径，拼接后端服务的基础URL
      const baseUrl = 'http://localhost:8160';
      // 确保路径拼接正确，避免出现双斜杠
      return `${baseUrl}${avatarUrl.startsWith('/') ? '' : '/'}${avatarUrl}`;
    },

    // 点击cy图标时的处理函数
    onCyIconClick() {
      this.toggleEyeIcon();
    },

    // 切换插眼图标状态
    toggleEyeIcon() {
      if (this.eyeIconActive) {
        // 如果已经在插眼状态，取消插眼并清空输入框
        this.cancelEyeMode();
      } else {
        // 进入插眼模式
        this.enterEyeMode();
      }
    },

    // 进入插眼模式
    enterEyeMode() {
      this.eyeIconActive = true;
      this.insertEyeImage();
    },

    // 取消插眼模式
    cancelEyeMode() {
      this.eyeIconActive = false;
      this.hasEyeMarker = false;
      
      // 清空输入框所有内容
      const editable = this.$refs.editable;
      if (editable) {
        editable.innerHTML = '';
        this.emitValue();
      }
    },

    // 插入插眼图片
    insertEyeImage() {
      const editable = this.$refs.editable;
      if (!editable) return;
      
      // 先清空输入框（进入插眼模式时清空）
      editable.innerHTML = '';
      
      // 使用特殊标记：插眼emoji + 空格
      const eyeMarker = '👁️ ';
      const textNode = document.createTextNode(eyeMarker);
      editable.appendChild(textNode);
      
      // 将光标移动到文本末尾
      this.$nextTick(() => {
        const range = document.createRange();
        const selection = window.getSelection();
        
        range.selectNodeContents(editable);
        range.collapse(false); // 折叠到末尾
        
        selection.removeAllRanges();
        selection.addRange(range);
        
        editable.focus();
      });
      
      this.hasEyeMarker = true;
      this.$emit('eye-marker-inserted');
      this.emitValue();
    },

    // 检查是否包含插眼标记
    checkEyeMarker() {
      const text = this.getPlainText();
      this.hasEyeMarker = text.startsWith('👁️');
      return this.hasEyeMarker;
    },

    // 提取插眼备注（移除插眼标记后的文本）
    extractEyeRemark() {
      if (!this.hasEyeMarker) return null;
      
      const text = this.getPlainText();
      
      // 移除开头的插眼emoji和空格，返回剩余文本作为备注
      if (text.startsWith('👁️ ')) {
        return text.substring(3).trim(); // 移除 "👁️ "
      } else if (text.startsWith('👁️')) {
        return text.substring(2).trim(); // 移除 "👁️"
      }
      
      return text.trim();
    },

    // 获取插眼激活状态
    isEyeActive() {
      return this.eyeIconActive;
    },

    // 重置插眼状态（提交评论后调用）
    resetEyeState() {
      this.eyeIconActive = false;
      this.hasEyeMarker = false;
    },

    // 检查光标位置（插眼模式下限制光标不能移到emoji前）
    checkCursorPosition() {
      if (!this.eyeIconActive || !this.hasEyeMarker) return;
      
      const editable = this.$refs.editable;
      if (!editable) return;
      
      const text = this.getPlainText();
      if (!text.startsWith('👁️')) {
        // emoji被删除，取消激活状态
        this.eyeIconActive = false;
        this.hasEyeMarker = false;
        return;
      }
      
      const selection = window.getSelection();
      if (!selection.rangeCount) return;
      
      const range = selection.getRangeAt(0);
      const { startContainer, startOffset } = range;
      
      // 检查光标是否在文本节点中
      if (startContainer.nodeType === Node.TEXT_NODE) {
        const textContent = startContainer.textContent;
        
        // 如果这是包含emoji的文本节点
        if (textContent.startsWith('👁️')) {
          // emoji占2个字符位置，空格占1个，所以最小位置是3
          const minPosition = 3;
          
          if (startOffset < minPosition) {
            // 光标在emoji之前或内部，强制移到emoji后
            this.$nextTick(() => {
              const newRange = document.createRange();
              const newSelection = window.getSelection();
              
              newRange.setStart(startContainer, minPosition);
              newRange.collapse(true);
              
              newSelection.removeAllRanges();
              newSelection.addRange(newRange);
            });
          }
        }
      } else if (startContainer.nodeType === Node.ELEMENT_NODE) {
        // 如果光标在元素节点中，检查是否在第一个文本节点之前
        const firstChild = startContainer.firstChild;
        if (firstChild && firstChild.nodeType === Node.TEXT_NODE && firstChild.textContent.startsWith('👁️')) {
          if (startOffset === 0) {
            // 光标在第一个子节点之前，移到emoji后
            this.$nextTick(() => {
              const newRange = document.createRange();
              const newSelection = window.getSelection();
              
              newRange.setStart(firstChild, 3);
              newRange.collapse(true);
              
              newSelection.removeAllRanges();
              newSelection.addRange(newRange);
            });
          }
        }
      }
    }
  }
}
</script>

<style scoped>
.mention-wrapper {
  position: relative;
}

.mention-editable {
  min-height: 36px;
  line-height: 22px;
  font-size: 14px;
  padding: 8px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background: #fff;
  outline: none;
  word-wrap: break-word;
}

.mention-editable:focus {
  border-color: #409EFF;
  box-shadow: 0 0 0 2px rgba(64,158,255,0.15);
}

.mention-editable:empty:before {
  content: attr(data-placeholder);
  color: #c0c4cc;
}

/* CY 图标容器 - 位于右下角 */
.cy-icon-container {
  position: absolute;
  right: 5px;
  bottom: 5px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 10;
}

.cy-svg-icon {
  width: 20px;
  height: 20px;
  color: #909399;
  transition: all 0.3s ease;
  cursor: pointer;
}

.cy-svg-icon:hover {
  transform: scale(1.2);
  color: #409EFF;
}

.cy-svg-icon.cy-icon-active {
  color: #409EFF;
  transform: scale(1.1);
  animation: pulse 1.5s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.6;
  }
}

/* @标签样式 - 蓝色加粗 */
.mention-editable .mention-tag {
  color: #409EFF;
  font-weight: bold;
  background-color: rgba(64, 158, 255, 0.1);
  border-radius: 3px;
  padding: 2px 4px;
  margin: 0 2px;
  display: inline-block;
  cursor: pointer;
  user-select: none;
  border: 1px solid rgba(64, 158, 255, 0.3);
  transition: all 0.2s ease;
}

.mention-editable .mention-tag:hover {
  background-color: rgba(64, 158, 255, 0.2);
  border-color: rgba(64, 158, 255, 0.5);
}

.mention-editable .mention-username {
  color: inherit;
  font-weight: inherit;
}

/* 添加全局样式以确保@标签在任何位置都显示为蓝色加粗 */
.mention-tag {
  color: #409EFF !important;
  font-weight: bold !important;
}

.mention-username {
  color: inherit !important;
  font-weight: inherit !important;
}

.mention-panel {
  position: fixed;
  transform: translateY(40px);
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 6px;
  box-shadow: 0 8px 20px rgba(0,0,0,0.1);
  padding: 6px;
  min-width: 180px;
  max-height: 220px;
  overflow: auto;
  z-index: 2000;
}

.mention-item {
  display: flex;
  align-items: center;
  padding: 6px 8px;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.mention-item:hover,
.mention-item.active {
  background: #ecf5ff;
}

.mention-empty {
  padding: 8px;
  color: #909399;
  text-align: center;
}

/* 保持原有样式不变，添加分页相关样式 */
.mention-pagination {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: center;
}

/* 防止mention标签被意外选中拖拽 */
.mention-tag {
  -webkit-user-select: none;
  -moz-user-select: none;
  -ms-user-select: none;
  user-select: none;
}
</style>
