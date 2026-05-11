import { defineStore } from 'pinia'
import { ref, watch } from 'vue'

const STORAGE_KEY = 'campusforum-theme'

function getInitialTheme() {
  const saved = localStorage.getItem(STORAGE_KEY)
  if (saved === 'dark' || saved === 'light') return saved
  // 默认跟随系统
  if (window.matchMedia?.('(prefers-color-scheme: dark)').matches) return 'dark'
  return 'light'
}

export const useThemeStore = defineStore('theme', () => {
  const theme = ref(getInitialTheme())

  function applyTheme(value) {
    document.documentElement.setAttribute('data-theme', value)
    // 动态更新 theme-color meta 标签
    const meta = document.querySelector('meta[name="theme-color"]')
    if (meta) {
      meta.setAttribute('content', value === 'dark' ? '#09090b' : '#f8fafc')
    }
  }

  // 初始化时立即应用
  applyTheme(theme.value)

  // 监听变化，写入 DOM 和 localStorage
  watch(theme, (value) => {
    applyTheme(value)
    localStorage.setItem(STORAGE_KEY, value)
  })

  function toggle() {
    theme.value = theme.value === 'dark' ? 'light' : 'dark'
  }

  function setTheme(value) {
    theme.value = value
  }

  return { theme, toggle, setTheme }
})
