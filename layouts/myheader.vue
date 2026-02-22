<template>
  <div class="header-container">
    <div class="wrapper">
      <!-- logo -->
      <el-row type="flex" align="middle">
        <el-col :xs="4" :sm="6">
          <div style="text-align: right;margin-right:80px;">
            <router-link :to="{ name: 'index' }">
              <svg
                t="1638268177277"
                class="icon"
                viewBox="0 0 1024 1024"
                version="1.1"
                xmlns="http://www.w3.org/2000/svg"
                p-id="4526"
                width="35"
                height="35"
              >
                <path
                  d="M155.101867 553.233067a17.066667 17.066667 0 1 1-29.0816-17.885867l221.866666-360.5504a17.066667 17.066667 0 0 1 29.0816 17.885867l-221.866666 360.5504z"
                  p-id="4527"
                  data-spm-anchor-id="a313x.7781069.0.i11"
                  class="selected"
                  fill="#8a8a8a"
                ></path>
                <path
                  d="M288.221867 836.164267a17.066667 17.066667 0 1 1-34.133334 0V335.189333a17.066667 17.066667 0 0 1 34.133334 0v500.974934zM824.661333 287.6416a17.066667 17.066667 0 0 1 0 34.133333H374.784a17.066667 17.066667 0 0 1 0-34.133333h449.877333zM759.978667 401.373867a17.066667 17.066667 0 0 1 0 34.133333H443.733333a17.066667 17.066667 0 1 1 0-34.133333h316.245334zM759.978667 512.512a17.066667 17.066667 0 0 1 0 34.133333H443.733333a17.066667 17.066667 0 1 1 0-34.133333h316.245334zM618.222933 245.691733a17.066667 17.066667 0 1 1-32.768 9.557334l-23.176533-79.2576a17.066667 17.066667 0 1 1 32.768-9.557334l23.210667 79.2576zM506.538667 660.3776a79.36 79.36 0 0 0 0 158.72h190.600533a79.36 79.36 0 0 0 0-158.72H506.538667z m0-34.133333h190.600533a113.493333 113.493333 0 1 1 0 226.986666H506.538667a113.493333 113.493333 0 1 1 0-226.986666z"
                  p-id="4528"
                  data-spm-anchor-id="a313x.7781069.0.i10"
                  class="selected"
                  fill="#8a8a8a"
                ></path>
                <path
                  d="M512 1015.9104C233.710933 1015.9104 8.0896 790.289067 8.0896 512 8.0896 233.710933 233.710933 8.0896 512 8.0896c278.289067 0 503.9104 225.621333 503.9104 503.9104 0 278.289067-225.621333 503.9104-503.9104 503.9104z m0-34.133333c259.447467 0 469.777067-210.3296 469.777067-469.777067S771.413333 42.222933 512 42.222933 42.222933 252.586667 42.222933 512 252.586667 981.777067 512 981.777067z"
                  p-id="4529"
                  data-spm-anchor-id="a313x.7781069.0.i9"
                  class=""
                  fill="#707070"
                ></path>
              </svg>
            </router-link>
          </div>
        </el-col>

        <el-col :xs="15" :sm="13">
          <div style="display: inline-block; text-align: center;margin-left: -50px;">
            <img height="46" src="~assets/images/bt.png" />
          </div>
        </el-col>

        <!-- 添加搜索框的列 -->
        <el-col :xs="5" :sm="5">
          <div v-if="userName !== ''" style="text-align: left; display: flex; align-items: center; justify-content: flex-end;">
            <!-- 搜索框 -->
            <div style="margin-right: 100px;">
              <el-input
                v-model="searchKeyword"
                placeholder="请输入搜索内容"
                size="small"
                style="width: 220px; padding-left: 10px;position: relative"
                @keyup.enter.native="search"><!-- 绑定回车按钮 -->
                <el-button slot="suffix" icon="el-icon-search" @click="search" class="search-button"></el-button>
              </el-input>
            </div>
          </div>
        </el-col>

        <el-col :xs="5" :sm="5">
          <div v-if="userName !== ''" style="text-align: center;margin-right: 150px">
            <el-button type="primary" size="small" @click="publish">发布</el-button>
          </div>
        </el-col>

        <el-col :xs="5" :sm="5">
  <div v-if="userName !== ''" style="text-align: center; margin-right: 150px;">
    <div class="notice-container" @click="toggleNoticePanel">
      <img
        :src="noticeIconSrc"
        class="notice-btn"
        alt="消息通知"
      >
    </div>

    <!-- 通知面板 -->
    <div v-if="showNoticePanel" class="notice-panel">
      <div class="notice-header">
        <span>消息通知</span>
        <el-button
          type="text"
          size="mini"
          @click="markAllAsRead"
          :disabled="totalUnreadCount === 0"
        >
          全部已读
        </el-button>
      </div>

      <!-- 消息分类标签 -->
      <div class="notice-tabs">
        <div
          class="notice-tab"
          :class="{ active: activeTab === 'mention' }"
          @click="switchTab('mention')"
        >
          <span>@消息</span>
          <span v-if="unreadMentionCount > 0" class="tab-badge">{{ unreadMentionCount }}</span>
        </div>
        <div
          class="notice-tab"
          :class="{ active: activeTab === 'comment' }"
          @click="switchTab('comment')"
        >
          <span>评论消息</span>
          <span v-if="unreadCommentCount > 0" class="tab-badge">{{ unreadCommentCount }}</span>
        </div>
        <div
          class="notice-tab"
          :class="{ active: activeTab === 'private' }"
          @click="switchTab('private')"
        >
          <span>插眼后续</span>
          <span v-if="eyeFollowUpCount > 0" class="tab-badge">{{ eyeFollowUpCount }}</span>
        </div>
      </div>

      <!-- @消息列表 -->
      <div v-if="activeTab === 'mention'" class="notice-list">
        <div
          v-for="notification in mentionNotifications"
          :key="notification.id"
          class="notice-item"
          :class="{ unread: !notification.isRead }"
          @click="handleMentionClick(notification)"
        >
          <div class="notice-avatar">
            <el-avatar :size="32" :src="handleCampusUrl(notification.senderAvatar)"></el-avatar>
          </div>
          <div class="notice-content">
            <div class="notice-text">
              <span class="sender-name">{{ notification.senderName }}</span>
              <span>在{{ notification.contentType === 'comment' ? '评论' : '发布' }}中@了你</span>
            </div>
            <div class="notice-preview">{{ notification.content }}</div>
            <div class="notice-time">{{ formatTime(notification.createTime) }}</div>
          </div>
          <div class="notice-status">
            <div v-if="!notification.isRead" class="unread-dot"></div>
          </div>
        </div>

        <div v-if="mentionNotifications.length === 0" class="notice-empty">
          暂无@消息
        </div>
      </div>

      <!-- 评论消息列表 -->
      <div v-if="activeTab === 'comment'" class="notice-list">
        <div
          v-for="notification in commentNotifications"
          :key="notification.remindId"
          class="notice-item"
          :class="{ unread: !notification.isRead }"
          @click="handleCommentNotificationClick(notification)"
        >
          <div class="notice-avatar">
            <el-avatar :size="32" :src="handleCampusUrl(notification.senderAvatar)"></el-avatar>
          </div>
          <div class="notice-content">
            <div class="notice-text">
              <span class="sender-name">{{ notification.senderName }}</span>
              <span>回复了你的评论</span>
            </div>
            <div class="notice-preview">{{ truncateText(notification.content, 50) }}</div>
            <div class="notice-time">{{ formatTime(notification.createTime) }}</div>
          </div>
          <div class="notice-status">
            <div v-if="!notification.isRead" class="unread-dot"></div>
          </div>
        </div>

        <div v-if="commentNotifications.length === 0" class="notice-empty">
          暂无评论消息
        </div>
      </div>

      <!-- 插眼后续消息列表 -->
      <div v-if="activeTab === 'private'" class="notice-list">
        <div
          v-for="notification in eyeRemindNotifications"
          :key="notification.remindId"
          class="notice-item"
          :class="{ unread: !notification.isRead }"
        >
          <div class="notice-avatar">
            <el-avatar :size="32" :src="handleCampusUrl(notification.senderAvatar)"></el-avatar>
          </div>
          <div class="notice-content" @click="handleEyeRemindClick(notification)">
            <div class="notice-text">
              <span class="sender-name">{{ notification.senderName }}</span>
              <span>发送了插眼后续提醒</span>
            </div>
            <div class="notice-preview">
              <div class="preview-content">{{ truncateText(notification.content, 50) }}</div>
              <div v-if="notification.linkUrl" class="preview-link">
                <a :href="notification.linkUrl" target="_blank" @click.stop>
                  {{ truncateText(notification.linkUrl, 50) }}
                </a>
              </div>
            </div>
            <div class="notice-time">{{ formatTime(notification.createTime) }}</div>
          </div>
          <div class="notice-status">
            <div v-if="!notification.isRead" class="unread-dot"></div>
          </div>
        </div>

        <div v-if="eyeRemindNotifications.length === 0" class="notice-empty">
          暂无插眼后续消息
        </div>
      </div>

      <!-- 插眼后续完整信息卡片 -->
      <!-- 已移除，改用 Message 组件显示 -->

      <div class="notice-footer">
        <el-button
          type="text"
          size="mini"
          @click="clearCurrentTabNotifications"
          :disabled="currentTabNotificationCount === 0"
        >
          清空{{ getCurrentTabName() }}
        </el-button>
      </div>
    </div>
  </div>
</el-col>

        <el-col :xs="5" :sm="5">
          <div style="font-weight: bold; text-align: left;">
            <router-link :to="{ name: 'userlogin' }">
              <div v-if="userName == '' && this.$route.path != '/userlogin'">
                <span class="sad">登录/注册</span>
              </div>
            </router-link>
            <el-dropdown
              v-if="userName != ''"
              style="margin-top: 0px; margin-left: 4px"
            >
              <span class="el-dropdown-link">
                <el-avatar
                  v-if="uImages != ''"
                  shape="circle"
                  :size="35"
                  :src="handleCampusUrl(uImages)"
                ></el-avatar>
                <i class="el-icon-caret-bottom" />
              </span>
              <el-dropdown-menu class="user-name-wrapper" slot="dropdown">
                <span @click="profile()">
                  <el-dropdown-item
                    command="/User/edit"
                    style="font-weight: bolder"
                  >
                    个人
                    <svg
                      t="1638274029049"
                      class="icon"
                      viewBox="0 0 1024 1024"
                      version="1.1"
                      xmlns="http://www.w3.org/2000/svg"
                      p-id="2368"
                      width="20"
                      height="20"
                    >
                      <path
                        d="M950.633412 155.602824H73.366588A73.456941 73.456941 0 0 0 0 228.969412v561.031529a73.441882 73.441882 0 0 0 73.366588 73.366588h877.266824A73.441882 73.441882 0 0 0 1024 790.000941V228.969412a73.456941 73.456941 0 0 0-73.366588-73.366588zM993.882353 790.000941a43.294118 43.294118 0 0 1-43.248941 43.248941H73.366588A43.294118 43.294118 0 0 1 30.117647 790.000941V228.969412a43.294118 43.294118 0 0 1 43.248941-43.248941h877.266824A43.294118 43.294118 0 0 1 993.882353 228.969412v561.031529z"
                        p-id="2369"
                        fill="#515151"
                      ></path>
                      <path
                        d="M150.362353 589.718588c34.063059 12.016941 83.215059 15.224471 106.902588 15.224471 25.825882 0 76.378353-4.186353 110.095059-15.841883 16.850824-6.460235 20.389647-17.468235 20.389647-25.569882 0-59.964235-41.140706-110.366118-96.632471-124.822588 23.552-11.956706 39.875765-36.156235 39.875765-64.316235 0-39.905882-32.466824-72.387765-72.387765-72.387765s-72.387765 32.466824-72.387764 72.387765c0 28.16 16.338824 52.359529 39.875764 64.316235-55.491765 14.471529-96.632471 64.858353-96.63247 124.822588 0.030118 16.353882 11.670588 21.865412 20.901647 26.187294z m50.928941-215.326117c0-31.608471 25.720471-57.328941 57.328941-57.328942s57.328941 25.720471 57.328941 57.328942-25.720471 57.328941-57.328941 57.328941-57.328941-25.735529-57.328941-57.328941z m57.328941 75.068235c62.900706 0 114.070588 51.169882 114.070589 114.070588 0 3.659294-1.28 7.890824-10.480942 11.429647-31.503059 10.872471-81.091765 14.923294-104.944941 14.923294-22.723765 0-69.737412-3.026824-101.180235-14.08-9.712941-4.592941-11.550118-6.550588-11.550118-12.272941 0.015059-62.900706 51.184941-114.070588 114.085647-114.070588zM451.764706 328.779294c0 4.141176 6.776471 7.529412 15.058823 7.529412h391.529412c8.282353 0 15.058824-3.388235 15.058824-7.529412s-6.776471-7.529412-15.058824-7.529412H466.823529c-8.282353 0-15.058824 3.388235-15.058823 7.529412zM451.764706 449.249882c0 4.141176 6.776471 7.529412 15.058823 7.529412h391.529412c8.282353 0 15.058824-3.388235 15.058824-7.529412s-6.776471-7.529412-15.058824-7.529411H466.823529c-8.282353 0-15.058824 3.388235-15.058823 7.529411zM451.764706 569.720471c0 4.141176 6.776471 7.529412 15.058823 7.529411h391.529412c8.282353 0 15.058824-3.388235 15.058824-7.529411s-6.776471-7.529412-15.058824-7.529412H466.823529c-8.282353 0-15.058824 3.388235-15.058823 7.529412zM135.529412 690.191059c0 4.141176 6.776471 7.529412 15.058823 7.529412h707.764706c8.282353 0 15.058824-3.388235 15.058824-7.529412s-6.776471-7.529412-15.058824-7.529412H150.588235c-8.282353 0-15.058824 3.388235-15.058823 7.529412z"
                        p-id="2370"
                        fill="#1296db"
                        data-spm-anchor-id="a313x.7781069.0.i0"
                        class=""
                      ></path>
                    </svg> </el-dropdown-item
                  ></span>
                <span @click="goHome()">
                  <el-dropdown-item
                    command="/User/edit"
                    style="font-weight: bolder"
                  >
                    主页
                    <svg-icon
                      icon-class="space"
                      width="20"
                      height="20"
                    /> </el-dropdown-item
                  ></span>
                <span @click="routingmanagement()">
                  <el-dropdown-item
                    command="/user/management"
                    style="font-weight: bolder"
                  >管理
                    <svg
                      t="1638267182271"
                      class="icon"
                      viewBox="0 0 1024 1024"
                      version="1.1"
                      xmlns="http://www.w3.org/2000/svg"
                      p-id="9319"
                      data-spm-anchor-id="a313x.7781069.0.i31"
                      width="20"
                      height="20"
                    >
                      <path
                        d="M511.3 860.7c-2 0-3.9-0.4-5.9-1.2-1-0.4-104.6-44.1-165.5-44.1-31.7 0-55.8 6.2-79.1 12.2-22.6 5.8-45.9 11.8-74.6 11.8-28.9 0-51.5-15.9-63.8-44.8-8.6-20.2-9.4-40.2-9.4-41V283.8c0-33.1 10.2-59.9 30.3-79.7 28.4-28 75.3-41.1 143.2-40.1h83.1c51.1 0 86.4 8.4 111 26.3 29 21.1 43.1 54.9 43.1 103.5V604c0 8.3-6.7 15-15 15s-15-6.7-15-15V293.8c0-72.8-33.6-99.8-124.1-99.8h-83.4c-58.7-0.9-99.7 9.7-121.8 31.5-14.4 14.1-21.4 33.2-21.4 58.3v468.9c0.2 4.3 3.6 56.7 43.2 56.7 24.9 0 45.4-5.3 67.2-10.9 25.1-6.5 51.1-13.1 86.6-13.1 67 0 172.7 44.6 177.2 46.5 7.6 3.2 11.2 12 7.9 19.7-2.4 5.6-7.9 9.1-13.8 9.1z"
                        p-id="9320"
                        data-spm-anchor-id="a313x.7781069.0.i35"
                        class=""
                        fill="#707070"
                      ></path>
                      <path
                        d="M508 860.7c-5.8 0-11.4-3.4-13.8-9.1-3.2-7.6 0.3-16.4 7.9-19.7 4.5-1.9 110.2-46.5 177.2-46.5 35.5 0 61.4 6.7 86.6 13.1 21.7 5.6 42.2 10.9 67.2 10.9 39.5 0 43-52.1 43.2-56.7V283.8c0-25.1-7-44.2-21.3-58.3-22.1-21.8-63.1-32.4-121.8-31.5h-83.4c-90.5 0-124.1 27.1-124.1 99.8V604c0 8.3-6.7 15-15 15s-15-6.7-15-15V293.8c0-48.6 14.1-82.5 43.1-103.5 24.7-17.9 59.9-26.3 111-26.3h83.1c67.9-1 114.7 12.1 143.2 40.1 20.1 19.8 30.3 46.6 30.3 79.7v469.7c0 0.8-0.8 20.8-9.4 41-12.3 28.9-35 44.8-63.8 44.8-28.7 0-52.1-6-74.6-11.8-23.3-6-47.4-12.2-79.1-12.2-60.9 0-164.4 43.7-165.5 44.1-2 0.9-4 1.3-6 1.3zM418 335H222c-8.3 0-15-6.7-15-15s6.7-15 15-15h196c8.3 0 15 6.7 15 15s-6.7 15-15 15zM418 463.1H222c-8.3 0-15-6.7-15-15s6.7-15 15-15h196c8.3 0 15 6.7 15 15s-6.7 15-15 15zM418 590.9H222c-8.3 0-15-6.7-15-15s6.7-15 15-15h196c8.3 0 15 6.7 15 15s-6.7 15-15 15z"
                        p-id="9321"
                        data-spm-anchor-id="a313x.7781069.0.i32"
                        class=""
                        fill="#515151"
                      ></path>
                      <path
                        d="M802.1 335h-196c-8.3 0-15-6.7-15-15s6.7-15 15-15h196c8.3 0 15 6.7 15 15s-6.7 15-15 15zM802.1 463.1h-196c-8.3 0-15-6.7-15-15s6.7-15 15-15h196c8.3 0 15 6.7 15 15s-6.7 15-15 15zM802.1 590.9h-196c-8.3 0-15-6.7-15-15s6.7-15 15-15h196c8.3 0 15 6.7 15 15s-6.7 15-15 15z"
                        p-id="9322"
                        data-spm-anchor-id="a313x.7781069.0.i33"
                        class=""
                        fill="#1afa29"
                      ></path>
                    </svg> </el-dropdown-item
                  ></span>
                <span @click="publish()">
                  <el-dropdown-item
                    command="/User/release"
                    style="font-weight: bolder"
                  >发布
                    <svg
                      t="1638265991107"
                      class="icon"
                      viewBox="0 0 1024 1024"
                      version="1.1"
                      xmlns="http://www.w3.org/2000/svg"
                      p-id="6358"
                      data-spm-anchor-id="a313x.7781069.0.i8"
                      width="15"
                      height="15"
                    >
                      <path
                        d="M92.734962 77.627741h782.658098v490.920693h77.626035V60.140557A60.138851 60.138851 0 0 0 892.453727 0.001706H75.674295A60.138851 60.138851 0 0 0 15.535444 60.140557v902.935801A60.138851 60.138851 0 0 0 75.674295 1023.641726h390.262757v-77.626035H92.734962z"
                        p-id="6359"
                        data-spm-anchor-id="a313x.7781069.0.i6"
                        class="selected"
                        fill="#8a8a8a"
                      ></path>
                      <path
                        d="M996.523796 727.212637L496.219736 537.412717a18.340217 18.340217 0 0 0-23.884933 22.178867l132.646685 451.254642a18.340217 18.340217 0 0 0 28.150101 9.809883l104.070069-73.360868 48.196384 42.651668a18.340217 18.340217 0 0 0 30.709201-12.368984l5.971233-100.657935a17.9137 17.9137 0 0 0-5.544717-14.07505l-235.437204-229.892488 281.927522 202.59542a18.340217 18.340217 0 0 0 20.899317 0l116.439052-78.052551a18.340217 18.340217 0 0 0-3.83865-30.282684zM204.908847 190.65466h550.206511v77.199518H204.908847zM204.908847 383.866714h262.307755v77.199518H204.908847z"
                        p-id="6360"
                        data-spm-anchor-id="a313x.7781069.0.i7"
                        class=""
                        fill="#90EDCD"
                      ></path>
                    </svg> </el-dropdown-item
                  ></span>
                <span @click="exit()">
                  <el-dropdown-item
                    command="/logout"
                    divided
                    style="font-weight: bolder"
                  >退出
                    <svg
                      t="1638276918283"
                      class="icon"
                      viewBox="0 0 1024 1024"
                      version="1.1"
                      xmlns="http://www.w3.org/2000/svg"
                      p-id="7990"
                      data-spm-anchor-id="a313x.7781069.0.i39"
                      width="20"
                      height="20"
                    >
                      <path
                        d="M966.829213 466.944L762.989213 290.24a61.76 61.76 0 0 0-40.896-15.168 60.096 60.096 0 0 0-61.504 58.88 57.92 57.92 0 0 0 20.352 43.84l85.376 74.048H395.821213a58.944 58.944 0 1 0 0 117.824h371.2l-85.376 74.048a57.6 57.6 0 0 0-20.352 43.712 60.16 60.16 0 0 0 61.12 59.008 62.592 62.592 0 0 0 40.896-15.168l203.84-176.704a57.6 57.6 0 0 0 0-87.744z"
                        fill="#dbdbdb"
                        p-id="7991"
                        data-spm-anchor-id="a313x.7781069.0.i40"
                        class="selected"
                      ></path>
                      <path
                        d="M420.589213 903.808H162.541213V117.76h258.176c35.584 0 64.576-26.368 64.576-58.88S456.429213 0 420.717213 0H97.965213C62.317213 0 33.389213 26.368 33.389213 58.88v903.872c0 32.512 28.864 58.88 64.576 58.88H420.589213c35.584 0 64.576-26.368 64.576-58.88s-28.864-58.944-64.576-58.944z"
                        fill="#8a8a8a"
                        p-id="7992"
                        data-spm-anchor-id="a313x.7781069.0.i36"
                        class=""
                      ></path></svg></el-dropdown-item
                  ></span>
              </el-dropdown-menu>
            </el-dropdown>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>
<script>
import cookie from "js-cookie";
import apiUserInfo from "@/api/userInfo";
import touristApi from "@/api/tourist";
import mentionApi from "@/api/mention";
import eyeApi from "@/api/eye";
import commentRemindApi from "@/api/commentRemind";
import { logout } from "@/api/login";
import { getToken, setToken, removeToken } from "@/utils/auth";
import { globalStore } from "@/store";
import {isString} from "@/utils/validate";

// import Vue from "vue";
export default {
  data() {
    return {
      nickName: "", // 用户登录显示的名称
      userName: "",
      userId:'',
      uImages: "",
      searchKeyword: "",
      isHover: false,
      showNoticePanel: false, // 控制通知面板的显示
      mentionNotifications: [], // 存储@通知列表
      unreadMentionCount: 0, // 未读@通知数量
      unreadCommentCount: 0, // 未读评论消息数量
      activeTab: 'mention', // 当前激活的通知类型
      noticeIconSrc: require("@/assets/images/notice.png"), // 通知图标源
      currentNotification: null, // 当前选中的通知
      // 实时消息相关
      wsConnection: null, // WebSocket连接
      isOnline: false, // 用户在线状态
      reconnectAttempts: 0, // 重连尝试次数
      maxReconnectAttempts: 5, // 最大重连次数
      pollTimer: null, // 轮询定时器
      // 插眼提醒通知相关
      eyeRemindNotifications: [], // 存储插眼提醒通知列表
      eyeFollowUpCount: 0, // 未读插眼提醒数量
      // 评论消息相关
      commentNotifications: [], // 存储评论消息列表
    };
  },
  computed: {
    // 计算总未读消息数量
    totalUnreadCount() {
      return this.unreadMentionCount + this.unreadCommentCount + this.eyeFollowUpCount;
    },
    // 计算当前标签页的通知数量
    currentTabNotificationCount() {
      switch (this.activeTab) {
        case 'mention':
          return this.mentionNotifications.length;
        case 'comment':
          return this.commentNotifications.length; // 返回评论消息数量
        case 'private':
          return this.eyeRemindNotifications.length;
        default:
          return 0;
      }
    }
  },
  //创建的时候自动调用
  created() {
    this.info();
    this.initMentionNotifications(); // 在组件创建时初始化@通知
  },
  mounted() {
    // 添加点击外部关闭通知面板的事件监听
    document.addEventListener('click', this.handleOutsideClick);
  },

  methods: {
    //获取用户信息
    info() {
      if (getToken() !== undefined) {
        apiUserInfo
          .getUserInfo()
          .then((response) => {
            this.userName = response.user.userName;
            this.nickName = response.user.nickName;
            this.uImages = response.user.avatar;
            this.userId = response.user.userId;
            // 设置全局用户信息
            this.globalVariable.userInfoGlobal = response.user;
            // 用户信息获取成功后，初始化在线状态和实时消息接收
            this.$nextTick(() => {
              this.initUserOnlineStatus();
            });
          })
          .catch((response) => {
            removeToken();
          });
      }
    },
    // 退出登录
    exit() {
      logout(this.ruleForm).then((response) => {
        removeToken();
      });
      window.location.reload();
    },
    // 跳转个人中心页面
    profile() {
      this.$router.push("/user/profile");
    },
    // 跳转management页面
    routingmanagement() {
      this.$router.push("/user/management");
    },
    //跳转个人主页页面
    goHome() {
      this.$router.push("/user/home");
    },
    // 跳转addContent页面
    publish() {
      this.$router.push("/user/publish");
    },
    //搜索功能
    search() {
      const keyword = this.searchKeyword.trim();
      if (!keyword) {
        this.$message.warning("请输入搜索关键词");
        return;
      }
      if(keyword.length<=1){
        this.$message.warning("关键词长度不能小于2！");
        return;
      }

      // 调用搜索接口
      touristApi.searchContent(keyword).then(response => {
        // 假设后端返回格式：{ rows: [...], total: ... }
        // rows中包含匹配的帖子数据，且已按关键词匹配度降序排列
        const searchResult = response.rows;

        // 跳转到搜索结果页
        this.$router.push({
          path: "/search/contentSearch",
          query: {
            keyword: keyword
          }
        });
      }).catch(error => {
        this.$message.error("搜索失败，请稍后重试");
        console.error("搜索接口错误：", error);
      });
    },
    // 切换通知面板显示状态
    toggleNoticePanel() {
      this.showNoticePanel = !this.showNoticePanel;
      if (this.showNoticePanel) {
        // 设置当前标签为@消息
        this.activeTab = 'mention';
        // 直接加载@消息列表
        this.fetchCurrentTabNotifications();
      }
    },
    // 初始化@通知
    initMentionNotifications() {
      // 从全局store获取@通知状态
      this.mentionNotifications = globalStore.mentionNotifications;
      this.unreadMentionCount = globalStore.unreadMentionCount;
      
      // 从后端获取最新的插眼提醒消息列表
      if (this.userId) {
        eyeApi.getEyeRemindList(this.userId).then(response => {
          let notificationList = [];
          if (response && Array.isArray(response)) {
            notificationList = response;
          } else if (response && response.data && Array.isArray(response.data)) {
            notificationList = response.data;
          } else if (response && response.rows && Array.isArray(response.rows)) {
            notificationList = response.rows;
          }
          
          // 初始化插眼提醒通知列表
          this.eyeRemindNotifications = notificationList;
          
          // 计算未读数量
          this.eyeFollowUpCount = notificationList.filter(n => !n.isRead).length;
          this.updateNoticeIcon();
        }).catch(error => {
          console.error('初始化插眼提醒未读计数失败：', error);
        });
      }
      
      this.updateNoticeIcon();
    },

    // 获取@通知列表
    fetchMentionNotifications() {
      // 调用后端API获取@通知
      mentionApi.getMentionNotifications(this.userId).then(response => {
        this.mentionNotifications = response.rows || [];
        this.unreadMentionCount = response.total || 0;
        this.updateNoticeIcon();

        // 同步到全局store
        globalStore.mentionNotifications = this.mentionNotifications;
        globalStore.unreadMentionCount = this.unreadMentionCount;
      }).catch(error => {
        console.error("获取@通知失败：", error);
        // 如果API失败，使用本地存储
        this.mentionNotifications = globalStore.mentionNotifications;
        this.unreadMentionCount = globalStore.unreadMentionCount;
        this.updateNoticeIcon();
      });
    },
    // 标记单个通知为已读
    markAsRead(notificationId) {
      // 先调用API标记为已读
      mentionApi.markNotificationAsRead(notificationId).then(response => {
        if (response && (response.code === 200 || response.status === 200)) {
          // 调用全局store的方法
          globalStore.markMentionAsRead(notificationId);

          // 更新当前组件的状态
          this.unreadMentionCount = globalStore.unreadMentionCount;

          // 更新通知列表，将对应通知标记为已读
          const notificationIndex = this.mentionNotifications.findIndex(n => n.id === notificationId);
          if (notificationIndex !== -1) {
            this.mentionNotifications[notificationIndex].isRead = true;
          }

          // 更新通知图标
          this.updateNoticeIcon();
        }
      }).catch(error => {
        console.error("标记通知为已读失败：", error);
        // 即使API调用失败，也更新本地状态
        globalStore.markMentionAsRead(notificationId);
        this.unreadMentionCount = globalStore.unreadMentionCount;
        this.updateNoticeIcon();
      });
    },

    // 标记所有@通知为已读
    markAllAsRead() {
      const userId = this.userId;
      let apiCall;

      // 根据当前激活的标签页选择对应的API
      if (this.activeTab === 'mention') {
        apiCall = mentionApi.markAllNotificationsAsRead;
      } else if (this.activeTab === 'comment') {
        apiCall = commentRemindApi.markAllCommentRemindsAsRead;
      } else if (this.activeTab === 'private') {
        apiCall = eyeApi.markAllEyeRemindsAsRead;
      } else {
        return;
      }

      // 调用API标记所有为已读
      apiCall(userId).then(response => {
        if (response && (response.code === 200 || response.status === 200)){
          if (this.activeTab === 'mention') {
            // 调用全局store的方法
            globalStore.markAllMentionsAsRead();

            // 更新当前组件的状态
            this.unreadMentionCount = globalStore.unreadMentionCount;

            // 更新通知列表，将所有通知标记为已读
            this.mentionNotifications.forEach(notification => {
              notification.isRead = true;
            });
          } else if (this.activeTab === 'comment') {
            // 更新评论消息列表，将所有通知标记为已读
            this.commentNotifications.forEach(notification => {
              notification.isRead = true;
            });
            this.unreadCommentCount = 0;
          } else if (this.activeTab === 'private') {
            // 更新插眼提醒列表，将所有通知标记为已读
            this.eyeRemindNotifications.forEach(notification => {
              notification.isRead = true;
            });
            this.eyeFollowUpCount = 0;
          }

          // 更新通知图标
          this.updateNoticeIcon();

          this.$message.success(`所有${this.getCurrentTabName()}已标记为已读`);
        }
      }).catch( error => {
        console.error(`标记所有${this.getCurrentTabName()}为已读失败：`, error);
        // 即使API调用失败，也更新本地状态
        if (this.activeTab === 'mention') {
          globalStore.markAllMentionsAsRead();
          this.unreadMentionCount = globalStore.unreadMentionCount;
          this.mentionNotifications.forEach(notification => {
            notification.isRead = true;
          });
        } else if (this.activeTab === 'comment') {
          this.commentNotifications.forEach(notification => {
            notification.isRead = true;
          });
          this.unreadCommentCount = 0;
        } else if (this.activeTab === 'private') {
          this.eyeRemindNotifications.forEach(notification => {
            notification.isRead = true;
          });
          this.eyeFollowUpCount = 0;
        }
        this.updateNoticeIcon();
        this.$message.success(`所有${this.getCurrentTabName()}已标记为已读`);
      })
    },
    // 格式化时间
    formatTime(timestamp) {
      const date = new Date(timestamp);
      const now = new Date();
      const diffMinutes = (now - date) / (1000 * 60);

      if (diffMinutes < 1) {
        return '刚刚';
      } else if (diffMinutes < 60) {
        return `${Math.floor(diffMinutes)}分钟前`;
      } else if (diffMinutes < 1440) { // 24小时
        return `${Math.floor(diffMinutes / 60)}小时前`;
      } else {
        return `${date.getMonth() + 1}月${date.getDate()}日 ${date.getHours()}:${date.getMinutes()}`;
      }
    },
    // 截断文本，超出部分用"..."表示
    truncateText(text, maxLength) {
      if (!text) return '';
      if (text.length > maxLength) {
        return text.substring(0, maxLength) + '...';
      }
      return text;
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

    // 处理点击外部关闭通知面板
    handleOutsideClick(event) {
      if (this.showNoticePanel && !this.$el.contains(event.target)) {
        this.showNoticePanel = false;
      }
    },

    // 切换通知类型
    switchTab(tab) {
      this.activeTab = tab;
      this.fetchCurrentTabNotifications();
    },

    // 获取当前激活的通知类型名称
    getCurrentTabName() {
      switch (this.activeTab) {
        case 'mention':
          return '@消息';
        case 'comment':
          return '评论消息';
        case 'private':
          return '插眼后续消息';
        default:
          return '消息';
      }
    },

    // 获取当前激活的通知列表
    fetchCurrentTabNotifications() {
      const userId = this.userId;
      let apiCall;
      let countKey;
      let messageType;

      switch (this.activeTab) {
        case 'mention':
          apiCall = mentionApi.getMentionNotifications;
          countKey = 'unreadMentionCount';
          messageType = 'mention';
          break;
        case 'comment':
          apiCall = commentRemindApi.getCommentRemindList; // 使用评论提醒API
          countKey = 'unreadCommentCount';
          messageType = 'comment';
          break;
        case 'private':
          apiCall = eyeApi.getEyeRemindList; 
          countKey = 'eyeFollowUpCount';
          messageType = 'private';
          break;
        default:
          return;
      }

      // 根据不同的API调用方式传递参数
      let apiPromise;
      if (this.activeTab === 'mention') {
        // 对于@消息，传递userId和messageType
        apiPromise = apiCall(userId, messageType);
      } else if (this.activeTab === 'private') {
        // 对于插眼后续消息，直接传递userId
        apiPromise = apiCall(userId);
      } else if (this.activeTab === 'comment') {
        // 对于评论消息，直接传递userId
        apiPromise = apiCall(userId);
      } else {
        apiPromise = apiCall(userId);
      }

      apiPromise.then(response => {
        // 确保正确处理响应数据
        let notificationList = [];
        
        if (this.activeTab === 'private') {
          // 插眼后续消息的处理
          if (response && Array.isArray(response)) {
            notificationList = response;
          } else if (response && response.data && Array.isArray(response.data)) {
            notificationList = response.data;
          } else if (response && response.rows && Array.isArray(response.rows)) {
            notificationList = response.rows;
          }
          this.eyeRemindNotifications = notificationList;
          // 计算未读数量
          this.eyeFollowUpCount = notificationList.filter(n => !n.isRead).length;
        } else if (this.activeTab === 'mention') {
          // @消息的处理
          if (response && response.data && Array.isArray(response.data)) {
            notificationList = response.data;
          } else if (response && response.rows && Array.isArray(response.rows)) {
            notificationList = response.rows;
          } else if (response && Array.isArray(response)) {
            notificationList = response;
          }
          this.mentionNotifications = notificationList;
          this.unreadMentionCount = notificationList.filter(n => !n.isRead).length;
        } else if (this.activeTab === 'comment') {
          // 评论消息的处理
          if (response && Array.isArray(response)) {
            notificationList = response;
          } else if (response && response.data && Array.isArray(response.data)) {
            notificationList = response.data;
          } else if (response && response.rows && Array.isArray(response.rows)) {
            notificationList = response.rows;
          }
          this.commentNotifications = notificationList;
          this.unreadCommentCount = notificationList.filter(n => !n.isRead).length;
        }

        this.updateNoticeIcon();

        // 同步到全局store（仅对@消息）
        if (this.activeTab === 'mention') {
          globalStore.mentionNotifications = this.mentionNotifications;
          globalStore.unreadMentionCount = this.unreadMentionCount;
        }
      }).catch(error => {
        console.error(`获取${this.getCurrentTabName()}失败：`, error);
        // 如果API失败，使用本地存储（仅对@消息）
        if (this.activeTab === 'mention') {
          this.mentionNotifications = globalStore.mentionNotifications;
          this.unreadMentionCount = globalStore.unreadMentionCount;
        } else if (this.activeTab === 'private') {
          this.eyeRemindNotifications = [];
          this.eyeFollowUpCount = 0;
        } else {
          this[this.activeTab + 'Notifications'] = [];
          this[countKey] = 0;
        }
        this.updateNoticeIcon();
      });
    },

    // 清空当前激活的通知
    clearCurrentTabNotifications() {
      const userId = this.userId;
      let apiCall;
      let clearKey;

      switch (this.activeTab) {
        case 'mention':
          apiCall = mentionApi.clearAllNotifications;
          clearKey = 'unreadMentionCount';
          break;
        case 'comment':
          apiCall = commentRemindApi.clearAllCommentReminds; // 使用评论提醒API
          clearKey = 'unreadCommentCount';
          break;
        case 'private':
          apiCall = eyeApi.clearAllEyeReminds; // 清空所有插眼提醒
          clearKey = 'eyeFollowUpCount';
          break;
        default:
          return;
      }

      apiCall(userId).then(response => {
          if (response && response.code === 200) {
            if (this.activeTab === 'mention') {
              globalStore.mentionNotifications = [];
              globalStore.unreadMentionCount = 0;
              this.mentionNotifications = [];
              this.unreadMentionCount = 0;
            } else if (this.activeTab === 'comment') {
              this.commentNotifications = [];
              this.unreadCommentCount = 0;
            } else if (this.activeTab === 'private') {
              this.eyeRemindNotifications = [];
              this.eyeFollowUpCount = 0;
            }
            this.updateNoticeIcon();
            this.$message.success(`${this.getCurrentTabName()}已清空`);
          }
      }).catch(error => {
        console.error(`清空${this.getCurrentTabName()}失败：`, error);
        this.$message.error(`清空${this.getCurrentTabName()}失败`);
      });
    },

    // 处理@消息点击
    handleMentionClick(notification) {
      this.currentNotification = notification;
      this.markAsRead(notification.id);
      this.showNoticePanel = false; // 点击通知后关闭面板

      // 根据通知类型跳转到相应页面
      if (notification.contentType === 'comment') {
        this.$router.push({
          path: `/c/${notification.contentId}`,
          query: { commentId: notification.commentId }
        });
      } else {
        this.$router.push({
          path: `/c/${notification.contentId}`
        });
      }
    },

    // 处理评论消息点击
    handleCommentNotificationClick(notification) {
      // 标记为已读
      this.markCommentNotificationAsRead(notification.remindId);
      this.showNoticePanel = false; // 点击通知后关闭面板

      // 跳转到相应的评论页面
      this.$router.push({
        path: `/c/${notification.contentId}`,
        query: { commentId: notification.commentId }
      });
    },

    // 标记单个评论消息为已读
    markCommentNotificationAsRead(remindId) {
      commentRemindApi.markCommentRemindAsRead(remindId).then(response => {
        if (response && (response.code === 200 || response.status === 200)) {
          // 更新通知列表，将对应通知标记为已读
          const notificationIndex = this.commentNotifications.findIndex(n => n.remindId === remindId);
          if (notificationIndex !== -1) {
            this.commentNotifications[notificationIndex].isRead = true;
            // 重新计算未读数量
            this.unreadCommentCount = this.commentNotifications.filter(n => !n.isRead).length;
          }

          // 更新通知图标
          this.updateNoticeIcon();
        }
      }).catch(error => {
        console.error('标记评论消息为已读失败：', error);
        // 即使API调用失败，也更新本地状态
        const notificationIndex = this.commentNotifications.findIndex(n => n.remindId === remindId);
        if (notificationIndex !== -1) {
          this.commentNotifications[notificationIndex].isRead = true;
          this.unreadCommentCount = this.commentNotifications.filter(n => !n.isRead).length;
        }
        this.updateNoticeIcon();
      });
    },

    // 处理插眼提醒点击
    handleEyeRemindClick(notification) {
      // 标记为已读
      this.markEyeRemindAsRead(notification.remindId);
      
      // 使用 Message 组件显示完整信息
      const h = this.$createElement;
      const messageContent = h('div', {
        style: {
          lineHeight: '1.6',
          maxWidth: '400px'
        }
      }, [
        h('div', {
          style: {
            marginBottom: '12px',
            fontWeight: 'bold',
            color: '#333'
          }
        }, `来自 ${notification.senderName} 的提醒`),
        h('div', {
          style: {
            marginBottom: '12px',
            color: '#666',
            wordBreak: 'break-word',
            whiteSpace: 'pre-wrap'
          }
        }, notification.content),
        notification.linkUrl ? h('div', {
          style: {
            marginTop: '12px',
            paddingTop: '12px',
            borderTop: '1px solid #eee'
          }
        }, [
          h('div', {
            style: {
              marginBottom: '8px',
              fontWeight: 'bold',
              color: '#333',
              fontSize: '12px'
            }
          }, '相关链接：'),
          h('a', {
            attrs: {
              href: notification.linkUrl,
              target: '_blank'
            },
            style: {
              color: '#409EFF',
              textDecoration: 'none',
              wordBreak: 'break-all',
              fontSize: '12px'
            }
          }, notification.linkUrl)
        ]) : null
      ]);
      
      this.$message({
        message: messageContent,
        type: 'info',
        duration: 0,
        showClose: true
      });
    },

    // 标记单个插眼提醒为已读
    markEyeRemindAsRead(remindId) {
      eyeApi.markEyeRemindAsRead(remindId).then(response => {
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
      }).catch(error => {
        console.error('标记插眼提醒为已读失败：', error);
        // 即使API调用失败，也更新本地状态
        const notificationIndex = this.eyeRemindNotifications.findIndex(n => n.remindId === remindId);
        if (notificationIndex !== -1) {
          this.eyeRemindNotifications[notificationIndex].isRead = true;
          this.eyeFollowUpCount = this.eyeRemindNotifications.filter(n => !n.isRead).length;
        }
        this.updateNoticeIcon();
      });
    },

    // 初始化用户在线状态和实时消息接收
    initUserOnlineStatus() {
      if (!this.userName) {
        console.log('用户未登录，跳过在线状态初始化');
        return;
      }

      // 调用后端API获取用户在线状态
      mentionApi.getUserOnlineStatus(this.userId).then(response => {
        this.isOnline = response.isOnline;
        if (this.isOnline) {
          console.log('用户已在线');
        } else {
          console.log('用户离线，尝试重新连接');
        }
      }).catch(error => {
        console.error('获取用户在线状态失败:', error);
      });

      // 建立WebSocket连接
      this.connectWebSocket();

      // 开始轮询检查新消息（作为WebSocket的备用方案）
      this.startPolling();
    },

    // 建立WebSocket连接
    connectWebSocket() {
      try {
        // 替换为您的WebSocket服务器地址，使用userId作为路径参数
        const protocol = window.location.protocol === 'https:' ? 'wss://' : 'ws://';
        const host = window.location.hostname;
        const wsUrl = `${protocol}${host}:8160/ws/${this.userId}`;
        this.wsConnection = new WebSocket(wsUrl);

        this.wsConnection.onopen = () => {
          console.log('WebSocket连接成功');
          this.isOnline = true;
          this.reconnectAttempts = 0;

          console.log('userId',isString(this.userId)?'is string':'is Long');
          // 发送用户上线通知到后端
          mentionApi.userOnline(this.userId).then(() => {
            console.log('用户上线通知发送成功');
          }).catch(error => {
            console.error('用户上线通知发送失败:', error);
          });
        };

        this.wsConnection.onmessage = (event) => {
          try {
            // 先检查消息是否为文本消息
            const data = event.data;
            console.log('WebSocket 原始数据:', data, '数据类型:', typeof data);
            
            if (typeof data === 'string' && !data.startsWith('{') && !data.startsWith('[')) {
              // 这是文本消息，不是JSON格式
              console.log('收到WebSocket文本消息:', data);
              return;
            }

            const message = JSON.parse(data);
            console.log('解析后的实时消息:', message);

            // 检查是否是列表数据
            if (Array.isArray(message)) {
              // 如果是数组，逐个处理每个消息
              console.log('消息是数组，长度:', message.length);
              message.forEach((item, index) => {
                console.log(`处理数组中的第 ${index} 个消息:`, item);
                this.handleRealtimeMessage(item);
              });
            } else {
              // 如果是单个消息对象，直接处理
              console.log('消息是单个对象');
              this.handleRealtimeMessage(message);
            }
          } catch (error) {
            console.error('解析WebSocket消息失败:', error);
          }
        };

        this.wsConnection.onerror = (error) => {
          console.error('WebSocket连接错误:', error);
          this.isOnline = false;
        };

        this.wsConnection.onclose = () => {
          console.log('WebSocket连接关闭');
          this.isOnline = false;
          this.reconnect();
        };
      } catch (error) {
        console.error('建立WebSocket连接失败:', error);
        this.isOnline = false;
      }
    },

    // 重连机制
    reconnect() {
      if (this.reconnectAttempts < this.maxReconnectAttempts) {
        this.reconnectAttempts++;
        console.log(`尝试重连 (${this.reconnectAttempts}/${this.maxReconnectAttempts})`);

        setTimeout(() => {
          this.connectWebSocket();
        }, 1000 * this.reconnectAttempts);
      } else {
        console.log('达到最大重连次数，停止重连');
      }
    },

    // 开始轮询检查新消息
    startPolling() {
      // 每5秒检查一次新消息（作为WebSocket的备用方案）
      this.pollTimer = setInterval(() => {
        this.checkNewMessages();
      }, 5000);
    },

    // 停止轮询
    stopPolling() {
      if (this.pollTimer) {
        clearInterval(this.pollTimer);
        this.pollTimer = null;
      }
    },

    // 检查新消息
    checkNewMessages() {
      if (!this.userName) {
        return; // 用户未登录时跳过
      }

      // 检查@消息
      this.checkMentionMessages();
      
      // 检查评论消息
      this.checkCommentMessages();
      
      // 检查插眼提醒消息
      this.checkEyeRemindMessages();
    },

    // 检查@消息
    checkMentionMessages() {
      mentionApi.getMentionNotifications(this.userId).then(response => {
        let notificationList = [];
        
        if (response && response.data && Array.isArray(response.data)) {
          notificationList = response.data;
        } else if (response && response.rows && Array.isArray(response.rows)) {
          notificationList = response.rows;
        } else if (response && Array.isArray(response)) {
          notificationList = response;
        }

        // 检查是否有新消息
        const newMessages = notificationList.filter(msg => {
          return !this.mentionNotifications.some(n => n.id === msg.id);
        });

        if (newMessages.length > 0) {
          console.log(`轮询发现 ${newMessages.length} 条新的@消息`);
          newMessages.forEach(msg => {
            this.handleMentionMessage(msg);
          });
        }

        // 更新未读计数
        const newUnreadCount = notificationList.filter(n => !n.isRead).length;
        if (newUnreadCount !== this.unreadMentionCount) {
          console.log(`@消息未读计数从 ${this.unreadMentionCount} 更新为 ${newUnreadCount}`);
          this.unreadMentionCount = newUnreadCount;
          this.updateNoticeIcon();
        }
      }).catch(error => {
        console.error('轮询检查@消息失败:', error);
      });
    },

    // 检查插眼提醒消息
    checkEyeRemindMessages() {
      eyeApi.getEyeRemindList(this.userId).then(response => {
        let notificationList = [];
        
        if (response && Array.isArray(response)) {
          notificationList = response;
        } else if (response && response.data && Array.isArray(response.data)) {
          notificationList = response.data;
        } else if (response && response.rows && Array.isArray(response.rows)) {
          notificationList = response.rows;
        }

        // 检查是否有新消息
        const newMessages = notificationList.filter(msg => {
          return !this.eyeRemindNotifications.some(n => n.remindId === msg.remindId);
        });

        if (newMessages.length > 0) {
          console.log(`轮询发现 ${newMessages.length} 条新的插眼提醒消息`);
          newMessages.forEach(msg => {
            this.handleEyeRemindMessage(msg);
          });
        }

        // 更新未读计数
        const newUnreadCount = notificationList.filter(n => !n.isRead).length;
        if (newUnreadCount !== this.eyeFollowUpCount) {
          console.log(`插眼提醒未读计数从 ${this.eyeFollowUpCount} 更新为 ${newUnreadCount}`);
          this.eyeFollowUpCount = newUnreadCount;
          this.updateNoticeIcon();
        }
      }).catch(error => {
        console.error('轮询检查插眼提醒消息失败:', error);
      });
    },

    // 处理实时消息
    handleRealtimeMessage(message) {
      console.log('处理实时消息，消息类型:', message.type, '完整消息:', message);
      
      switch (message.type) {
        case 'mention':
          this.handleMentionMessage(message);
          break;
        case 'comment':
          this.handleCommentMessage(message);
          break;
        case 'private':
          this.handlePrivateMessage(message);
          break;
        case 'eye_remind':
          console.log('检测到插眼提醒消息，准备处理');
          this.handleEyeRemindMessage(message);
          break;
        default:
          console.log('未知消息类型:', message.type, '消息内容:', message);
      }
    },

    // 处理@消息
    handleMentionMessage(message) {
      console.log('处理@消息，原始消息:', message);
      
      // 检查消息是否已存在（避免重复添加）
      const exists = this.mentionNotifications.some(n => n.id === message.id);
      if (exists) {
        console.log('@消息已存在，跳过处理');
        return;
      }

      // 只有当消息未读时才增加未读计数
      if (!message.isRead) {
        this.unreadMentionCount++;
        console.log('增加@消息未读计数，当前:', this.unreadMentionCount);
      }

      // 确保消息对象有必要的属性
      const notification = {
        id: message.id, // 使用后端提供的ID
        senderId: message.senderId,
        senderName: message.senderName,
        senderAvatar: message.senderAvatar,
        receiverId: message.receiverId,
        receiverName: message.receiverName,
        contentType: message.contentType,
        messageType: message.messageType,
        contentId: message.contentId,
        commentId: message.commentId,
        content: message.content,
        createTime: message.createTime,
        isRead: message.isRead || false
      };

      console.log('创建的@消息通知对象:', notification);

      // 使用Vue.set确保响应式更新
      this.$set(this.mentionNotifications, this.mentionNotifications.length, notification);
      this.mentionNotifications.unshift(notification);
      
      console.log('更新后的 mentionNotifications 长度:', this.mentionNotifications.length);
      console.log('当前 totalUnreadCount:', this.totalUnreadCount);
      
      this.updateNoticeIcon();
      console.log('已调用 updateNoticeIcon，当前 noticeIconSrc:', this.noticeIconSrc);

      // 同步到全局store
      globalStore.addMentionNotification(notification);

      // 显示桌面通知
      //this.showDesktopNotification('@消息', `${message.senderName}在${message.contentType === 'comment' ? '评论' : '发布'}中@了你`);
    },

    // 处理插眼提醒消息
    handleEyeRemindMessage(message) {
      console.log('收到插眼提醒消息:', message);
      console.log('当前 eyeFollowUpCount:', this.eyeFollowUpCount);
      console.log('当前 totalUnreadCount:', this.totalUnreadCount);
      
      // 处理消息数据结构：消息可能被包装在 data 字段中
      const messageData = message.data || message;
      console.log('处理后的消息数据:', messageData);
      
      // 检查消息是否已存在（避免重复添加）
      const exists = this.eyeRemindNotifications.some(n => n.remindId === messageData.remindId);
      if (exists) {
        console.log('消息已存在，跳过处理');
        return;
      }

      // 确保消息对象有必要的属性
      const notification = {
        remindId: messageData.remindId, // 提醒ID
        senderId: messageData.senderId,
        senderName: messageData.senderName,
        senderAvatar: messageData.senderAvatar,
        targetType: messageData.targetType, // 目标类型（1-帖子, 2-评论）
        targetId: messageData.targetId,
        content: messageData.content, // 提醒内容
        linkUrl: messageData.linkUrl, // 后续内容链接
        createTime: messageData.createTime,
        isRead: messageData.isRead || false
      };

      console.log('创建的通知对象:', notification);

      // 只有当消息未读时才增加未读计数
      if (!notification.isRead) {
        this.eyeFollowUpCount++;
        console.log('增加未读计数，当前 eyeFollowUpCount:', this.eyeFollowUpCount);
      }

      // 使用Vue.set确保响应式更新
      this.$set(this.eyeRemindNotifications, this.eyeRemindNotifications.length, notification);
      this.eyeRemindNotifications.unshift(notification);
      
      console.log('更新后的 eyeRemindNotifications 长度:', this.eyeRemindNotifications.length);
      console.log('更新后的 totalUnreadCount:', this.totalUnreadCount);
      
      // 更新通知图标（显示红点）
      this.updateNoticeIcon();
      console.log('已调用 updateNoticeIcon，当前 noticeIconSrc:', this.noticeIconSrc);
    },

    // 处理评论消息
    handleCommentMessage(message) {
      console.log('收到评论消息:', message);
      console.log('当前 unreadCommentCount:', this.unreadCommentCount);
      
      // 处理消息数据结构：消息可能被包装在 data 字段中
      const messageData = message.data || message;
      console.log('处理后的消息数据:', messageData);
      
      // 检查消息是否已存在（避免重复添加）
      const exists = this.commentNotifications && this.commentNotifications.some(n => n.remindId === messageData.remindId);
      if (exists) {
        console.log('评论消息已存在，跳过处理');
        return;
      }

      // 确保消息对象有必要的属性
      const notification = {
        remindId: messageData.remindId,
        senderId: messageData.senderId,
        senderName: messageData.senderName,
        senderAvatar: messageData.senderAvatar,
        commentId: messageData.commentId,
        parentCommentId: messageData.parentCommentId,
        contentId: messageData.contentId,
        content: messageData.content,
        createTime: messageData.createTime,
        isRead: messageData.isRead || false
      };

      console.log('创建的评论通知对象:', notification);

      // 初始化评论消息列表（如果还没有）
      if (!this.commentNotifications) {
        this.commentNotifications = [];
      }

      // 只有当消息未读时才增加未读计数
      if (!notification.isRead) {
        this.unreadCommentCount++;
        console.log('增加未读计数，当前 unreadCommentCount:', this.unreadCommentCount);
      }

      // 使用Vue.set确保响应式更新
      this.$set(this.commentNotifications, this.commentNotifications.length, notification);
      this.commentNotifications.unshift(notification);
      
      console.log('更新后的 commentNotifications 长度:', this.commentNotifications.length);
      console.log('更新后的 totalUnreadCount:', this.totalUnreadCount);
      
      // 更新通知图标（显示红点）
      this.updateNoticeIcon();
      console.log('已调用 updateNoticeIcon，当前 noticeIconSrc:', this.noticeIconSrc);
    },

    // 处理私信消息
    handlePrivateMessage(message) {
      console.log('收到私信消息:', message);
      // 私信功能暂未实现，预留接口
    },

    // 检查评论消息
    checkCommentMessages() {
      commentRemindApi.getCommentRemindList(this.userId).then(response => {
        let notificationList = [];
        
        if (response && Array.isArray(response)) {
          notificationList = response;
        } else if (response && response.data && Array.isArray(response.data)) {
          notificationList = response.data;
        } else if (response && response.rows && Array.isArray(response.rows)) {
          notificationList = response.rows;
        }

        // 初始化评论消息列表（如果还没有）
        if (!this.commentNotifications) {
          this.commentNotifications = [];
        }

        // 检查是否有新消息
        const newMessages = notificationList.filter(msg => {
          return !this.commentNotifications.some(n => n.remindId === msg.remindId);
        });

        if (newMessages.length > 0) {
          console.log(`轮询发现 ${newMessages.length} 条新的评论消息`);
          newMessages.forEach(msg => {
            this.handleCommentMessage(msg);
          });
        }

        // 更新未读计数
        const newUnreadCount = notificationList.filter(n => !n.isRead).length;
        if (newUnreadCount !== this.unreadCommentCount) {
          console.log(`评论消息未读计数从 ${this.unreadCommentCount} 更新为 ${newUnreadCount}`);
          this.unreadCommentCount = newUnreadCount;
          this.updateNoticeIcon();
        }
      }).catch(error => {
        console.error('轮询检查评论消息失败:', error);
      });
    },

    // 更新通知图标
    updateNoticeIcon() {
      if (this.totalUnreadCount > 0) {
        this.noticeIconSrc = require("@/assets/images/rednotice.png");
      } else {
        this.noticeIconSrc = require("@/assets/images/notice.png");
      }
    },


    // 显示桌面通知
    showDesktopNotification(title, body) {
      if (Notification.permission === 'granted') {
        new Notification(title, {
          body: body,
          icon: '/favicon.ico', // 替换为您的网站图标
          badge: '/favicon.ico'
        });
      } else if (Notification.permission !== 'denied') {
        Notification.requestPermission().then(permission => {
          if (permission === 'granted') {
            this.showDesktopNotification(title, body);
          }
        });
      }
    }
  },
  watch: {
    totalUnreadCount: {
      handler(newVal) {
        this.updateNoticeIcon();
      },
      immediate: true
    }
  },
  beforeDestroy() {
    document.removeEventListener('click', this.handleOutsideClick);

    // 停止轮询
    this.stopPolling();

    // 关闭WebSocket连接
    if (this.wsConnection) {
      this.wsConnection.close();
    }

    // 发送用户离线通知
    if (this.userName) {
      mentionApi.userOffline(this.userId).catch(error => {
        console.error('用户离线通知发送失败:', error);
      });
    }
  }
}
</script>
<style>
.notice-container {
  text-align: center;
  position: relative; /* 用于定位徽章 */
}

/* 通知徽章样式 */
.notice-badge {
  position: absolute;
  top: -5px;
  right: -5px;
  background-color: #f56c6c;
  color: white;
  border-radius: 10px;
  padding: 2px 6px;
  font-size: 12px;
  font-weight: bold;
  min-width: 18px;
  text-align: center;
  line-height: 14px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.notice-btn {
  width: 28px;
  height: 28px;
  cursor: pointer;
  padding: 5px;
  border-radius: 4px;
  transition: all 0.2s ease; /* 统一过渡动画 */
  border: 1px solid transparent;
  margin-right: -200px;
}

/* 鼠标悬浮时放大效果 */
.notice-btn:hover {
  transform: scale(1.1); /* 放大10% */
  background-color: #c3c7c9;
  border-color: #c3c7c9;
}

/* 点击时缩小效果 */
.notice-btn:active {
  transform: scale(0.98); /* 缩小5% */
}
/* 仅作用于页头的现代化简约样式 */
.header-container {
  position: fixed;
  left: 0;
  top: 0;
  width: 100%;
  z-index: 1000;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow: 0 2px 16px rgba(0, 0, 0, 0.08);
}

/* 包裹层：仅控制内边距与最大宽度，不改动现有列布局 */
.header-container .wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: 8px 24px;
}

/* 顶部所有链接的通用视觉 */
.header-container a {
  color: #606266;
  text-decoration: none;
  transition: color 0.2s ease;
}
.header-container a:hover {
  color: #409EFF;
}
.router-link-active { text-decoration: none; }

/* 搜索输入框整体（保持宽度与位置的内联样式不变，仅美化皮肤） */
.header-container .el-input {
  border-radius: 5px;
  background: rgba(0, 0, 0, 0.02);
  transition: all 0.2s ease;
}
.header-container .el-input__inner {
  border-radius: 5px !important;
  border: 1px solid rgba(0, 0, 0, 0.12);
  background: transparent;
  height: 34px;
}
.header-container .el-input__inner:focus {
  border-color: #409EFF;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.12);
  background: #fff;
}
/* 输入框后缀按钮定位微调（限定在header内） */
.header-container .el-input__suffix {
  right: 4px;
  top: 50%;
  transform: translateY(-50%);
}
.header-container .el-input__suffix-inner {
  height: 100%;
  display: flex;
  align-items: center;
}

/* 搜索按钮视觉 */
.search-button {
  padding: 6px;
  border: none;
  background: transparent;
  cursor: pointer;
  font-size: 16px;
  width: 28px;
  height: 28px;
  min-width: auto;
  border-radius: 10%;
  color: #666;
  transition: all 0.2s ease;
}
.search-button:hover {
  color: #409EFF;
  background-color: rgba(64, 158, 255, 0.12);
}

/* 发布按钮 */
.header-container .el-button--primary {
  position: relative;
  top: 0;
  right: -200px; /* 用正值向右移动，避免溢出父容器 */
  border: none;
  border-radius: 5px;
  padding: 7px 16px;
  background: linear-gradient(135deg, #409EFF 0%, #36a3f7 100%);
  box-shadow: 0 6px 14px rgba(64, 158, 255, 0.28);
  transition: all 0.2s ease;
}
.header-container .el-button--primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 10px 22px rgba(64, 158, 255, 0.34);
}

/* 登录/注册快捷视觉 */
.header-container .sad {
  display: inline-block;
  padding: 6px 14px;
  border-radius: 16px;
  color: #409EFF;
  background: rgba(64, 158, 255, 0.1);
  font-weight: 500;
  transition: all 0.2s ease;
}
.header-container .sad:hover {
  background: rgba(64, 158, 255, 0.16);
}

/* 头像细节 */
.header-container .el-avatar {
  border: 2px solid transparent;
  transition: transform 0.2s ease, border-color 0.2s ease;
}
.header-container .el-avatar:hover {
  transform: scale(1.03);
  border-color: rgba(64, 158, 255, 0.3);
}

/* 下拉菜单 */
.header-container .user-name-wrapper,
.header-container .el-dropdown-menu {
  border-radius: 12px !important;
  box-shadow: 0 10px 28px rgba(0, 0, 0, 0.12) !important;
  border: 1px solid rgba(0, 0, 0, 0.06) !important;
  padding: 8px 0 !important;
}
.header-container .el-dropdown-menu__item {
  padding: 10px 16px !important;
  transition: all 0.2s ease;
}
.header-container .el-dropdown-menu__item:focus,
.header-container .el-dropdown-menu__item:not(.is-disabled):hover {
  background: rgba(64, 158, 255, 0.08) !important;
  color: #409EFF !important;
}

/* Logo hover */
.header-container .icon {
  display: inline-block;
  transition: transform 0.2s ease, filter 0.2s ease;
  transform-origin: center;
  cursor: pointer;
}
.header-container a:hover .icon {
  transform: scale(1.08);
  filter: drop-shadow(0 2px 6px rgba(64, 158, 255, 0.25));
}

/* 通知面板样式 */
.notice-panel {
  position: absolute;
  top: 100%; /* 面板位置在头像下方 */
  right: 0;
  width: 350px; /* 面板宽度 */
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 10px 28px rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(0, 0, 0, 0.06);
  z-index: 1001; /* 确保面板在其他元素之上 */
  margin-top: 8px; /* 面板与头像的间距 */
  overflow-y: auto; /* 允许面板内容滚动 */
  max-height: 400px; /* 面板最大高度 */
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
  font-weight: bold;
  color: #333;
}

.notice-header .el-button {
  padding: 0;
  height: auto;
  line-height: 1;
  font-size: 14px;
  color: #666;
}

.notice-header .el-button:hover {
  color: #409EFF;
}

.notice-tabs {
  display: flex;
  justify-content: space-around;
  padding: 12px 16px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

.notice-tab {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 20px;
  background-color: #f0f2f5;
  color: #606266;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s ease;
}

.notice-tab.active {
  background-color: #409EFF;
  color: #fff;
}

.notice-tab .tab-badge {
  margin-left: 8px;
  background-color: #f56c6c;
  color: #fff;
  border-radius: 10px;
  padding: 2px 6px;
  font-size: 12px;
  font-weight: bold;
  min-width: 18px;
  text-align: center;
  line-height: 14px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.notice-list {
  padding: 0 16px;
}

.notice-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.notice-item:last-child {
  border-bottom: none;
}

.notice-item:hover {
  background-color: rgba(64, 158, 255, 0.08);
}

.notice-item.unread {
  background-color: rgba(64, 158, 255, 0.08);
}

.notice-avatar {
  margin-right: 12px;
}

.notice-content {
  flex-grow: 1;
}

.notice-text {
  font-size: 14px;
  color: #333;
  line-height: 1.4;
}

.notice-text .sender-name {
  font-weight: bold;
  color: #409EFF;
}

.notice-preview {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-time {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.notice-status {
  margin-left: 10px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.notice-item.unread .notice-status {
  background-color: #f56c6c; /* 未读通知点为红色 */
}

.notice-empty {
  padding: 20px 0;
  text-align: center;
  color: #999;
  font-size: 14px;
}

.notice-footer {
  padding: 12px 16px;
  border-top: 1px solid rgba(0, 0, 0, 0.06);
  text-align: right;
}

.notice-footer .el-button {
  padding: 0;
  height: auto;
  line-height: 1;
  font-size: 14px;
  color: #666;
}

.notice-footer .el-button:hover {
  color: #409EFF;
}

/* 响应式：保持布局结构不变，仅细微留白与字号优化 */
@media (max-width: 768px) {
  .header-container .wrapper { padding: 6px 12px; }
  .header-container .el-input__inner { height: 32px; }
  .search-button { width: 26px; height: 26px; font-size: 15px; }
}

/* 插眼提醒预览样式 */
.preview-content {
  font-size: 12px;
  color: #666;
  margin-top: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 280px;
}

.preview-link {
  font-size: 12px;
  margin-top: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 280px;
}

.preview-link a {
  color: #409EFF;
  text-decoration: none;
  transition: color 0.2s ease;
}

.preview-link a:hover {
  color: #66b1ff;
  text-decoration: underline;
}
</style>
