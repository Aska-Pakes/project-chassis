/**
 * 全局工具类型
 */

/** 基础对象类型 — 用于替代 Record<string, unknown> */
export type AnyObject<T = unknown> = Record<string, T>
