<template>
  <div class="image-uploader">
    <div class="upload-list">
      <!-- 已上传的图片 -->
      <div v-for="(img, index) in imageList" :key="index" class="upload-item">
        <img :src="getImageUrl(img)" class="upload-preview" />
        <div class="upload-overlay">
          <el-icon class="upload-action" @click="handlePreview(index)"><ZoomIn /></el-icon>
          <el-icon class="upload-action upload-action-delete" @click="handleRemove(index)"><Delete /></el-icon>
        </div>
      </div>

      <!-- 上传按钮 -->
      <div
        v-if="imageList.length < limit"
        class="upload-trigger"
        @click="triggerInput"
        @dragover.prevent
        @drop.prevent="handleDrop"
      >
        <el-icon class="upload-icon"><Plus /></el-icon>
        <span class="upload-text">{{ placeholder }}</span>
      </div>
    </div>

    <input
      ref="fileInput"
      type="file"
      :accept="accept"
      :multiple="multiple"
      style="display: none"
      @change="handleFileChange"
    />

    <!-- 图片预览 -->
    <el-dialog v-model="previewVisible" title="图片预览" width="600px" append-to-body>
      <img :src="previewUrl" style="width: 100%; border-radius: 8px;" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, ZoomIn, Delete } from '@element-plus/icons-vue'
import { uploadFile } from '@/api/file'

const props = defineProps({
  modelValue: { type: [String, Array], default: '' },
  multiple: { type: Boolean, default: false },
  limit: { type: Number, default: 9 },
  accept: { type: String, default: 'image/jpeg,image/png,image/gif,image/webp' },
  placeholder: { type: String, default: '上传图片' }
})

const emit = defineEmits(['update:modelValue'])

const fileInput = ref(null)
const previewVisible = ref(false)
const previewUrl = ref('')
const imageList = computed(() => {
  if (!props.modelValue) return []
  if (Array.isArray(props.modelValue)) return [...props.modelValue]
  return props.modelValue ? [props.modelValue] : []
})

const getImageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return path
}

const triggerInput = () => {
  fileInput.value.click()
}

const handleFileChange = async (e) => {
  const files = Array.from(e.target.files)
  if (!files.length) return
  await uploadFiles(files)
  e.target.value = ''
}

const handleDrop = async (e) => {
  const files = Array.from(e.dataTransfer.files).filter(f => f.type.startsWith('image/'))
  if (!files.length) return
  await uploadFiles(files)
}

const uploadFiles = async (files) => {
  const remaining = props.limit - imageList.value.length
  const toUpload = files.slice(0, remaining)
  if (toUpload.length < files.length) {
    ElMessage.warning(`最多上传 ${props.limit} 张图片`)
  }

  const newPaths = []

  for (const file of toUpload) {
    if (file.size > 5 * 1024 * 1024) {
      ElMessage.error(`${file.name} 超过 5MB 限制`)
      continue
    }
    try {
      const res = await uploadFile(file)
      if (res.code === 200) {
        newPaths.push(res.data.fileUrl)
      }
    } catch (e) {
      // 错误已由拦截器处理
    }
  }

  if (newPaths.length > 0) {
    if (props.multiple) {
      emit('update:modelValue', [...imageList.value, ...newPaths])
    } else {
      emit('update:modelValue', newPaths[0])
    }
  }
}

const handleRemove = (index) => {
  if (props.multiple) {
    const newList = [...imageList.value]
    newList.splice(index, 1)
    emit('update:modelValue', newList)
  } else {
    emit('update:modelValue', '')
  }
}

const handlePreview = (index) => {
  previewUrl.value = getImageUrl(imageList.value[index])
  previewVisible.value = true
}
</script>

<style scoped>
.image-uploader {
  width: 100%;
}

.upload-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.upload-item {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
  border: 1px solid var(--color-border, #27272a);
}

.upload-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  opacity: 0;
  transition: opacity 0.2s;
}

.upload-item:hover .upload-overlay {
  opacity: 1;
}

.upload-action {
  color: var(--color-on-primary);
  font-size: 18px;
  cursor: pointer;
  transition: transform 0.2s;
}

.upload-action:hover {
  transform: scale(1.2);
}

.upload-action-delete:hover {
  color: #f56c6c;
}

.upload-trigger {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  border: 2px dashed var(--color-border, #d4c8b8);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  cursor: pointer;
  transition: all 0.2s;
  background: var(--color-surface-2);
}

.upload-trigger:hover {
  border-color: var(--color-primary, #6366f1);
  background: var(--color-surface-3, #1f1f23);
}

.upload-icon {
  font-size: 24px;
  color: var(--color-text-secondary, #999);
}

.upload-text {
  font-size: 12px;
  color: var(--color-text-secondary, #999);
}
</style>
