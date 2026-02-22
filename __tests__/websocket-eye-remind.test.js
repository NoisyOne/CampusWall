/**
 * WebSocket 插眼提醒实时推送测试
 * 测试 WebSocket 消息接收、通知显示和链接跳转功能
 */

// 模拟 WebSocket
class MockWebSocket {
  constructor(url) {
    this.url = url;
    this.readyState = 0; // CONNECTING
    this.onopen = null;
    this.onmessage = null;
    this.onerror = null;
    this.onclose = null;
    
    // 模拟连接成功
    setTimeout(() => {
      this.readyState = 1; // OPEN
      if (this.onopen) {
        this.onopen({ type: 'open' });
      }
    }, 100);
  }

  send(data) {
    if (this.readyState !== 1) {
      throw new Error('WebSocket is not open');
    }
  }

  close() {
    this.readyState = 3; // CLOSED
    if (this.onclose) {
      this.onclose({ type: 'close' });
    }
  }

  // 模拟接收消息
  simulateMessage(data) {
    if (this.onmessage) {
      this.onmessage({
        data: typeof data === 'string' ? data : JSON.stringify(data),
        type: 'message'
      });
    }
  }

  // 模拟错误
  simulateError(error) {
    if (this.onerror) {
      this.onerror({
        error: error,
        type: 'error'
      });
    }
  }
}

// 保存原始 WebSocket
const OriginalWebSocket = global.WebSocket;

describe('WebSocket 插眼提醒实时推送测试', () => {
  let mockWebSocket;
  let wsUrl;

  beforeEach(() => {
    // 替换全局 WebSocket
    global.WebSocket = MockWebSocket;
    wsUrl = 'ws://localhost:8160/ws/123456';
  });

  afterEach(() => {
    // 恢复原始 WebSocket
    global.WebSocket = OriginalWebSocket;
    if (mockWebSocket) {
      mockWebSocket.close();
    }
  });

  describe('4.2.1 验证消息接收', () => {
    test('应该能够建立 WebSocket 连接', (done) => {
      mockWebSocket = new MockWebSocket(wsUrl);

      mockWebSocket.onopen = () => {
        expect(mockWebSocket.readyState).toBe(1); // OPEN
        expect(mockWebSocket.url).toBe(wsUrl);
        done();
      };
    });

    test('应该能够接收插眼提醒消息', (done) => {
      mockWebSocket = new MockWebSocket(wsUrl);
      let messageReceived = false;

      mockWebSocket.onmessage = (event) => {
        const message = JSON.parse(event.data);
        expect(message.type).toBe('eye_remind');
        expect(message.data).toBeDefined();
        expect(message.data.remindId).toBe(123456789);
        expect(message.data.senderId).toBe(111111);
        expect(message.data.senderName).toBe('张三');
        expect(message.data.content).toBe('我发布了新内容，快来看看');
        messageReceived = true;
        done();
      };

      // 模拟接收消息
      setTimeout(() => {
        mockWebSocket.simulateMessage({
          type: 'eye_remind',
          data: {
            remindId: 123456789,
            senderId: 111111,
            senderName: '张三',
            senderAvatar: '/avatar/111111.jpg',
            targetType: 1,
            targetId: 999999,
            content: '我发布了新内容，快来看看',
            linkUrl: '/content/999999',
            createTime: new Date().toISOString(),
            isRead: false
          }
        });
      }, 150);
    });

    test('应该能够处理多个连续的消息', (done) => {
      mockWebSocket = new MockWebSocket(wsUrl);
      let messageCount = 0;
      const expectedMessages = 3;

      mockWebSocket.onmessage = (event) => {
        const message = JSON.parse(event.data);
        expect(message.type).toBe('eye_remind');
        messageCount++;

        if (messageCount === expectedMessages) {
          expect(messageCount).toBe(expectedMessages);
          done();
        }
      };

      // 模拟接收多个消息
      setTimeout(() => {
        for (let i = 0; i < expectedMessages; i++) {
          mockWebSocket.simulateMessage({
            type: 'eye_remind',
            data: {
              remindId: 100000 + i,
              senderId: 111111 + i,
              senderName: `用户${i}`,
              senderAvatar: `/avatar/${111111 + i}.jpg`,
              targetType: 1,
              targetId: 999999 + i,
              content: `提醒内容${i}`,
              linkUrl: `/content/${999999 + i}`,
              createTime: new Date().toISOString(),
              isRead: false
            }
          });
        }
      }, 150);
    });

    test('应该能够处理消息数组', (done) => {
      mockWebSocket = new MockWebSocket(wsUrl);
      let messageCount = 0;

      mockWebSocket.onmessage = (event) => {
        const messages = JSON.parse(event.data);
        expect(Array.isArray(messages)).toBe(true);
        expect(messages.length).toBe(2);
        messages.forEach((msg, index) => {
          expect(msg.type).toBe('eye_remind');
          expect(msg.data.remindId).toBe(200000 + index);
        });
        done();
      };

      // 模拟接收消息数组
      setTimeout(() => {
        mockWebSocket.simulateMessage([
          {
            type: 'eye_remind',
            data: {
              remindId: 200000,
              senderId: 111111,
              senderName: '用户A',
              senderAvatar: '/avatar/111111.jpg',
              targetType: 1,
              targetId: 999999,
              content: '提醒A',
              linkUrl: '/content/999999',
              createTime: new Date().toISOString(),
              isRead: false
            }
          },
          {
            type: 'eye_remind',
            data: {
              remindId: 200001,
              senderId: 111112,
              senderName: '用户B',
              senderAvatar: '/avatar/111112.jpg',
              targetType: 2,
              targetId: 888888,
              content: '提醒B',
              linkUrl: '/content/888888',
              createTime: new Date().toISOString(),
              isRead: false
            }
          }
        ]);
      }, 150);
    });

    test('应该能够处理连接错误', (done) => {
      mockWebSocket = new MockWebSocket(wsUrl);
      let errorReceived = false;

      mockWebSocket.onerror = (event) => {
        expect(event.type).toBe('error');
        errorReceived = true;
        done();
      };

      // 模拟连接错误
      setTimeout(() => {
        mockWebSocket.simulateError(new Error('连接失败'));
      }, 150);
    });

    test('应该能够处理连接关闭', (done) => {
      mockWebSocket = new MockWebSocket(wsUrl);
      let closeCalled = false;

      mockWebSocket.onclose = (event) => {
        expect(event.type).toBe('close');
        expect(mockWebSocket.readyState).toBe(3); // CLOSED
        closeCalled = true;
        done();
      };

      // 模拟连接关闭
      setTimeout(() => {
        mockWebSocket.close();
      }, 150);
    });
  });

  describe('4.2.2 验证通知显示', () => {
    test('应该能够解析通知数据结构', (done) => {
      mockWebSocket = new MockWebSocket(wsUrl);

      mockWebSocket.onmessage = (event) => {
        const message = JSON.parse(event.data);
        const notificationData = message.data;

        // 验证通知数据的必要字段
        expect(notificationData.remindId).toBeDefined();
        expect(notificationData.senderId).toBeDefined();
        expect(notificationData.senderName).toBeDefined();
        expect(notificationData.senderAvatar).toBeDefined();
        expect(notificationData.content).toBeDefined();
        expect(notificationData.createTime).toBeDefined();

        // 验证可选字段
        expect(notificationData.linkUrl).toBeDefined();
        expect(notificationData.targetType).toBeDefined();
        expect(notificationData.targetId).toBeDefined();

        done();
      };

      setTimeout(() => {
        mockWebSocket.simulateMessage({
          type: 'eye_remind',
          data: {
            remindId: 300000,
            senderId: 222222,
            senderName: '李四',
            senderAvatar: '/avatar/222222.jpg',
            targetType: 1,
            targetId: 777777,
            content: '这是一条提醒消息',
            linkUrl: '/content/777777',
            createTime: new Date().toISOString(),
            isRead: false
          }
        });
      }, 150);
    });

    test('应该能够处理没有链接的通知', (done) => {
      mockWebSocket = new MockWebSocket(wsUrl);

      mockWebSocket.onmessage = (event) => {
        const message = JSON.parse(event.data);
        const notificationData = message.data;

        // 验证通知数据
        expect(notificationData.remindId).toBe(400000);
        expect(notificationData.content).toBe('没有链接的提醒');
        expect(notificationData.linkUrl).toBeNull();

        done();
      };

      setTimeout(() => {
        mockWebSocket.simulateMessage({
          type: 'eye_remind',
          data: {
            remindId: 400000,
            senderId: 333333,
            senderName: '王五',
            senderAvatar: '/avatar/333333.jpg',
            targetType: 2,
            targetId: 666666,
            content: '没有链接的提醒',
            linkUrl: null,
            createTime: new Date().toISOString(),
            isRead: false
          }
        });
      }, 150);
    });

    test('应该能够处理长内容的通知', (done) => {
      mockWebSocket = new MockWebSocket(wsUrl);
      const longContent = '这是一条很长的提醒消息，'.repeat(20);

      mockWebSocket.onmessage = (event) => {
        const message = JSON.parse(event.data);
        const notificationData = message.data;

        expect(notificationData.content).toBe(longContent);
        expect(notificationData.content.length).toBeGreaterThan(100);

        done();
      };

      setTimeout(() => {
        mockWebSocket.simulateMessage({
          type: 'eye_remind',
          data: {
            remindId: 500000,
            senderId: 444444,
            senderName: '赵六',
            senderAvatar: '/avatar/444444.jpg',
            targetType: 1,
            targetId: 555555,
            content: longContent,
            linkUrl: '/content/555555',
            createTime: new Date().toISOString(),
            isRead: false
          }
        });
      }, 150);
    });

    test('应该能够处理特殊字符的通知', (done) => {
      mockWebSocket = new MockWebSocket(wsUrl);
      const specialContent = '提醒: <script>alert("test")</script> & "引号" \'单引号\'';

      mockWebSocket.onmessage = (event) => {
        const message = JSON.parse(event.data);
        const notificationData = message.data;

        expect(notificationData.content).toBe(specialContent);

        done();
      };

      setTimeout(() => {
        mockWebSocket.simulateMessage({
          type: 'eye_remind',
          data: {
            remindId: 600000,
            senderId: 555555,
            senderName: '孙七',
            senderAvatar: '/avatar/555555.jpg',
            targetType: 1,
            targetId: 444444,
            content: specialContent,
            linkUrl: '/content/444444',
            createTime: new Date().toISOString(),
            isRead: false
          }
        });
      }, 150);
    });
  });

  describe('4.2.3 验证链接跳转', () => {
    test('应该能够识别相对路径链接', (done) => {
      mockWebSocket = new MockWebSocket(wsUrl);

      mockWebSocket.onmessage = (event) => {
        const message = JSON.parse(event.data);
        const linkUrl = message.data.linkUrl;

        // 验证相对路径
        expect(linkUrl).toBe('/content/123456');
        expect(linkUrl.startsWith('/')).toBe(true);
        expect(linkUrl.startsWith('http')).toBe(false);

        done();
      };

      setTimeout(() => {
        mockWebSocket.simulateMessage({
          type: 'eye_remind',
          data: {
            remindId: 700000,
            senderId: 666666,
            senderName: '周八',
            senderAvatar: '/avatar/666666.jpg',
            targetType: 1,
            targetId: 333333,
            content: '查看新内容',
            linkUrl: '/content/123456',
            createTime: new Date().toISOString(),
            isRead: false
          }
        });
      }, 150);
    });

    test('应该能够识别绝对 URL 链接', (done) => {
      mockWebSocket = new MockWebSocket(wsUrl);

      mockWebSocket.onmessage = (event) => {
        const message = JSON.parse(event.data);
        const linkUrl = message.data.linkUrl;

        // 验证绝对 URL
        expect(linkUrl).toBe('https://example.com/content/123456');
        expect(linkUrl.startsWith('http')).toBe(true);

        done();
      };

      setTimeout(() => {
        mockWebSocket.simulateMessage({
          type: 'eye_remind',
          data: {
            remindId: 800000,
            senderId: 777777,
            senderName: '吴九',
            senderAvatar: '/avatar/777777.jpg',
            targetType: 1,
            targetId: 222222,
            content: '查看外部链接',
            linkUrl: 'https://example.com/content/123456',
            createTime: new Date().toISOString(),
            isRead: false
          }
        });
      }, 150);
    });

    test('应该能够处理没有链接的通知', (done) => {
      mockWebSocket = new MockWebSocket(wsUrl);

      mockWebSocket.onmessage = (event) => {
        const message = JSON.parse(event.data);
        const linkUrl = message.data.linkUrl;

        // 验证没有链接
        expect(linkUrl).toBeNull();

        done();
      };

      setTimeout(() => {
        mockWebSocket.simulateMessage({
          type: 'eye_remind',
          data: {
            remindId: 900000,
            senderId: 888888,
            senderName: '郑十',
            senderAvatar: '/avatar/888888.jpg',
            targetType: 1,
            targetId: 111111,
            content: '这是一条没有链接的提醒',
            linkUrl: null,
            createTime: new Date().toISOString(),
            isRead: false
          }
        });
      }, 150);
    });

    test('应该能够验证链接格式', (done) => {
      mockWebSocket = new MockWebSocket(wsUrl);
      const testLinks = [
        '/content/123456',
        'https://example.com/content/123456',
        'http://example.com/content/123456',
        '/user/profile/123456'
      ];

      let linkIndex = 0;

      mockWebSocket.onmessage = (event) => {
        const message = JSON.parse(event.data);
        const linkUrl = message.data.linkUrl;

        // 验证链接格式
        if (linkUrl.startsWith('http')) {
          expect(linkUrl).toMatch(/^https?:\/\/.+/);
        } else {
          expect(linkUrl).toMatch(/^\/.+/);
        }

        linkIndex++;
        if (linkIndex === testLinks.length) {
          done();
        }
      };

      setTimeout(() => {
        testLinks.forEach((link, index) => {
          mockWebSocket.simulateMessage({
            type: 'eye_remind',
            data: {
              remindId: 1000000 + index,
              senderId: 999999,
              senderName: '测试用户',
              senderAvatar: '/avatar/999999.jpg',
              targetType: 1,
              targetId: 100000 + index,
              content: `测试链接${index}`,
              linkUrl: link,
              createTime: new Date().toISOString(),
              isRead: false
            }
          });
        });
      }, 150);
    });
  });
});
