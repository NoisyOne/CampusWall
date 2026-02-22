const env = require('./env')
// eslint-disable-next-line nuxt/no-cjs-in-config
const path = require('path')


module.exports = {

  // 多环境配置
  env: {
    NUXT_ENV: env[process.env.NODE_ENV]
  },

  // Target: https://go.nuxtjs.dev/config-target
  // target: 'static',

  // Global page headers: https://go.nuxtjs.dev/config-head
  head: {
    title: '校园信息墙',
    htmlAttrs: {
      lang: 'zh-CN'
    },
    meta: [
      { charset: 'utf-8' },
      { name: 'viewport', content: 'width=device-width, initial-scale=1' },
      { hid: 'description', name: 'description', content: '' },
      { name: 'format-detection', content: 'telephone=no' }
    ],
    link: [
      { rel: 'icon', type: 'image/x-icon', href: '/favicon.ico' }
    ]
  },

  // Global CSS: https://go.nuxtjs.dev/config-css
  css: [
    'element-ui/lib/theme-chalk/index.css',
    '@/assets/style/wooui.css',
    // {src:'@/assets/style/campus.css'}
  ],

  // Plugins to run before rendering page: https://go.nuxtjs.dev/config-plugins
  plugins: [
    '@/plugins/element-ui',
    '@/plugins/icons',
    '@/plugins/method',
    '@/plugins/global-variable',
    { src: '@/plugins/vue-cropper', ssr: false }
  ],

  // Auto import components: https://go.nuxtjs.dev/config-components
  components: true,

  // Modules for dev and build (recommended): https://go.nuxtjs.dev/config-modules
  buildModules: [
  ],

  // Modules: https://go.nuxtjs.dev/config-modules
  modules: [
  ],

  // Build Configuration: https://go.nuxtjs.dev/config-build
  build: {
    extend(config, ctx) {
      // ...
      const svgRule = config.module.rules.find(rule => rule.test.test('.svg'))
      svgRule.exclude = [path.resolve(__dirname, 'assets/icons/svg')]
      // Includes /icons/svg for svg-sprite-loader
      config.module.rules.push({
        test: /\.svg$/,
        include: [path.resolve(__dirname, 'assets/icons/svg')],
        loader: 'svg-sprite-loader',
        options: {
          symbolId: 'icon-[name]'
        }
      })
    }

  },
  // 2. 配置代理规则
  proxy: {
    // 匹配 /profile/avatar 开头的请求，转发到后端 8160 端口
    '/profile/avatar': {
      target: 'http://localhost:8160', // 你的后端地址
      changeOrigin: true, // 开启跨域
      pathRewrite: {
        // 如果后端接口没有 /profile/avatar 前缀，就留空；如果有，按需调整
        '^/profile/avatar': '/profile/avatar'
      }
    },
  }
}
