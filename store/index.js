// store/index.js
import Vue from 'vue';

// 创建一个全局 Vue 实例，存储状态
export const globalStore = new Vue({
  data() {
    return {
      loveContentIds: [], // 响应式状态
      mentionNotifications: [], // @通知列表
      unreadMentionCount: 0, // 未读@通知数量
      hasUnreadMentions: false // 是否有未读@通知
    };
  },
  methods: {
    // 封装修改状态的方法
    addLoveId(id) {
      if (!this.loveContentIds.includes(id)) {
        this.loveContentIds.push(id);
      }
    },
    removeLoveId(id) {
      this.loveContentIds = this.loveContentIds.filter(item => item !== id);
    },
    
    // @通知相关方法
    addMentionNotification(notification) {
      // 添加新的@通知
      this.mentionNotifications.unshift(notification);
      this.unreadMentionCount++;
      this.hasUnreadMentions = true;
      
      // 保存到localStorage
      this.saveMentionNotifications();
    },
    
    markMentionAsRead(notificationId) {
      // 标记@通知为已读
      const notification = this.mentionNotifications.find(n => n.id === notificationId);
      if (notification && !notification.isRead) {
        notification.isRead = true;
        this.unreadMentionCount = Math.max(0, this.unreadMentionCount - 1);
        this.hasUnreadMentions = this.unreadMentionCount > 0;
        this.saveMentionNotifications();
      }
    },
    
    markAllMentionsAsRead() {
      // 标记所有@通知为已读
      this.mentionNotifications.forEach(n => n.isRead = true);
      this.unreadMentionCount = 0;
      this.hasUnreadMentions = false;
      this.saveMentionNotifications();
    },
    
    clearMentionNotifications() {
      // 清空所有@通知
      this.mentionNotifications = [];
      this.unreadMentionCount = 0;
      this.hasUnreadMentions = false;
      this.saveMentionNotifications();
    },
    
    loadMentionNotifications() {
      // 确保只在客户端运行
      if (process.client) {
        // 从localStorage加载@通知
        try {
          const stored = localStorage.getItem('mentionNotifications');
          if (stored) {
            const data = JSON.parse(stored);
            this.mentionNotifications = data.notifications || [];
            this.unreadMentionCount = data.unreadCount || 0;
            this.hasUnreadMentions = this.unreadMentionCount > 0;
          }
        } catch (error) {
          console.error('加载@通知失败:', error);
        }
      }
    },
    
    saveMentionNotifications() {
      // 确保只在客户端运行
      if (process.client) {
        // 保存@通知到localStorage
        try {
          const data = {
            notifications: this.mentionNotifications,
            unreadCount: this.unreadMentionCount
          };
          localStorage.setItem('mentionNotifications', JSON.stringify(data));
        } catch (error) {
          console.error('保存@通知失败:', error);
        }
      }
    }
  },
  
  // 初始化时加载@通知
  created() {
    this.loadMentionNotifications();
  }
});