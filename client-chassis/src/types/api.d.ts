/**
 * API 接口相关类型定义
 * 定义前后端交互的数据结构和通用响应格式
 */

/**
 * 统一响应体泛型
 * 所有后端接口返回值都应遵循此格式
 *
 * @template T — 业务数据类型
 */
declare interface ApiResponse<T = unknown> {
  /** 业务状态码，200 表示成功 */
  code: number
  /** 提示信息 */
  message: string
  /** 业务数据 */
  data: T
}

/**
 * 分页请求参数
 */
declare interface PageParams {
  /** 当前页码，从 1 开始 */
  page: number
  /** 每页条数 */
  pageSize: number
  /** 排序字段 */
  sortField?: string
  /** 排序方向 */
  sortOrder?: 'asc' | 'desc'
}

/**
 * 分页响应数据
 *
 * @template T — 列表项类型
 */
declare interface PageResult<T> {
  /** 当前页数据列表 */
  list: T[]
  /** 总条数 */
  total: number
  /** 当前页码 */
  page: number
  /** 每页条数 */
  pageSize: number
}
