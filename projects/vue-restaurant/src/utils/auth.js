// 📁 src/utils/auth.js
// 全局用户身份与登录状态管理模块

export function getLoggedUser() {
  try {
    const user = JSON.parse(localStorage.getItem('loggedInUser') || '{}')
    return {
      id: user.id || null,
      username: user.username || '',
      role: user.role || '',
      token: user.token || ''
    }
  } catch (err) {
    console.error('⚠️ 无法解析 loggedInUser:', err)
    return { id: null, username: '', role: '', token: '' }
  }
}

// ✅ 是否已登录
export function isLoggedIn() {
  const user = getLoggedUser()
  return !!user.id
}

// ✅ 判断角色
export function isCustomer() {
  const user = getLoggedUser()
  return user.role === 'customer'
}

export function isRestaurant() {
  const user = getLoggedUser()
  return user.role === 'restaurant'
}

// ✅ 保存用户信息（登录成功时调用）
export function saveLoggedUser(userData) {
  localStorage.setItem('loggedInUser', JSON.stringify(userData))
  localStorage.setItem('token', userData.token || '')
  localStorage.setItem('role', userData.role || '')
}

// ✅ 登出（清空 localStorage）
export function logout() {
  localStorage.removeItem('loggedInUser')
  localStorage.removeItem('token')
  localStorage.removeItem('role')
  localStorage.removeItem('selectedRestaurant')
  localStorage.removeItem('selectedRestaurantId')
}
