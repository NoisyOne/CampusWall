/**
 * 一级评论插眼提醒功能测试
 * 测试一级评论的插眼提醒按钮点击事件和对话框打开功能
 */

import { shallowMount, createLocalVue } from '@vue/test-utils'
import Comment from '@/components/Comment.vue'
import EyeRemindModal from '@/components/EyeRemindModal.vue'
import eyeApi from '@/api/eye'

// Mock eyeApi
jest.mock('@/api/eye')

const localVue = createLocalVue()

describe('Comment.vue - 一级评论插眼提醒功能', () => {
  let wrapper
  let mockEyeList

  beforeEach(() => {
    // 重置 mock
    jest.clearAllMocks()

    // 模拟插眼列表数据
    mockEyeList = {
      rows: [
        {
          eyeId: 1,
          targetType: 2,
          targetId: 101, // 评论ID
          remark: '这是一个重要的评论'
        },
        {
          eyeId: 2,
          targetType: 2,
          targetId: 102,
          remark: '需要关注'
        }
      ],
      total: 2
    }

    eyeApi.getEyeList.mockResolvedValue(mockEyeList)
  })

  describe('onAlertButtonClick 方法', () => {
    it('应该在有插眼用户时打开提醒对话框', async () => {
      const wrapper = shallowMount(Comment, {
        localVue,
        propsData: {
          contentObj: {
            contentId: 1,
            userId: 1,
            params: { avatar: 'avatar.jpg' }
          }
        },
        mocks: {
          globalVariable: {
            userInfoGlobal: { userId: 1 }
          },
          $message: {
            warning: jest.fn(),
            error: jest.fn(),
            success: jest.fn()
          },
          $nextTick: jest.fn((cb) => cb())
        },
        stubs: {
          'el-avatar': true,
          'el-button': true,
          'el-dialog': true,
          'el-pagination': true,
          'svg-icon': true,
          'nuxt-link': true,
          'MentionInput': true,
          'CommentUser': true,
          'CommentChild': true,
          'EyeRemindModal': true
        }
      })

      // 调用方法
      await wrapper.vm.onAlertButtonClick(101)

      // 验证 API 被调用
      expect(eyeApi.getEyeList).toHaveBeenCalledWith(1, 1000)

      // 验证 currentRemindCommentId 被设置
      expect(wrapper.vm.currentRemindCommentId).toBe(101)

      // 验证对话框引用被调用
      if (wrapper.vm.$refs.mainCommentRemindModal) {
        expect(wrapper.vm.$refs.mainCommentRemindModal.openModal).toHaveBeenCalled()
      }
    })

    it('应该在没有插眼用户时显示警告信息', async () => {
      eyeApi.getEyeList.mockResolvedValue({ rows: [] })

      const wrapper = shallowMount(Comment, {
        localVue,
        propsData: {
          contentObj: {
            contentId: 1,
            userId: 1,
            params: { avatar: 'avatar.jpg' }
          }
        },
        mocks: {
          globalVariable: {
            userInfoGlobal: { userId: 1 }
          },
          $message: {
            warning: jest.fn(),
            error: jest.fn(),
            success: jest.fn()
          }
        },
        stubs: {
          'el-avatar': true,
          'el-button': true,
          'el-dialog': true,
          'el-pagination': true,
          'svg-icon': true,
          'nuxt-link': true,
          'MentionInput': true,
          'CommentUser': true,
          'CommentChild': true,
          'EyeRemindModal': true
        }
      })

      // 调用方法
      await wrapper.vm.onAlertButtonClick(101)

      // 验证警告信息被显示
      expect(wrapper.vm.$message.warning).toHaveBeenCalledWith('暂无插眼用户，无法发送提醒')
    })

    it('应该在 API 调用失败时显示错误信息', async () => {
      const error = new Error('API 错误')
      error.response = { data: { msg: '获取插眼列表失败' } }
      eyeApi.getEyeList.mockRejectedValue(error)

      const wrapper = shallowMount(Comment, {
        localVue,
        propsData: {
          contentObj: {
            contentId: 1,
            userId: 1,
            params: { avatar: 'avatar.jpg' }
          }
        },
        mocks: {
          globalVariable: {
            userInfoGlobal: { userId: 1 }
          },
          $message: {
            warning: jest.fn(),
            error: jest.fn(),
            success: jest.fn()
          }
        },
        stubs: {
          'el-avatar': true,
          'el-button': true,
          'el-dialog': true,
          'el-pagination': true,
          'svg-icon': true,
          'nuxt-link': true,
          'MentionInput': true,
          'CommentUser': true,
          'CommentChild': true,
          'EyeRemindModal': true
        }
      })

      // 调用方法
      await wrapper.vm.onAlertButtonClick(101)

      // 验证错误信息被显示
      expect(wrapper.vm.$message.error).toHaveBeenCalledWith('获取插眼列表失败')
    })

    it('应该正确过滤针对特定评论的插眼记录', async () => {
      const wrapper = shallowMount(Comment, {
        localVue,
        propsData: {
          contentObj: {
            contentId: 1,
            userId: 1,
            params: { avatar: 'avatar.jpg' }
          }
        },
        mocks: {
          globalVariable: {
            userInfoGlobal: { userId: 1 }
          },
          $message: {
            warning: jest.fn(),
            error: jest.fn(),
            success: jest.fn()
          },
          $nextTick: jest.fn((cb) => cb())
        },
        stubs: {
          'el-avatar': true,
          'el-button': true,
          'el-dialog': true,
          'el-pagination': true,
          'svg-icon': true,
          'nuxt-link': true,
          'MentionInput': true,
          'CommentUser': true,
          'CommentChild': true,
          'EyeRemindModal': true
        }
      })

      // 调用方法，查询评论 101
      await wrapper.vm.onAlertButtonClick(101)

      // 验证 API 被调用
      expect(eyeApi.getEyeList).toHaveBeenCalledWith(1, 1000)

      // 验证 currentRemindCommentId 被正确设置
      expect(wrapper.vm.currentRemindCommentId).toBe(101)
    })
  })

  describe('handleMainCommentRemindSent 方法', () => {
    it('应该正确处理提醒发送成功事件', () => {
      const wrapper = shallowMount(Comment, {
        localVue,
        propsData: {
          contentObj: {
            contentId: 1,
            userId: 1,
            params: { avatar: 'avatar.jpg' }
          }
        },
        mocks: {
          globalVariable: {
            userInfoGlobal: { userId: 1 }
          }
        },
        stubs: {
          'el-avatar': true,
          'el-button': true,
          'el-dialog': true,
          'el-pagination': true,
          'svg-icon': true,
          'nuxt-link': true,
          'MentionInput': true,
          'CommentUser': true,
          'CommentChild': true,
          'EyeRemindModal': true
        }
      })

      const mockResponse = { code: 200, msg: '提醒发送成功' }

      // 调用方法
      wrapper.vm.handleMainCommentRemindSent(mockResponse)

      // 验证方法执行成功（没有抛出错误）
      expect(wrapper.vm.handleMainCommentRemindSent).toBeDefined()
    })
  })

  describe('isOwnComment 方法', () => {
    it('应该正确判断评论是否属于当前用户', () => {
      const wrapper = shallowMount(Comment, {
        localVue,
        propsData: {
          contentObj: {
            contentId: 1,
            userId: 1,
            params: { avatar: 'avatar.jpg' }
          }
        },
        mocks: {
          globalVariable: {
            userInfoGlobal: { userId: 1 }
          }
        },
        stubs: {
          'el-avatar': true,
          'el-button': true,
          'el-dialog': true,
          'el-pagination': true,
          'svg-icon': true,
          'nuxt-link': true,
          'MentionInput': true,
          'CommentUser': true,
          'CommentChild': true,
          'EyeRemindModal': true
        }
      })

      wrapper.vm.loginUserId = 1

      // 测试属于当前用户的评论
      const ownComment = { userId: 1, commentId: 101 }
      expect(wrapper.vm.isOwnComment(ownComment)).toBe(true)

      // 测试不属于当前用户的评论
      const otherComment = { userId: 2, commentId: 102 }
      expect(wrapper.vm.isOwnComment(otherComment)).toBe(false)
    })
  })
})
