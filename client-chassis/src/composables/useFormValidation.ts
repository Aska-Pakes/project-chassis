/**
 * 表单验证工具 composable
 *
 * 提供跨页面复用的表单触碰标记逻辑
 *
 * 使用方式:
 *   import { touchAll } from '@/composables/useFormValidation'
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
