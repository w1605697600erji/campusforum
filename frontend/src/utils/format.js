/**
 * 相对时间格式化
 */
export function formatTime(time) {
  if (!time) return ''
  const now = new Date()
  const target = new Date(time)
  const diff = now - target

  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour

  if (diff < minute) return '刚刚'
  if (diff < hour) return Math.floor(diff / minute) + '分钟前'
  if (diff < day) return Math.floor(diff / hour) + '小时前'
  if (diff < 7 * day) return Math.floor(diff / day) + '天前'
  return target.toLocaleDateString('zh-CN')
}

/**
 * 完整日期格式化
 */
export function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

/**
 * 完整日期时间格式化
 */
export function formatDateTime(time) {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

/**
 * 获取分类标签样式类
 */
export function getTagClass(category) {
  const map = { '学习': 'tag-rose', '生活': 'tag-amber', '技术': 'tag-blue', '二手': 'tag-jade' }
  return map[category] || 'tag-rose'
}

/**
 * 获取分类卡片样式类
 */
export function getCategoryClass(category) {
  const map = { '学习': 'post-rose', '生活': 'post-amber', '技术': 'post-blue', '二手': 'post-jade' }
  return map[category] || 'post-rose'
}

/**
 * 获取头像样式类
 */
export function getAvatarClass(category) {
  const map = { '学习': 'avatar-rose', '生活': 'avatar-amber', '技术': 'avatar-blue', '二手': 'avatar-jade' }
  return map[category] || 'avatar-rose'
}

/**
 * 获取角色文本
 */
export function getRoleText(role) {
  const map = { 'admin': '管理员', 'boss': '超级管理员', 'user': '普通用户' }
  return map[role] || '未知'
}
