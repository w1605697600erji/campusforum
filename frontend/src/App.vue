<template>
  <a href="#main-content" class="skip-link">跳到主内容</a>
  <router-view v-slot="{ Component, route }">
    <transition name="page" mode="out-in">
      <component :is="Component" :key="route.path" />
    </transition>
  </router-view>
</template>

<script setup>
import { useThemeStore } from '@/stores/theme'
// 初始化主题（设置 data-theme 属性 + localStorage）
useThemeStore()
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Inter', 'PingFang SC', 'Microsoft YaHei', sans-serif;
  font-feature-settings: "calt", "kern", "liga", "ss03";
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  background: var(--color-canvas);
  color: var(--color-text-primary);
  transition: background 0.35s ease, color 0.35s ease;
}

#app {
  width: 100%;
  min-height: 100vh;
}

/* 全局链接 */
a {
  color: var(--color-primary);
  text-decoration: none;
  transition: color 0.2s;
}

a:hover {
  color: var(--color-primary-hover);
}

/* 路由过渡动画 */
.page-enter-active {
  animation: pageIn 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-leave-active {
  animation: pageOut 0.15s cubic-bezier(0.4, 0, 0.2, 1);
}

@keyframes pageIn {
  from { opacity: 0; transform: translateY(6px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes pageOut {
  from { opacity: 1; transform: translateY(0); }
  to { opacity: 0; transform: translateY(-2px); }
}

/* ========= Element Plus 全局覆盖（使用 CSS 变量，自动适配双主题） ========= */

/* 弹窗 */
.el-dialog {
  border-radius: 18px !important;
  overflow: hidden;
  background: var(--color-surface-1) !important;
  border: 1px solid var(--color-border) !important;
  box-shadow: var(--shadow-xl) !important;
}

.el-dialog__header {
  padding: 24px 28px 16px !important;
  border-bottom: 1px solid var(--color-border);
  margin-right: 0 !important;
}

.el-dialog__title {
  font-size: 18px !important;
  font-weight: 700 !important;
  color: var(--color-text-primary) !important;
  letter-spacing: -0.3px;
}

.el-dialog__headerbtn {
  top: 20px !important;
  right: 20px !important;
  width: 32px !important;
  height: 32px !important;
  border-radius: 8px;
  transition: all 0.2s;
}

.el-dialog__headerbtn:hover {
  background: var(--color-surface-2);
}

.el-dialog__headerbtn .el-dialog__close {
  font-size: 18px;
  color: var(--color-text-secondary);
}

.el-dialog__body {
  padding: 24px 28px !important;
}

.el-dialog__footer {
  padding: 16px 28px 24px !important;
  border-top: 1px solid var(--color-border-light);
}

.el-dialog__footer .el-button {
  border-radius: 10px;
  font-weight: 600;
  padding: 10px 24px;
}

.el-dialog__footer .el-button--primary {
  background: var(--color-primary);
  border-color: var(--color-primary);
}

.el-dialog__footer .el-button--primary:hover {
  background: var(--color-primary-hover);
  border-color: var(--color-primary-hover);
}

/* 弹窗内表单 */
.el-dialog .el-form-item__label {
  font-weight: 600;
  color: var(--color-text-primary);
}

.el-dialog .el-input__wrapper,
.el-dialog .el-textarea__inner {
  border-radius: 10px;
  background: var(--color-surface-2) !important;
  border: 1px solid var(--color-border) !important;
  box-shadow: none !important;
  transition: all 0.2s;
  color: var(--color-text-primary) !important;
}

.el-dialog .el-input__wrapper:focus-within,
.el-dialog .el-textarea__inner:focus {
  border-color: var(--color-primary) !important;
  box-shadow: 0 0 0 3px var(--color-primary-light) !important;
}

.el-dialog .el-input__inner,
.el-dialog .el-textarea__inner {
  color: var(--color-text-primary) !important;
}

.el-dialog .el-input__inner::placeholder,
.el-dialog .el-textarea__inner::placeholder {
  color: var(--color-text-placeholder) !important;
}

/* 下拉菜单 */
.el-select-dropdown {
  background: var(--color-surface-1) !important;
  border: 1px solid var(--color-border) !important;
}

.el-select-dropdown__item {
  color: var(--color-text-secondary) !important;
}

.el-select-dropdown__item.hover,
.el-select-dropdown__item:hover {
  background: var(--color-surface-2) !important;
  color: var(--color-text-primary) !important;
}

.el-select-dropdown__item.selected {
  color: var(--color-primary) !important;
}

/* 复选框 */
.el-checkbox__label {
  color: var(--color-text-secondary) !important;
}

.el-checkbox__input.is-checked .el-checkbox__inner {
  background: var(--color-primary);
  border-color: var(--color-primary);
}

/* 消息提示 */
.el-message {
  background: var(--color-surface-1) !important;
  border: 1px solid var(--color-border) !important;
  border-radius: 12px !important;
}

.el-message__content {
  color: var(--color-text-primary) !important;
}

/* Loading */
.el-loading-mask {
  background: rgb(var(--color-canvas-rgb) / 0.8) !important;
}

.el-loading-spinner .circular .path {
  stroke: var(--color-primary) !important;
}

/* 遮罩层 */
.el-overlay {
  backdrop-filter: blur(8px);
  background: rgba(0, 0, 0, 0.4) !important;
}

/* 弹窗入场动画 */
.el-dialog {
  animation: dialogIn 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes dialogIn {
  from {
    opacity: 0;
    transform: translateY(-20px) scale(0.96);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* Skip link - 可访问性 */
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
</style>
