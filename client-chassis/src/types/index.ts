/**
 * Types 统一导出入口
 *
 * 使用方式:
 *   import type { ApiResponse, UserInfo, AnyObject } from '@/types'
 */

export type { AnyObject, Nullable } from './global'
export type { ApiResponse, PageParams, PageResult } from './api'
export type { PersistedUserData } from './store'
export type { UserInfo } from './user'
export type * from './auth'
