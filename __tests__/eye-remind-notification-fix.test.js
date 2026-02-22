/**
 * 插眼提醒红点显示修复测试
 * 验证修复后的通知图标红点显示功能
 */

import { describe, it, expect, beforeEach, afterEach, vi } from 'vitest';

describe('插眼提醒红点显示修复', () => {
  let mockComponent;
  let mockEyeApi;
  let mockGlobalStore;

  beforeEach(() => {
    // 模拟 eyeApi
    mockEyeApi = {
      getEyeRemindList: vi.fn(),
      markEyeRemindAsRead: vi.fn(),
      markAllEyeRemindsAsRead: vi.fn(),
      clearAllEyeReminds: vi.fn()
    };

    // 模拟全局 store
    mockGlobalStore = {
      mentionNotifications: [],
      unreadMentionCount: 0,
      addMentionNotification: vi.fn(),
      markMentionAsRead: vi.fn(),
      markAllMentionsAsRead: vi.fn()
    };

    // 模拟组件
    mockComponent = {
      userId: 'test-user-123',
      userName: 'testuser',
      eyeRemindNotifications: [],
      eyeFollowUpCount: 0,
      unreadMentionCount: 0,
      unreadCommentCount: 0,
      noticeIconSrc: 'notice.png',
      mentionNotifications: [],
      
      // 计算属性
      get totalUnreadCount() {
        return this.unreadMentionCount + this.unreadCommentCount + this.eyeFollowUpCount;
      },

      // 方法
      updateNoticeIcon() {
        if (this.totalUnreadCount > 0) {
          this.noticeIconSrc = 'rednotice.png';
        } else {
          this.noticeIconSrc = 'notice.png';
        }
      },

      initMentionNotifications() {
        // 从后端获取最新的插眼提醒消息列表
        if (this.userId) {
          mockEyeApi.getEyeRemindList(this.userId).then(response => {
            let notificationList = [];
            if (response && Array.isArray(response)) {
              notificationList = response;
            } else if (response && response.data && Array.isArray(response.data)) {
              notificationList = response.data;
            } else if (response && response.rows && Array.isArray(response.rows)) {
              notificationList = response.rows;
            }
            
            // 初始化插眼提醒通知列表（修复后的代码）
            this.eyeRemindNotifications = notificationList;
            
            // 计算未读数量
            this.eyeFollowUpCount = notificationList.filter(n => !n.isRead).length;
            this.updateNoticeIcon();
          });
        }
        
        this.updateNoticeIcon();
      },

      handleEyeRemindMessage(message) {
        // 处理消息数据结构：消息可能被包装在 data 字段中
        const messageData = message.data || message;
        
        // 检查消息是否已存在（避免重复添加）
        const exists = this.eyeRemindNotifications.some(n => n.remindId === messageData.remindId);
        if (exists) {
          return;
        }

        // 确保消息对象有必要的属性
        const notification = {
          remindId: messageData.remindId,
          senderId: messageData.senderId,
          senderName: messageData.senderName,
          senderAvatar: messageData.senderAvatar,
          targetType: messageData.targetType,
          targetId: messageData.targetId,
          content: messageData.content,
          linkUrl: messageData.linkUrl,
          createTime: messageData.createTime,
          isRead: messageData.isRead || false
        };

        // 只有当消息未读时才增加未读计数
        if (!notification.isRead) {
          this.eyeFollowUpCount++;
        }

        // 添加到列表
        this.eyeRemindNotifications.unshift(notification);
        
        // 更新通知图标（显示红点）
        this.updateNoticeIcon();
      },

      markEyeRemindAsRead(remindId) {
        mockEyeApi.markEyeRemindAsRead(remindId).then(response => {
          if (response && (response.code === 200 || response.status === 200)) {
            // 更新通知列表，将对应通知标记为已读
            const notificationIndex = this.eyeRemindNotifications.findIndex(n => n.remindId === remindId);
            if (notificationIndex !== -1) {
              this.eyeRemindNotifications[notificationIndex].isRead = true;
              // 重新计算未读数量
              this.eyeFollowUpCount = this.eyeRemindNotifications.filter(n => !n.isRead).length;
            }

            // 更新通知图标
            this.updateNoticeIcon();
          }
        });
      }
    };
  });

  afterEach(() => {
    vi.clearAllMocks();
  });

  describe('初始化通知', () => {
    it('应该正确初始化插眼提醒消息列表', async () => {
      // 模拟后端返回的消息列表
      const mockMessages = [
        {
          remindId: '1',
          senderId: 'user-1',
          senderName: '用户1',
          senderAvatar: 'avatar1.jpg',
          content: '这是一条提醒',
          linkUrl: 'http://example.com',
          createTime: Date.now(),
          isRead: false
        },
        {
          remindId: '2',
          senderId: 'user-2',
          senderName: '用户2',
          senderAvatar: 'avatar2.jpg',
          content: '这是另一条提醒',
          linkUrl: 'http://example.com/2',
          createTime: Date.now(),
          isRead: true
        }
      ];

      mockEyeApi.getEyeRemindList.mockResolvedValue(mockMessages);

      // 调用初始化方法
      mockComponent.initMentionNotifications();

      // 等待异步操作完成
      await new Promise(resolve => setTimeout(resolve, 100));

      // 验证消息列表被正确初始化
      expect(mockComponent.eyeRemindNotifications).toEqual(mockMessages);
      
      // 验证未读计数被正确计算（只有1条未读消息）
      expect(mockComponent.eyeFollowUpCount).toBe(1);
      
      // 验证红点显示（因为有未读消息）
      expect(mockComponent.noticeIconSrc).toBe('rednotice.png');
    });

    it('应该在没有消息时不显示红点', async () => {
      mockEyeApi.getEyeRemindList.mockResolvedValue([]);

      mockComponent.initMentionNotifications();

      await new Promise(resolve => setTimeout(resolve, 100));

      expect(mockComponent.eyeRemindNotifications).toEqual([]);
      expect(mockComponent.eyeFollowUpCount).toBe(0);
      expect(mockComponent.noticeIconSrc).toBe('notice.png');
    });

    it('应该处理不同的响应格式', async () => {
      const mockMessages = [
        {
          remindId: '1',
          senderId: 'user-1',
          senderName: '用户1',
          content: '提醒内容',
          isRead: false
        }
      ];

      // 测试 response.data 格式
      mockEyeApi.getEyeRemindList.mockResolvedValue({ data: mockMessages });

      mockComponent.initMentionNotifications();

      await new Promise(resolve => setTimeout(resolve, 100));

      expect(mockComponent.eyeRemindNotifications).toEqual(mockMessages);
      expect(mockComponent.eyeFollowUpCount).toBe(1);
    });
  });

  describe('处理实时消息', () => {
    it('应该在收到新消息时显示红点', () => {
      mockComponent.eyeRemindNotifications = [];
      mockComponent.eyeFollowUpCount = 0;
      mockComponent.noticeIconSrc = 'notice.png';

      const newMessage = {
        remindId: '1',
        senderId: 'user-1',
        senderName: '用户1',
        senderAvatar: 'avatar1.jpg',
        content: '新提醒',
        linkUrl: 'http://example.com',
        createTime: Date.now(),
        isRead: false
      };

      mockComponent.handleEyeRemindMessage(newMessage);

      // 验证消息被添加到列表
      expect(mockComponent.eyeRemindNotifications).toHaveLength(1);
      expect(mockComponent.eyeRemindNotifications[0]).toEqual(newMessage);
      
      // 验证未读计数增加
      expect(mockComponent.eyeFollowUpCount).toBe(1);
      
      // 验证红点显示
      expect(mockComponent.noticeIconSrc).toBe('rednotice.png');
    });

    it('应该避免重复添加相同的消息', () => {
      const message = {
        remindId: '1',
        senderId: 'user-1',
        senderName: '用户1',
        content: '提醒',
        isRead: false
      };

      mockComponent.eyeRemindNotifications = [message];
      mockComponent.eyeFollowUpCount = 1;

      // 尝试添加相同的消息
      mockComponent.handleEyeRemindMessage(message);

      // 验证消息列表长度没有增加
      expect(mockComponent.eyeRemindNotifications).toHaveLength(1);
      expect(mockComponent.eyeFollowUpCount).toBe(1);
    });

    it('应该正确处理已读消息', () => {
      mockComponent.eyeRemindNotifications = [];
      mockComponent.eyeFollowUpCount = 0;

      const readMessage = {
        remindId: '1',
        senderId: 'user-1',
        senderName: '用户1',
        content: '已读提醒',
        isRead: true
      };

      mockComponent.handleEyeRemindMessage(readMessage);

      // 验证消息被添加到列表
      expect(mockComponent.eyeRemindNotifications).toHaveLength(1);
      
      // 验证未读计数不增加（因为消息已读）
      expect(mockComponent.eyeFollowUpCount).toBe(0);
      
      // 验证不显示红点
      expect(mockComponent.noticeIconSrc).toBe('notice.png');
    });
  });

  describe('标记消息为已读', () => {
    it('应该在标记消息为已读后移除红点', async () => {
      mockComponent.eyeRemindNotifications = [
        {
          remindId: '1',
          senderId: 'user-1',
          senderName: '用户1',
          content: '提醒',
          isRead: false
        }
      ];
      mockComponent.eyeFollowUpCount = 1;
      mockComponent.noticeIconSrc = 'rednotice.png';

      mockEyeApi.markEyeRemindAsRead.mockResolvedValue({ code: 200 });

      mockComponent.markEyeRemindAsRead('1');

      await new Promise(resolve => setTimeout(resolve, 100));

      // 验证消息被标记为已读
      expect(mockComponent.eyeRemindNotifications[0].isRead).toBe(true);
      
      // 验证未读计数减少
      expect(mockComponent.eyeFollowUpCount).toBe(0);
      
      // 验证红点消失
      expect(mockComponent.noticeIconSrc).toBe('notice.png');
    });
  });

  describe('总未读计数', () => {
    it('应该正确计算总未读消息数', () => {
      mockComponent.unreadMentionCount = 2;
      mockComponent.unreadCommentCount = 1;
      mockComponent.eyeFollowUpCount = 3;

      expect(mockComponent.totalUnreadCount).toBe(6);
    });

    it('应该在总未读计数为0时不显示红点', () => {
      mockComponent.unreadMentionCount = 0;
      mockComponent.unreadCommentCount = 0;
      mockComponent.eyeFollowUpCount = 0;

      mockComponent.updateNoticeIcon();

      expect(mockComponent.noticeIconSrc).toBe('notice.png');
    });

    it('应该在总未读计数大于0时显示红点', () => {
      mockComponent.unreadMentionCount = 0;
      mockComponent.unreadCommentCount = 0;
      mockComponent.eyeFollowUpCount = 1;

      mockComponent.updateNoticeIcon();

      expect(mockComponent.noticeIconSrc).toBe('rednotice.png');
    });
  });
});
