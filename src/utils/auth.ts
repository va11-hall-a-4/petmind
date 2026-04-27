export const PHONE_PATTERN = /^1[3-9]\d{9}$/
export const PASSWORD_PATTERN = /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,20}$/

export type AuthHint = {
  text: string
  type: 'default' | 'success' | 'warning' | 'error'
}

export const normalizePhoneInput = (value: string) => value.replace(/\D/g, '').slice(0, 11)

export const isValidPhone = (phone: string) => PHONE_PATTERN.test(phone)

export const isValidPassword = (password: string) => PASSWORD_PATTERN.test(password)

export const getPhoneHint = (phone: string): AuthHint => {
  if (!phone) {
    return { text: '请输入 11 位中国大陆手机号。', type: 'default' }
  }

  if (phone.length < 11) {
    return { text: `手机号还差 ${11 - phone.length} 位。`, type: 'warning' }
  }

  if (!isValidPhone(phone)) {
    return { text: '手机号格式不正确，请检查号段。', type: 'error' }
  }

  return { text: '手机号格式正确。', type: 'success' }
}

export const getPasswordHint = (password: string): AuthHint => {
  if (!password) {
    return { text: '密码需 6-20 位，至少包含字母和数字。', type: 'default' }
  }

  if (!/^[A-Za-z\d]+$/.test(password)) {
    return { text: '当前仅支持字母和数字组合。', type: 'error' }
  }

  if (!isValidPassword(password)) {
    return { text: '密码需 6-20 位，且必须同时包含字母和数字。', type: 'error' }
  }

  const hasLowercase = /[a-z]/.test(password)
  const hasUppercase = /[A-Z]/.test(password)

  if (password.length >= 12 && hasLowercase && hasUppercase) {
    return { text: '密码强度：强，已满足长度和字符组合要求。', type: 'success' }
  }

  if (password.length >= 8) {
    return { text: '密码强度：中，建议混合大小写字母提升安全性。', type: 'success' }
  }

  return { text: '密码强度：弱，建议增加长度到 8 位以上。', type: 'warning' }
}
