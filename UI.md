# 晨光 — 校园论坛设计系统

> Chén Guāng Design System v1.0
> 清晨第一缕光落在书页上的温度。暖色画布、朱砂一点、杂志排版。

---

## 设计哲学

### 一、暖纸为底
彻底抛弃深色画布。用陈年书页般的暖色调——#faf6f0，不是冷白，不是灰白，是带有微弱黄调的纸张色。所有表面色保持暖色温，让界面像一本翻开的杂志。

### 二、朱砂落印
朱砂红 #c03a2b 是唯一的高饱和强调色，取自传统印章。只用在：品牌标识、关键 CTA、焦点状态、左侧装饰条。一个视口内不超过 3 处。

### 三、粗细对撞
标题用 800（极粗），正文用 400，辅助用 300。同一字号下，字重差异就是视觉层级。标题像杂志封面的粗体大字，正文像内页的舒适阅读。

---

## 色彩系统

### 画布与表面

| Token | 色值 | 用途 |
|-------|------|------|
| `--canvas` | `#faf6f0` | 页面最底层背景 |
| `--surface-card` | `#ffffff` | 卡片、表单区 |
| `--surface-hover` | `#f5f0e8` | hover 状态背景 |
| `--surface-pressed` | `#ede8df` | active/pressed 状态 |
| `--border-light` | `#e8e0d4` | 细分割线、卡片边框 |
| `--border-medium` | `#d4c8b8` | 输入框边框、强调边框 |

### 文字

| Token | 色值 | 用途 |
|-------|------|------|
| `--text-primary` | `#1a1612` | 标题、正文 |
| `--text-secondary` | `#6b5e52` | 辅助文字、时间戳 |
| `--text-muted` | `#a09488` | 禁用、极弱文字 |
| `--text-on-accent` | `#ffffff` | 按钮上的文字 |

### 强调色

| Token | 色值 | 用途 |
|-------|------|------|
| `--accent` | `#c03a2b` | 主强调：CTA、品牌、焦点 |
| `--accent-hover` | `#a83224` | hover 深化 |
| `--accent-light` | `rgba(192,58,43,0.08)` | 背景强调 |
| `--jade` | `#2a9d6e` | 链接、成功态、普通用户 |
| `--amber` | `#c8842a` | 分类标签（生活）、超级管理员 |
| `--rose` | `#b84060` | 分类标签（学习）、管理员 |
| `--blue` | `#3a7abd` | 分类标签（技术） |

### 分类标签配色

| 分类 | 颜色 | 色值 |
|------|------|------|
| 学习 | 玫瑰 | `#b84060` |
| 生活 | 琥珀 | `#c8842a` |
| 技术 | 靛蓝 | `#3a7abd` |
| 二手 | 翠绿 | `#2a9d6e` |

---

## 字体系统

### 字体栈

```css
font-family: 'Inter', 'PingFang SC', 'Microsoft YaHei', sans-serif;
```

### OpenType 特性

```css
font-feature-settings: "calt", "kern", "liga", "ss03";
```

### 字重层级

| 用途 | 字重 | 说明 |
|------|------|------|
| 封面标题 | 800 | 极粗，杂志封面感 |
| 章节标题 | 700 | 清晰有力 |
| 正文 | 400 | 阅读舒适 |
| 按钮 | 600 | 紧凑有力 |
| 辅助文字 | 300 | 轻盈退后 |
| 标签 | 700 | 大写，紧凑 |

### 字号阶梯

```
11px — 角标、微标签
12px — 辅助文字、大写标签
13px — 正文小号、导航
14px — 正文默认
16px — 小标题
18px — 帖子标题
20px — 导航品牌
24px — 欢迎标题
28px — 表单标题
32px — 页面标题
64px — 品牌展示字
```

### 字距

| 用途 | letter-spacing |
|------|----------------|
| 品牌展示 (64px) | -3px |
| 封面标题 (32px) | -1.5px |
| 帖子标题 (18px) | -0.5px |
| 正文 (14px) | 0 |
| 大写标签 (11-12px) | +1.5px |

---

## 间距系统

```
4px  — 微间距
8px  — 紧凑间距
12px — 小间距
16px — 默认间距
20px — 卡片内边距
24px — 中间距
32px — 大间距
48px — 超大间距
64px — 巨间距
96px — 极限留白
```

---

## 圆角系统

```
4px  — 标签、小按钮
8px  — 输入框、普通按钮
12px — 卡片、面板
9999px — pill 按钮（主 CTA 专用）
```

主按钮用 pill 形（9999px），其他元素用 4/8/12px。pill 按钮是本系统的签名几何。

---

## 阴影系统

浅色模式下阴影是主要的深度表达方式：

| 级别 | 值 | 用途 |
|------|-----|------|
| shadow-sm | `0 1px 3px rgba(26,22,18,0.06)` | 卡片默认 |
| shadow-md | `0 4px 12px rgba(26,22,18,0.08)` | 卡片 hover、下拉 |
| shadow-lg | `0 8px 24px rgba(26,22,18,0.12)` | 模态框、弹窗 |

阴影带暖色调（rgba 使用 `#1a1612` 的 RGB 值），不是冷灰。

---

## 边框系统

```css
/* 标准边框 */
border: 1px solid var(--border-light);  /* #e8e0d4 */

/* 强调边框 */
border: 1px solid var(--border-medium);  /* #d4c8b8 */

/* 焦点边框 */
border-color: var(--accent);
box-shadow: 0 0 0 3px var(--accent-light);
```

---

## 左侧装饰条

签名视觉元素。用于帖子卡片、欢迎卡片、公告卡片。

```css
border-left: 3px solid var(--accent);  /* #c03a2b */
```

使用规则：
- 只出现在内容卡片的左侧
- 宽度 3px，颜色朱砂红
- 配合 padding-left: 20px 使用
- 一个卡片最多一条装饰条

---

## 组件规范

### 导航栏

```
位置: sticky, top: 0, z-index: 100
背景: var(--surface-card)  #ffffff
高度: 56px
最大宽度: 1120px
内边距: 0 48px
底边: 1px solid var(--border-light)
阴影: 0 1px 3px rgba(26,22,18,0.06)
```

不用渐变线。导航栏用阴影与内容区分。

### 卡片

```
背景: var(--surface-card)  #ffffff
边框: 1px solid var(--border-light)
圆角: 12px
内边距: 20px 24px
阴影: shadow-sm
hover: shadow-md
```

帖子卡片额外有：
```
左侧装饰条: 3px solid var(--accent)
```

### 主按钮（pill）

```
背景: var(--accent)  #c03a2b
文字: var(--text-on-accent)  #ffffff
圆角: 9999px (pill)
字重: 600
字距: 0.5px
内边距: 10px 24px
hover: background → var(--accent-hover)
active: transform scale(0.97)
禁用: opacity 0.5
```

### 次要按钮

```
背景: transparent
文字: var(--text-primary)
边框: 1px solid var(--border-medium)
圆角: 8px
hover: background → var(--surface-hover), border-color → var(--accent)
```

### 输入框

```
背景: var(--surface-card)  #ffffff
边框: 1px solid var(--border-medium)
圆角: 8px
内边距: 10px 16px
文字: var(--text-primary)
placeholder: var(--text-muted)
hover: border-color → var(--accent)
focus: border-color → var(--accent) + box-shadow 光晕
```

### 分类标签

```
字重: 700
字号: 11px
字距: 1.5px
文字变换: uppercase
圆角: 4px
内边距: 3px 10px
背景: (对应颜色 10% opacity)
文字: (对应颜色)
无边框
```

### 角色标签

| 角色 | 颜色 | 背景 |
|------|------|------|
| user | `#2a9d6e` | `rgba(42,157,110,0.1)` |
| admin | `#b84060` | `rgba(184,64,96,0.1)` |
| boss | `#c8842a` | `rgba(200,132,42,0.1)` |

### 帖子卡片

```
背景: var(--surface-card)
边框: 1px solid var(--border-light)
左侧装饰条: 3px solid var(--accent)
圆角: 12px
内边距: 20px 24px (左侧已有装饰条, 不额外加 padding)
阴影: shadow-sm
hover: shadow-md
```

### 时间轴

本系统的帖子列表**不用**竖线时间轴。改用卡片堆叠 + 左侧装饰条，更简洁。

帖子之间间距 16px，每张卡片独立，左侧朱砂红装饰条暗示时间流向。

### 用户信息卡

```
头像: 56px, 圆形, shadow-sm
统计: 水平排列, 间距 24px
数字: 字重 800, 字号 20px, 字距 -0.5px
标签: 字号 11px, var(--text-secondary)
```

---

## 页面布局

### 登录页 / 注册页

```
全屏居中布局（不是左右分割）:
├── 背景: var(--canvas)  #faf6f0
├── 居中卡片: max-width 420px
│   ├── 品牌标题: "校园论坛", 32px, weight 800, -1.5px 字距
│   ├── 品牌副标题: 14px, var(--text-secondary)
│   ├── 朱砂红装饰分隔线: 40px 宽, 3px 高, 圆角
│   ├── 表单: 输入框按规范
│   ├── 主按钮: pill 形
│   ├── 分隔线: 文字 + 细线
│   └── 底部链接: 翡翠绿
└── 底部品牌: 64px 竖排"校园论坛", weight 300, var(--text-muted)

响应式 (< 768px): 卡片铺满, 减小内边距
```

与之前设计的核心区别：
- **不是左右分屏**，是全屏居中卡片
- 品牌展示放在底部作为背景装饰，不抢夺表单焦点
- 用阴影而不是边框区分层级

### 首页

```
最大宽度: 1120px
内边距: 32px 48px
两栏布局: gap 32px
├── 左栏: post-feed (flex: 1)
│   ├── 发帖按钮 (pill, 朱砂红) + 分类标签栏
│   ├── 欢迎卡片 (白底, 左侧朱砂红装饰条)
│   └── 帖子卡片列表 (每张有左侧装饰条)
└── 右栏: sidebar (width 280px)
    ├── 用户信息卡
    ├── 热门话题
    ├── 公告栏
    └── 论坛统计

响应式 (< 1023px): 隐藏侧边栏
响应式 (< 768px): 缩小内边距
```

---

## 响应式断点

| 断点 | 宽度 | 变化 |
|------|------|------|
| 桌面 | ≥ 1024px | 完整两栏 |
| 平板 | 768-1023px | 隐藏侧边栏 |
| 手机 | < 768px | 单栏, 缩小间距 |

---

## 动效原则

### 过渡

```
默认: transition: all 0.2s ease
颜色: transition: color 0.2s, background-color 0.2s, border-color 0.2s
阴影: transition: box-shadow 0.3s ease
```

### 交互反馈

| 元素 | hover | active |
|------|-------|------|
| 卡片 | shadow-md | — |
| pill 按钮 | accent-hover | scale(0.97) |
| 次要按钮 | border → accent | — |
| 输入框 | border → accent | — |
| 标签 | 背景色加深 | — |

### 禁止

- 不用 transform 做卡片悬浮上升
- 不用 opacity 做文字层级（用字重和颜色）
- 不用旋转动画
- 不用渐变结构线

---

## 与之前设计的核心差异

| 方面 | 旧设计（暗夜编辑室/墨潮） | 新设计（晨光） |
|------|--------------------------|---------------|
| 画布 | #050505 / #080808 深黑 | #faf6f0 暖纸白 |
| 文字 | #f0f0f0 / #e8e4df 浅色 | #1a1612 深色 |
| 强调色 | 紫→青渐变线 | 朱砂红纯色 |
| 登录页 | 左右分屏 | 全屏居中卡片 |
| 帖子列表 | 时间轴竖线+圆点 | 卡片+左侧装饰条 |
| 主按钮 | 白底+渐变底边 | pill 形朱砂红 |
| 深度表达 | 表面色阶梯+边框 | 阴影 |
| 结构线 | 渐变底线 | 左侧装饰条 |
| 字重 | 200 极细标题 | 800 极粗标题 |

---

## 设计检查清单

- [ ] 背景色是否为暖色调（不是冷白）？
- [ ] 文字最深是否为 `#1a1612`（不是纯黑）？
- [ ] 强调色是否只出现在关键位置？
- [ ] 主按钮是否为 pill 形？
- [ ] 帖子卡片是否有左侧装饰条？
- [ ] 阴影是否带暖色调？
- [ ] 登录页是否为居中卡片布局？
- [ ] 标题字重是否为 700-800？
