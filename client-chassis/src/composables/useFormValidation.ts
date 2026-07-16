/**
 * 表单验证工具 composable
 *
 * 提供跨页面复用的表单触碰标记和错误展示逻辑
 *
 * 使用方式:
 *   import { showFieldError, markTouched } from '@/composables/useFormValidation'
 */
import type { FieldErrors } from '@/types'

/**
 * 获取字段的错误信息（仅在已触碰时展示）
 * 用于模板中 v-if / v-text 绑定，实现"点了再报错"的交互
 *
 * @param touched - 字段触碰状态对象
 * @param errors  - 计算属性生成的错误集合
 * @param field   - 当前字段名
 * @returns 错误文案，未触碰或无错误时返回 undefined
 */
export function showFieldError<T extends object>(
  touched: Record<keyof T, boolean>,
  errors: FieldErrors<T>,
  field: keyof T
): string | undefined {
  return touched[field] ? errors[field] : undefined
}

/**
 * 标记字段已被触碰
 * 在 @blur 事件中调用，触发该字段的错误展示
 *
 * @param touched - 字段触碰状态对象（reactive）
 * @param field   - 当前字段名
 */
/**
 * 标记所有字段已被触碰
 * 在表单提交时调用，一次性展示全部校验错误
 *
 * @param touched - 字段触碰状态对象（reactive）
 */
export function touchAll<T extends object>(touched: Record<keyof T, boolean>): void {
  for (const key in touched) {
    touched[key] = true
  }
}

export function markTouched<T extends object>(
  touched: Record<keyof T, boolean>,
  field: keyof T
): void {
  touched[field] = true
}
