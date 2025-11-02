# 头像同步功能说明

## 功能概述
实现了在 `editUserInfo` 页面更改头像后，`Utils` 页面能够同步更新的功能。

## 实现原理
使用 `localStorage` 作为数据存储媒介，在两个页面之间共享用户信息数据。

## 功能特性

### 1. 头像同步
- 在 `editUserInfo` 页面点击头像可以更换头像
- 头像更换后立即保存到 `localStorage`
- 返回 `Utils` 页面时自动读取并显示新的头像

### 2. 用户信息同步
- 用户名、昵称、手机号、邮箱、性别等信息都会同步
- 在编辑页面修改后保存到 `localStorage`
- 在 `Utils` 页面自动读取并显示最新信息

## 技术实现

### editUserInfo.vue
- 使用 `FileReader` API 读取上传的图片文件
- 将图片转换为 base64 格式存储到 `localStorage`
- 在组件挂载时读取已存储的用户数据
- 保存时将所有用户信息存储到 `localStorage`

### Utils.vue
- 使用 `watch` 监听路由变化
- 当从 `editUserInfo` 页面返回时自动重新加载数据
- 从 `localStorage` 读取最新的用户信息并更新显示

## 存储的数据项
- `userAvatar`: 用户头像（base64格式）
- `userUsername`: 用户名
- `userNickname`: 昵称
- `userPhone`: 手机号
- `userEmail`: 邮箱
- `userGender`: 性别

## 使用方法
1. 进入 `Utils` 页面查看当前用户信息
2. 点击"修改用户信息"按钮进入编辑页面
3. 在编辑页面修改头像或其他信息
4. 点击"保存"按钮保存更改
5. 返回 `Utils` 页面，可以看到信息已同步更新

## 注意事项
- 头像文件会转换为 base64 格式存储，大文件可能影响性能
- 数据存储在浏览器的 `localStorage` 中，清除浏览器数据会丢失
- 建议在生产环境中将数据同步到后端服务器 