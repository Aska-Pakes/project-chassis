/** 用户信息 */
export interface UserInfo {
  /** 用户唯一 ID */
  id: number | string
  /** 用户名 */
  username: string
  /** 用户昵称/显示名 */
  nickname: string
  /** 头像 URL */
  avatar?: string
  /** 邮箱 */
  email?: string
  /** 手机号 */
  phone?: string
  /** 角色列表 */
  roles: string[]
  /** 权限标识列表（粒度更细的按钮级权限） */
  permissions: string[]
}
