/**
 * 全局工具类型
 */

/** 基础对象类型 — 用于替代 Record<string, unknown> */
export type AnyObject<T = unknown> = Record<string, T>

/** 可为空类型 — 表示值可以是 T 或 null/undefined */
export type Nullable<T> = T | null | undefined
