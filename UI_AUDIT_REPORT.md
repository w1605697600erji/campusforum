# 升达校园论坛 — UI 审计报告与修复方案

> 审计日期: 2026-05-10
> 审计范围: frontend/src 全部 Vue 组件、CSS 变量、全局样式
> 参考标准: Apple HIG, Material Design 3, WCAG 2.1 AA, UI/UX Pro Max

---

## 目录

- [P0 Critical — 必须立即修复](#p0-critical--必须立即修复)
  - [1. 触控目标尺寸不达标](#1-触控目标尺寸不达标)
  - [2. 正文字号过小](#2-正文字号过小)
  - [3. Loading Mask CSS 变量语法错误](#3-loading-mask-css-变量语法错误)
- [P1 High — 优先修复](#p1-high--优先修复)
  - [4. 危险色语义偏差](#4-危险色语义偏差)
  - [5. 低对比度文本](#5-低对比度文本)
  - [6. 硬编码颜色绕过设计系统](#6-硬编码颜色绕过设计系统)
  - [7. theme-color 与主题不匹配](#7-theme-color-与主题不匹配)
  - [8. Emoji 作为结构图标](#8-emoji-作为结构图标)
  - [9. 点赞/收藏图标混淆](#9-点赞收藏图标混淆)
- [P2 Medium — 建议修复](#p2-medium--建议修复)
  - [10. 间距不一致](#10-间距不一致)
  - [11. 移动端会话列表过窄](#11-移动端会话列表过窄)
  - [12. 骨架屏已定义但未使用](#12-骨架屏已定义但未使用)
  - [13. 空状态缺少行动引导](#13-空状态缺少行动引导)
  - [14. 侧边栏卡片样式重复定义](#14-侧边栏卡片样式重复定义)
  - [15. 深色模式适配问题](#15-深色模式适配问题)
  - [16. Heading 层级与可访问性](#16-heading-层级与可访问性)
  - [17. 树洞页面风格割裂](#17-树洞页面风格割裂)
- [P3 Low — 可选优化](#p3-low--可选优化)
  - [18. 毛玻璃卡片透明度风险](#18-毛玻璃卡片透明度风险)
  - [19. 页面过渡动画方向](#19-页面过渡动画方向)
  - [20. 深色模式阴影不可见](#20-深色模式阴影不可见)

---

## P0 Critical — 必须立即修复

### 1. 触控目标尺寸不达标

**标准**: Apple HIG ≥44pt, Material Design ≥48dp

**问题元素**:

| 元素 | 当前尺寸 | 文件:行号 |
|------|---------|----------|
| 导航栏 icon-btn | 34×34px | `TheNavbar.vue:315` |
| 汉堡菜单按钮 | 32×32px | `TheNavbar.vue:439` |
| 用户头像按钮 | 30×30px | `TheNavbar.vue:387` |
| 树洞回复发送按钮 | ~34px 高 | `TreeHole.vue:781` |
| 分类 tab 按钮 | ~26px 高 | 多个文件 |

**修复方案**:

**TheNavbar.vue** — 扩大所有可点击元素的触控区域:

```css
/* icon-btn: 保持视觉 34px，扩大点击区到 44px */
.icon-btn {
  width: 34px;
  height: 34px;
  position: relative;
}
/* 用 ::after 伪元素扩大点击区 */
.icon-btn::after {
  content: '';
  position: absolute;
  inset: -5px; /* 34 + 5*2 = 44px */
  border-radius: var(--radius-sm);
}

/* 汉堡菜单按钮 */
.mobile-menu-btn {
  width: 44px;   /* 原 32px */
  height: 44px;  /* 原 32px */
}

/* 用户头像按钮 */
.user-avatar-btn {
  padding: 7px; /* 30 + 7*2 = 44px 点击区 */
}

/* 用户头像圆形 — 保持 30px 视觉，扩大外层 */
.user-avatar-circle {
  width: 30px;
  height: 30px;
}
```

**所有页面的 tab 按钮** — 统一修改:

```css
/* 在 variables.css 中新增 */
--tab-height: 36px;

/* 各页面 .tab 样式统一 */
.tab {
  min-height: var(--tab-height);   /* 原 padding 6px 导致仅 ~26px */
  padding: 8px 16px;               /* 原 6px 14px */
}
```

**TreeHole.vue** — 回复按钮:

```css
.btn-reply {
  min-height: 40px;               /* 原 ~34px */
  padding: 8px 20px;              /* 原 8px 18px */
}
```

---

### 2. 正文字号过小

**问题**: `--text-base: 14px` 在移动端导致 iOS Safari 自动缩放；`--text-xs: 11px` 中文可读性差。

**修复方案**:

**variables.css** — 调整字号阶梯:

```css
/* 修改前 */
--text-xs: 11px;
--text-base: 14px;

/* 修改后 */
--text-xs: 12px;     /* 11→12，WCAG 最低可读字号 */
--text-base: 15px;   /* 14→15，过渡方案 */
```

> 注: 理想情况正文应为 16px，但考虑到 Element Plus 默认 14px 体系，
> 先调到 15px 作为过渡，避免一次性改动导致全局布局偏移。
> 后续可逐步提升到 16px。

**移动端 input 自动缩放防护** — 在 Login.vue / Register.vue 的 input 上:

```css
/* 移动端 input 字号不低于 16px 防止 iOS 缩放 */
@media (max-width: 767px) {
  :deep(.el-input__inner) {
    font-size: 16px !important;
  }
}
```

---

### 3. Loading Mask CSS 变量语法错误

**文件**: `App.vue:209`

**问题**: `rgba(var(--color-canvas), 0.8)` 无效，`var(--color-canvas)` 返回 `#f8fafc`，不是 R,G,B 通道值。

**修复方案**:

**variables.css** — 新增专用变量:

```css
:root {
  /* 新增: canvas 色的 RGB 通道值，供 rgba() 使用 */
  --color-canvas-rgb: 248, 250, 252;
}

[data-theme="dark"] {
  --color-canvas-rgb: 9, 9, 11;
}
```

**App.vue** — 修正引用:

```css
/* 修改前 */
.el-loading-mask {
  background: rgba(var(--color-canvas), 0.8) !important;
}

/* 修改后 */
.el-loading-mask {
  background: rgb(var(--color-canvas-rgb) / 0.8) !important;
}
```

---

## P1 High — 优先修复

### 4. 危险色语义偏差

**问题**: 浅色模式 `--color-danger: #ec6b86` 是粉红色，不符合"危险=红色"的通用认知。

**修复方案**:

**variables.css**:

```css
:root {
  /* 修改前 */
  --color-danger: #ec6b86;

  /* 修改后 — 使用语义明确的红色 */
  --color-danger: #ef4444;
  --color-danger-light: rgba(239, 68, 68, 0.08);
}

[data-theme="dark"] {
  --color-danger: #f87171;   /* 保持 rose 系亮色，已在用 */
  --color-danger-light: rgba(248, 113, 113, 0.12);
}
```

**受影响的文件** — 同步更新引用了 `--color-danger` 的地方:
- `TheNavbar.vue:369` — 未读红点 ✅ 已用变量
- `TheNavbar.vue:428-429` — 退出按钮 hover ✅ 已用变量
- `common.css` — 无需改

**注意**: `--color-rose: #ec6b86` 保持不变（它是分类色，不是功能色）。

---

### 5. 低对比度文本

**修复方案**:

**variables.css** — 提升浅色模式对比度:

```css
:root {
  /* 修改前 */
  --color-text-muted: #94a3b8;       /* ~3.2:1 on white */
  --color-text-placeholder: #cbd5e1; /* ~1.6:1 on white */

  /* 修改后 */
  --color-text-muted: #64748b;       /* ~4.6:1 on white，满足 AA */
  --color-text-placeholder: #94a3b8; /* ~3.2:1，placeholder 可放宽到 3:1 */
}
```

**深色模式** — 已基本达标，微调:

```css
[data-theme="dark"] {
  --color-text-muted: #a1a1aa;       /* 保持，~4.0:1 on #09090b */
}
```

**受影响组件** — 所有使用 `--color-text-muted` 的时间戳、副标题、统计标签自动生效。

---

### 6. 硬编码颜色绕过设计系统

**修复方案**:

**TheNavbar.vue** — 树洞链接颜色:

```css
/* 修改前 */
.nav-link-treehole {
  color: #a78bfa;
}
.nav-link-treehole:hover {
  color: #c4b5fd;
  background: rgba(167, 139, 250, 0.1);
}
.nav-link-treehole.active {
  color: #c4b5fd;
  background: rgba(167, 139, 250, 0.12);
}

/* 修改后 */
.nav-link-treehole {
  color: var(--color-purple);
}
.nav-link-treehole:hover {
  color: var(--color-purple);
  background: var(--tag-purple-bg);
}
.nav-link-treehole.active {
  color: var(--color-purple);
  background: var(--tag-purple-bg);
  font-weight: var(--font-semibold);
}
```

**Events.vue** — 活动主题渐变统一为 CSS 变量:

```css
/* 在 variables.css 中新增活动主题色 */
:root {
  --event-career: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  --event-coding: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  --event-reading: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  --event-music: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  --event-default: linear-gradient(135deg, #e0c3fc 0%, #8ec5fc 100%);
}
```

**LostFound.vue** — 状态色:

```css
/* 修改前 */
.status-badge {
  color: var(--color-text-muted);
  background: rgba(138, 125, 114, 0.1);
}

/* 修改后 */
.status-badge {
  color: var(--color-jade);
  background: var(--tag-jade-bg);
}
```

**Events.vue** — 状态色:

```css
/* 修改前 */
.status-upcoming {
  color: var(--color-blue);
  background: rgba(58, 122, 189, 0.15);
}

/* 修改后 — 使用已有 tag 变量 */
.status-upcoming {
  color: var(--tag-blue-color);
  background: var(--tag-blue-bg);
}
.status-ongoing {
  color: var(--tag-jade-color);
  background: var(--tag-jade-bg);
}
```

---

### 7. theme-color 与主题不匹配

**文件**: `index.html:8`

**修复方案**:

```html
<!-- 修改前 -->
<meta name="theme-color" content="#c03a2b" />

<!-- 修改后 — 浅色模式用 canvas 色 -->
<meta name="theme-color" content="#f8fafc" media="(prefers-color-scheme: light)" />
<meta name="theme-color" content="#09090b" media="(prefers-color-scheme: dark)" />
```

> 注: 如果需要跟随 JS 主题切换而非系统偏好，需在 `stores/theme.js` 中动态更新:
> ```js
> document.querySelector('meta[name="theme-color"]')
>   .setAttribute('content', theme === 'dark' ? '#09090b' : '#f8fafc')
> ```

---

### 8. Emoji 作为结构图标

**修复方案** — 逐个替换:

| 位置 | 当前 Emoji | 替换为 |
|------|-----------|--------|
| `ForumPostDetail.vue:151` | 📌 | `<el-icon><Collection /></el-icon>` |
| `TreeHole.vue:43` | 🕳️ | SVG 树洞插图或 `<el-icon><ChatLineSquare /></el-icon>` |
| `Messages.vue:15` | 💬 | `<el-icon><ChatDotRound /></el-icon>` |
| `Messages.vue:93` | 💬 | `<el-icon><ChatDotRound /></el-icon>` |
| `UserProfile.vue:311` | 🥈🥉🥇💎 | CSS 渐变圆形 + 文字标识 |

**UserProfile.vue 等级图标** — 用 CSS 替代 Emoji:

```css
/* 替换 getLevelIcon 返回值为 CSS class */
.level-icon {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 8px;
  font-weight: var(--font-bold);
  color: white;
}
.level-icon-bronze { background: linear-gradient(135deg, #cd7f32, #e8a860); }
.level-icon-silver { background: linear-gradient(135deg, #808080, #b0b0b0); }
.level-icon-gold   { background: linear-gradient(135deg, #daa520, #f0d060); }
.level-icon-diamond { background: linear-gradient(135deg, #4fc3f7, #80deea); }
```

```html
<!-- 模板中替换 -->
<div class="level-corner" :class="'level-icon-' + (profile.level || 'bronze')">
  {{ getLevelText(profile.level)?.[0] || '青' }}
</div>
```

**Events.vue 活动主题图标** — 暂时保留 Emoji（低优先级），但应在 `eventThemeMap` 中加注释标记为待替换:

```js
// TODO: 替换为 SVG 图标
{ keywords: ['招聘'], gradient: '...', icon: '💼', ... },
```

---

### 9. 点赞/收藏图标混淆

**文件**: `ForumPostDetail.vue:48-53`

**问题**: 点赞和收藏都使用 `<Star />` 图标。

**修复方案**:

```html
<!-- 修改前 -->
<span class="stat-item" @click="handleLike">
  <el-icon class="stat-icon" :class="{ liked: isLiked }"><Star /></el-icon>
  <span class="stat-text">{{ likeCount }}</span>
</span>
<span class="stat-item" @click="handleFavorite">
  <el-icon class="stat-icon" :class="{ favorited: isFavorited }"><Star /></el-icon>
  <span class="stat-text">{{ favoriteCount }}</span>
</span>

<!-- 修改后 — 收藏改用 Collection 或 Bookmark -->
<span class="stat-item" @click="handleLike">
  <el-icon class="stat-icon" :class="{ liked: isLiked }"><Star /></el-icon>
  <span class="stat-text">{{ likeCount }}</span>
</span>
<span class="stat-item" @click="handleFavorite">
  <el-icon class="stat-icon" :class="{ favorited: isFavorited }"><Collection /></el-icon>
  <span class="stat-text">{{ favoriteCount }}</span>
</span>
```

**script 部分** — 添加 import:

```js
import { ChatDotRound, Star, View, ChatLineSquare, Collection } from '@element-plus/icons-vue'
```

---

## P2 Medium — 建议修复

### 10. 间距不一致

**修复方案**:

**variables.css** — 新增 tab 间距 token:

```css
:root {
  --gap-tab: 6px;      /* 分类标签间距 */
  --gap-card: 12px;    /* 卡片列表间距 */
}
```

**各页面统一修改**:

| 文件 | 选择器 | 修改前 | 修改后 |
|------|--------|--------|--------|
| `ForumSquare.vue` | `.post-list` gap | `8px` | `var(--gap-card)` |
| `Events.vue` | `.filter-tabs` gap | `2px` | `var(--gap-tab)` |
| `LostFound.vue` | `.filter-tabs` gap | `2px` | `var(--gap-tab)` |
| `News.vue` | `.category-tabs` gap | `2px` | `var(--gap-tab)` |
| `Marketplace.vue` | `.category-tabs` gap | `2px` | `var(--gap-tab)` |

---

### 11. 移动端会话列表过窄

**文件**: `Messages.vue:632`

**问题**: 80px 仅够显示头像。

**修复方案**:

```css
/* 修改前 */
@media (max-width: 767px) {
  .conversation-panel {
    width: 80px;
  }
  .conv-info {
    display: none;
  }
}

/* 修改后 — 会话列表改为全宽抽屉式 */
@media (max-width: 767px) {
  .chat-layout {
    flex-direction: column;
    height: calc(100vh - 120px);
  }

  .conversation-panel {
    width: 100%;
    max-height: 40vh;
    border-right: none;
    border-bottom: 1px solid var(--color-border);
  }

  .conv-info {
    display: flex;  /* 恢复显示 */
  }

  .conversation-item {
    padding: var(--space-md) var(--space-lg);
  }

  .chat-panel {
    min-height: 0;
    flex: 1;
  }
}
```

> 备选方案: 会话列表默认隐藏，点击"会话列表"按钮弹出 bottom sheet。

---

### 12. 骨架屏已定义但未使用

**问题**: `common.css` 定义了 `.skeleton` 系列样式，但所有页面用 `v-loading` 遮罩。

**修复方案** — 以 ForumSquare.vue 为例:

```html
<!-- 替换 v-loading 为骨架屏 -->
<div class="post-list">
  <!-- 加载中: 骨架屏 -->
  <template v-if="loading">
    <div v-for="i in 5" :key="i" class="post-card skeleton-card">
      <div class="post-left-bar skeleton" style="width:3px"></div>
      <div class="post-body">
        <div class="skeleton skeleton-text" style="width:80px;height:16px"></div>
        <div class="skeleton skeleton-title" style="margin-top:8px"></div>
        <div class="skeleton skeleton-text" style="width:90%"></div>
        <div class="skeleton skeleton-text" style="width:60%"></div>
        <div style="display:flex;gap:8px;margin-top:12px">
          <div class="skeleton skeleton-avatar" style="width:26px;height:26px"></div>
          <div class="skeleton skeleton-text" style="width:60px"></div>
        </div>
      </div>
    </div>
  </template>

  <!-- 加载完成: 实际内容 -->
  <template v-else>
    <!-- 原有帖子列表 -->
  </template>
</div>
```

**对应 CSS**:

```css
.skeleton-card {
  pointer-events: none;
  animation: none;
  border-color: var(--color-border-light);
}
```

> 注: 此改动较大，建议逐页面推进，优先改 ForumSquare（首屏）。

---

### 13. 空状态缺少行动引导

**修复方案** — 给每个空状态添加 CTA 按钮:

**Events.vue**:

```html
<div v-if="events.length === 0 && !loading" class="empty-state">
  <img src="/images/empty-data.svg" class="empty-img" alt="暂无活动" />
  <p class="empty-text">暂无活动，快来发布第一个吧！</p>
  <button class="btn-primary" @click="showCreateDialog = true">发布活动</button>
</div>
```

**LostFound.vue**:

```html
<div v-if="items.length === 0 && !loading" class="empty-state">
  <img src="/images/empty-search.svg" class="empty-img" alt="暂无信息" />
  <p class="empty-text">暂无信息，快来发布第一条吧！</p>
  <button class="btn-primary" @click="showCreateDialog = true">发布信息</button>
</div>
```

**News.vue**:

```html
<div v-if="newsList.length === 0 && !loading" class="empty-state">
  <img src="/images/empty-data.svg" class="empty-img" alt="暂无资讯" />
  <p class="empty-text">暂无资讯</p>
  <!-- 资讯由管理员发布，普通用户无 CTA，保持现状即可 -->
</div>
```

**Messages.vue**:

```html
<div v-if="messages.length === 0 && !loadingMessages" class="empty-chat">
  <p class="empty-text">暂无消息，发送第一条吧</p>
</div>
```

---

### 14. 侧边栏卡片样式重复定义

**问题**: `ForumSquare.vue`、`ForumPostDetail.vue`、`common.css` 各有一份侧边栏样式，padding/opacity 不一致。

**修复方案** — 统一使用 `common.css`，删除页面内重复定义:

**common.css** — 确认为唯一来源:

```css
.sidebar-card {
  background: var(--color-surface-1);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-lg);
  margin-bottom: var(--space-md);
  position: relative;
  overflow: hidden;
  box-shadow: var(--shadow-xs);
}

.sidebar-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, var(--color-primary), var(--color-accent));
  opacity: 0.6;
}
```

**ForumSquare.vue** — 删除 `.sidebar-card` 和 `.sidebar-card::before` 的 scoped 定义（约 982-1001 行），改用全局 class。

**ForumPostDetail.vue** — 同上（约 882-901 行），将 `padding: var(--space-xl)` 改为 `var(--space-lg)` 与全局一致。

---

### 15. 深色模式适配问题

**修复方案 A** — Loading mask（已在 P0 #3 中修复）。

**修复方案 B** — 深色模式主色调统一:

```css
/* variables.css — 深色模式主色改为蓝色系而非紫色系 */
[data-theme="dark"] {
  /* 修改前 */
  --color-primary: #6366f1;       /* 靛蓝/紫 */

  /* 修改后 — 蓝色系，与浅色模式色相一致 */
  --color-primary: #60a5fa;       /* 蓝色 */
  --color-primary-dark: #3b82f6;
  --color-primary-hover: #93c5fd;
  --color-primary-light: rgba(96, 165, 250, 0.12);
  --color-primary-glow: rgba(96, 165, 250, 0.25);
}
```

**修复方案 C** — 深色模式层级区分用边框替代阴影:

```css
[data-theme="dark"] {
  /* 阴影在深色背景上不可见，改用亮色微描边 */
  --shadow-xs: 0 0 0 1px rgba(255, 255, 255, 0.05);
  --shadow-sm: 0 0 0 1px rgba(255, 255, 255, 0.08);
  --shadow-md: 0 0 0 1px rgba(255, 255, 255, 0.08), 0 4px 16px rgba(0, 0, 0, 0.4);
  --shadow-lg: 0 0 0 1px rgba(255, 255, 255, 0.08), 0 8px 32px rgba(0, 0, 0, 0.5);
}
```

---

### 16. Heading 层级与可访问性

**修复方案 A** — 添加 skip-link:

**App.vue** template:

```html
<template>
  <a href="#main-content" class="skip-link">跳到主内容</a>
  <router-view v-slot="{ Component, route }">
    <transition name="page" mode="out-in">
      <main id="main-content" :is="Component" :key="route.path" />
    </transition>
  </router-view>
</template>
```

**App.vue** style:

```css
.skip-link {
  position: absolute;
  top: -100px;
  left: var(--space-md);
  background: var(--color-primary);
  color: var(--color-on-primary);
  padding: 8px 16px;
  border-radius: var(--radius-md);
  z-index: 9999;
  font-weight: var(--font-semibold);
  transition: top 0.2s;
}

.skip-link:focus {
  top: var(--space-md);
}
```

**修复方案 B** — icon-btn 添加 aria-label:

```html
<!-- TheNavbar.vue -->
<div class="icon-btn theme-toggle"
     @click="themeStore.toggle()"
     role="button"
     :aria-label="themeStore.theme === 'dark' ? '切换浅色模式' : '切换深色模式'">
  <!-- ... -->
</div>

<div class="icon-btn"
     @click="router.push('/notifications')"
     role="button"
     aria-label="通知">
  <!-- ... -->
</div>

<div class="icon-btn"
     @click="router.push('/messages')"
     role="button"
     aria-label="消息">
  <!-- ... -->
</div>
```

**修复方案 C** — Heading 层级检查:

| 页面 | 当前层级 | 建议修正 |
|------|---------|---------|
| ForumSquare | h1 (hero) → 无 h2 → 无 h3 | hero 改为 `<h1>`，帖子标题改为 `<h2>` |
| ForumPostDetail | h1 (帖子标题) → h3 (回复) | 回复区域改为 `<section>` + `<h2>` |
| Events | h1 → 无层级 | 保持，卡片标题无需 h2 |
| UserProfile | h2 (用户名) → h3 (最近帖子) | 页面顶级应有 h1 |

---

### 17. 树洞页面风格割裂

**问题**: TreeHole 的回复系统是手工 3 层硬编码，点赞是前端模拟，与其他页面不一致。

**修复方案 A** — 回复改用递归组件:

```html
<!-- TreeHole.vue — 替换手工嵌套为 ReplyItem 组件 -->
<ReplyItem
  v-for="reply in replies"
  :key="reply.replyId"
  :reply="reply"
  :depth="0"
  :current-user="userStore.userInfo.userName"
  @reply="replyTo"
/>
```

需要让 `ReplyItem` 支持匿名模式（显示"匿"而非用户名）:

```html
<!-- ReplyItem.vue — 添加匿名 prop -->
<script setup>
const props = defineProps({
  // ...existing props
  anonymous: { type: Boolean, default: false }
})
</script>

<template>
  <div class="avatar-reply" :class="{ 'avatar-reply-small': depth > 0 }">
    {{ anonymous ? '匿' : (reply.userName?.[0] || 'U') }}
  </div>
  <span class="reply-author-name">
    {{ anonymous ? '匿名用户' : reply.userName }}
  </span>
</template>
```

**修复方案 B** — 点赞改用后端 API:

```js
// TreeHole.vue — 替换前端模拟
import { toggleLike, checkLikeStatus } from '@/api/like'

const handleLike = async (post) => {
  try {
    const res = await toggleLike(post.postId, userStore.userInfo.userName)
    if (res.code === 200) {
      post._liked = res.data.isLiked
      post.likeCount = res.data.likeCount
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}
```

---

## P3 Low — 可选优化

### 18. 毛玻璃卡片透明度风险

**文件**: `common.css:5`

**修复方案** — 提升不透明度:

```css
/* 修改前 */
.glass-card {
  background: rgba(255, 255, 255, 0.7);
}

/* 修改后 */
.glass-card {
  background: rgba(255, 255, 255, 0.85);
}

[data-theme="dark"] .glass-card {
  background: rgba(17, 17, 19, 0.85);
}
```

---

### 19. 页面过渡动画方向

**文件**: `App.vue:57-65`

**修复方案**:

```css
/* 修改前 — 进出都用 Y 轴 */
@keyframes pageOut {
  from { opacity: 1; transform: translateY(0); }
  to { opacity: 0; transform: translateY(-4px); }
}

/* 修改后 — 退出更快、更短距离 */
@keyframes pageOut {
  from { opacity: 1; transform: translateY(0); }
  to { opacity: 0; transform: translateY(-2px); }
}

/* 进入保持 */
@keyframes pageIn {
  from { opacity: 0; transform: translateY(6px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 退出时间更短（exit-faster-than-enter 原则） */
.page-leave-active {
  animation: pageOut 0.15s cubic-bezier(0.4, 0, 0.2, 1); /* 原 0.2s */
}
```

---

### 20. 深色模式阴影不可见

已在 [P2 #15 修复方案 C](#15-深色模式适配问题) 中覆盖。

---

## 附录: 修改文件清单

按优先级排序的文件修改顺序:

| 顺序 | 文件 | 涉及问题编号 |
|------|------|-------------|
| 1 | `variables.css` | #1, #2, #4, #5, #6, #10, #15 |
| 2 | `common.css` | #1, #14, #18 |
| 3 | `TheNavbar.vue` | #1, #6, #8, #16 |
| 4 | `App.vue` | #3, #16, #19 |
| 5 | `index.html` | #7 |
| 6 | `ForumPostDetail.vue` | #9, #14, #16 |
| 7 | `ForumSquare.vue` | #10, #12, #14 |
| 8 | `TreeHole.vue` | #1, #8, #17 |
| 9 | `Messages.vue` | #8, #11, #13 |
| 10 | `Events.vue` | #6, #10, #13 |
| 11 | `LostFound.vue` | #6, #10, #13 |
| 12 | `News.vue` | #10 |
| 13 | `UserProfile.vue` | #8 |
| 14 | `stores/theme.js` | #7 |
| 15 | `ReplyItem.vue` | #17 |
