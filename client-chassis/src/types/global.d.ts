/**
 * 全局类型声明文件 — 项目级通用类型
 */

/** 基础对象类型 — 用于替代 Record<string, unknown> */
declare type AnyObject<T = unknown> = Record<string, T>

/** 可为空类型 — 表示值可以是 T 或 null/undefined */
declare type Nullable<T> = T | null | undefined

/** 函数类型 — 通用回调函数签名 */
declare type AnyFunction<R = void, P extends unknown[] = unknown[]> = (...args: P) => R

/** Promise 函数类型 */
declare type PromiseFunction<R = void, P extends unknown[] = unknown[]> = (
  ...args: P
) => Promise<R>

/** 时间段类型 */
declare type TimeRange = [string, string]

/** 键值对列表 */
declare interface KeyValue<K = string, V = string> {
  label: string
  value: K
  extra?: V
}
