/**
 * Jest 配置文件
 * 用于配置插眼提醒功能的 WebSocket 实时推送测试
 */

module.exports = {
  // 测试环境
  testEnvironment: 'node',

  // 测试文件匹配模式
  testMatch: [
    '**/__tests__/**/*.test.js',
    '**/?(*.)+(spec|test).js'
  ],

  // 模块路径别名
  moduleNameMapper: {
    '^@/(.*)$': '<rootDir>/$1'
  },

  // 收集覆盖率的文件
  collectCoverageFrom: [
    'layouts/**/*.vue',
    'components/**/*.vue',
    'api/**/*.js',
    '!**/*.config.js',
    '!**/node_modules/**'
  ],

  // 覆盖率阈值
  coverageThreshold: {
    global: {
      branches: 50,
      functions: 50,
      lines: 50,
      statements: 50
    }
  },

  // 转换器配置
  transform: {
    '^.+\\.js$': 'babel-jest',
    '^.+\\.vue$': 'vue-jest'
  },

  // 模块文件扩展名
  moduleFileExtensions: [
    'js',
    'json',
    'vue'
  ],

  // 测试超时时间（毫秒）
  testTimeout: 10000,

  // 详细输出
  verbose: true,

  // 显示覆盖率摘要
  collectCoverage: false,

  // 覆盖率报告格式
  coverageReporters: [
    'text',
    'text-summary',
    'html',
    'lcov'
  ],

  // 覆盖率报告输出目录
  coverageDirectory: 'coverage',

  // 忽略的文件
  testPathIgnorePatterns: [
    '/node_modules/',
    '/.nuxt/'
  ],

  // 设置文件
  setupFilesAfterEnv: [],

  // 全局变量
  globals: {
    'ts-jest': {
      tsconfig: {
        jsx: 'react'
      }
    }
  }
};
