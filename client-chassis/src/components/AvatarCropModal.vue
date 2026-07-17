<template>
  <Teleport to="body">
    <Transition name="fade">
      <div v-if="visible" class="crop-modal" @click.self="handleCancel">
        <div class="crop-modal__panel">
          <header class="crop-modal__header">
            <h3 class="crop-modal__title">裁剪头像</h3>
            <button type="button" class="crop-modal__close" @click="handleCancel">×</button>
          </header>

          <div class="crop-modal__body">
            <div class="crop-frame">
              <div
                ref="viewportRef"
                class="crop-viewport"
                @wheel.prevent="handleWheel"
                @mousedown.prevent="startDrag"
                @mousemove.prevent="onDrag"
                @mouseup.prevent="endDrag"
                @mouseleave.prevent="endDrag"
                @touchstart.prevent="startDrag"
                @touchmove.prevent="onDrag"
                @touchend.prevent="endDrag"
              >
                <div class="image-layer" :style="{
                  '--tx': `${translateX}px`,
                  '--ty': `${translateY}px`,
                  '--scale': scale,
                }">
                  <img v-if="imageUrl" ref="imageRef" :src="imageUrl" alt="待裁剪图片" draggable="false"
                    @load="handleImageLoad" />
                </div>

                <div class="crop-overlay" aria-hidden="true">
                  <div class="crop-square" />
                </div>
              </div>
            </div>

            <div class="crop-toolbar">
              <button type="button" class="toolbar-btn" @click="zoomOut">−</button>
              <span class="zoom-level">{{ Math.round(scale * 100) }}%</span>
              <button type="button" class="toolbar-btn" @click="zoomIn">+</button>
            </div>
          </div>

          <footer class="crop-modal__footer">
            <button type="button" class="modal-btn modal-btn--secondary" @click="handleCancel">
              取消
            </button>
            <button type="button" class="modal-btn modal-btn--primary" @click="handleConfirm">
              确认
            </button>
          </footer>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
import { ref, computed, watch, onUnmounted, nextTick } from 'vue'

interface Props {
  visible: boolean
  file: File | null
}

const props = defineProps<Props>()
const emit = defineEmits<{
  (e: 'update:visible', value: boolean): void
  (e: 'confirm', blob: Blob): void
}>()

const CROP_SIZE = 280
const OUTPUT_SIZE = 512
const MAX_SCALE = 3
const ZOOM_STEP = 0.01

const minScale = computed(() => {
  const { width, height } = naturalSize.value
  if (!width || !height) return 1
  return Math.max(CROP_SIZE / width, CROP_SIZE / height)
})

const imageUrl = ref('')
const viewportRef = ref<HTMLDivElement | null>(null)
const imageRef = ref<HTMLImageElement | null>(null)

const scale = ref(1)
const translateX = ref(0)
const translateY = ref(0)
const naturalSize = ref({ width: 0, height: 0 })

const dragging = ref(false)
const dragStart = ref({ x: 0, y: 0, tx: 0, ty: 0 })

watch(
  () => props.file,
  (file) => {
    if (file) {
      if (imageUrl.value) URL.revokeObjectURL(imageUrl.value)
      imageUrl.value = URL.createObjectURL(file)
    } else {
      reset()
    }
  },
  { immediate: true }
)

onUnmounted(() => {
  if (imageUrl.value) URL.revokeObjectURL(imageUrl.value)
})

function reset() {
  if (imageUrl.value) URL.revokeObjectURL(imageUrl.value)
  imageUrl.value = ''
  scale.value = 1
  translateX.value = 0
  translateY.value = 0
  naturalSize.value = { width: 0, height: 0 }
}

function handleImageLoad() {
  const img = imageRef.value
  if (!img) return

  naturalSize.value = { width: img.naturalWidth, height: img.naturalHeight }

  scale.value = minScale.value
  translateX.value = 0
  translateY.value = 0
}

function handleWheel(event: WheelEvent) {
  const delta = event.deltaY > 0 ? -ZOOM_STEP : ZOOM_STEP
  applyZoom(scale.value + delta)
}

function zoomIn() {
  applyZoom(scale.value + ZOOM_STEP)
}

function zoomOut() {
  applyZoom(scale.value - ZOOM_STEP)
}

function applyZoom(nextScale: number) {
  const clamped = Math.max(minScale.value, Math.min(MAX_SCALE, nextScale))
  scale.value = clamped
  clampTranslate()
}

function startDrag(event: MouseEvent | TouchEvent) {
  dragging.value = true
  const point = getPoint(event)
  dragStart.value = { x: point.x, y: point.y, tx: translateX.value, ty: translateY.value }
}

function onDrag(event: MouseEvent | TouchEvent) {
  if (!dragging.value) return
  const point = getPoint(event)
  translateX.value = dragStart.value.tx + (point.x - dragStart.value.x)
  translateY.value = dragStart.value.ty + (point.y - dragStart.value.y)
  clampTranslate()
}

function endDrag() {
  dragging.value = false
}

function getPoint(event: MouseEvent | TouchEvent): { x: number; y: number } {
  if ('touches' in event && event.touches.length > 0) {
    const touch = event.touches[0]!
    return { x: touch.clientX, y: touch.clientY }
  }
  const mouseEvent = event as MouseEvent
  return { x: mouseEvent.clientX, y: mouseEvent.clientY }
}

function clampTranslate() {
  const { width, height } = naturalSize.value
  if (!width || !height) return

  const displayedWidth = width * scale.value
  const displayedHeight = height * scale.value
  const halfCrop = CROP_SIZE / 2

  const minX = halfCrop - displayedWidth / 2
  const maxX = displayedWidth / 2 - halfCrop
  const minY = halfCrop - displayedHeight / 2
  const maxY = displayedHeight / 2 - halfCrop

  translateX.value = Math.max(minX, Math.min(maxX, translateX.value))
  translateY.value = Math.max(minY, Math.min(maxY, translateY.value))
}

function handleCancel() {
  emit('update:visible', false)
}

function getCroppedBlob(): Promise<Blob | null> {
  return new Promise((resolve) => {
    const img = imageRef.value
    if (!img || !img.complete || !naturalSize.value.width) {
      resolve(null)
      return
    }

    const canvas = document.createElement('canvas')
    canvas.width = OUTPUT_SIZE
    canvas.height = OUTPUT_SIZE
    const ctx = canvas.getContext('2d')
    if (!ctx) {
      resolve(null)
      return
    }

    const { width, height } = naturalSize.value
    const halfCrop = CROP_SIZE / 2
    const sourceSize = CROP_SIZE / scale.value
    const sourceX = width / 2 - (translateX.value + halfCrop) / scale.value
    const sourceY = height / 2 - (translateY.value + halfCrop) / scale.value

    ctx.drawImage(
      img,
      Math.max(0, sourceX),
      Math.max(0, sourceY),
      Math.min(sourceSize, width),
      Math.min(sourceSize, height),
      0, 0, OUTPUT_SIZE, OUTPUT_SIZE,
    )

    // 首选 WebP 0.85（比 JPEG 小 ~40%），降级到 JPEG
    const tryEncode = (mime: string, quality: number) => {
      canvas.toBlob(
        (blob) => {
          if (!blob) { resolve(null); return }
          // 超过 200KB 则降 quality 重试
          if (blob.size > 200 * 1024 && quality > 0.5) {
            tryEncode(mime, quality - 0.15)
          } else {
            resolve(blob)
          }
        },
        mime,
        quality,
      )
    }

    tryEncode('image/webp', 0.85)
  })
}

async function handleConfirm() {
  const blob = await getCroppedBlob()
  if (blob) {
    emit('confirm', blob)
    nextTick(() => {
      emit('update:visible', false)
      reset()
    })
  }
}
</script>

<style scoped>
/* ========== overlay ========== */

.crop-modal {
  position: fixed;
  inset: 0;
  z-index: 200;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-lg);
  background: rgba(0, 0, 0, 0.55);
}

/* ========== panel — card style ========== */

.crop-modal__panel {
  width: 100%;
  max-width: 400px;
  background: var(--color-canvas-elevated);
  border: 1px solid var(--color-hairline);
  border-radius: var(--rounded-md);
  box-shadow: var(--shadow-level-2);
}

/* ========== header ========== */

.crop-modal__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--spacing-md) var(--spacing-lg);
  border-bottom: 1px solid var(--color-hairline);
}

.crop-modal__title {
  font: var(--text-label-sm);
  color: var(--color-ink);
}

.crop-modal__close {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  line-height: 1;
  color: var(--color-mute);
  border-radius: var(--rounded-sm);
  transition: color 0.15s, background 0.15s;
}

.crop-modal__close:hover {
  color: var(--color-ink);
  background: var(--color-hairline-soft);
}

/* ========== body ========== */

.crop-modal__body {
  padding: var(--spacing-lg);
}

/* ========== frame — dashed 外框，头像同款 ========== */

.crop-frame {
  width: fit-content;
  margin: 0 auto;
  padding: 6px;
  border: 1px dashed var(--color-mute);
  border-radius: var(--rounded-md);
}

/* ========== viewport ========== */

.crop-viewport {
  position: relative;
  width: 280px;
  height: 280px;
  overflow: hidden;
  background: var(--color-hairline-soft);
  border-radius: 6px;
  cursor: grab;
  user-select: none;
  touch-action: none;
}

.crop-viewport:active {
  cursor: grabbing;
}

/* ========== image layer ========== */

.image-layer {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%) translate(var(--tx, 0), var(--ty, 0)) scale(var(--scale, 1));
  transform-origin: center center;
}

.image-layer img {
  display: block;
  max-width: none;
  max-height: none;
  user-select: none;
  -webkit-user-drag: none;
}

/* ========== crop frame ========== */

.crop-overlay {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.crop-square {
  position: absolute;
  inset: 0;
  box-shadow: 0 0 0 9999px rgba(0, 0, 0, 0.25);
}

/* ========== toolbar ========== */

.crop-toolbar {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-md);
  margin-top: var(--spacing-md);
}

.toolbar-btn {
  width: 32px;
  height: 32px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font: var(--text-body-md);
  color: var(--color-body);
  background: var(--color-canvas-elevated);
  border: 1px solid var(--color-hairline);
  border-radius: var(--rounded-sm);
  transition: border-color 0.15s, color 0.15s;
}

.toolbar-btn:hover {
  border-color: var(--color-ink);
  color: var(--color-ink);
}

.zoom-level {
  min-width: 48px;
  font: var(--text-mono-eyebrow);
  color: var(--color-mute);
  text-align: center;
}

/* ========== footer ========== */

.crop-modal__footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-sm);
  padding: var(--spacing-md) var(--spacing-lg);
  border-top: 1px solid var(--color-hairline);
}

.modal-btn {
  height: 36px;
  padding: 0 var(--spacing-lg);
  font: var(--text-button-md);
  border-radius: var(--rounded-sm);
  cursor: pointer;
  transition: background 0.15s, border-color 0.15s;
}

.modal-btn--secondary {
  color: var(--color-body);
  background: var(--color-canvas-elevated);
  border: 1px solid var(--color-hairline);
}

.modal-btn--secondary:hover {
  border-color: var(--color-ink);
  color: var(--color-ink);
}

.modal-btn--primary {
  color: var(--color-on-primary);
  background: var(--color-primary);
  border: 1px solid var(--color-primary);
}

.modal-btn--primary:hover {
  background: #000;
}

/* ========== transition ========== */

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* ========== responsive ========== */

@media (max-width: 480px) {
  .crop-modal {
    padding: var(--spacing-md);
    align-items: flex-end;
  }

  .crop-modal__panel {
    max-width: 100%;
  }

  .crop-viewport {
    width: 220px;
    height: 220px;
  }

  .crop-modal__body {
    padding: var(--spacing-md);
  }
}
</style>
