/**
 * HTTP 请求封装（H5 版本 — 使用 fetch 替代 uni.request）
 */
import { BASE_URL } from './constants.js'

function getToken() {
  return sessionStorage.getItem('user_token') || localStorage.getItem('user_token') || ''
}
function getUserId() {
  return sessionStorage.getItem('user_id') || localStorage.getItem('user_id') || ''
}
function showToast(msg) {
  // 简单的 toast 实现
  let el = document.getElementById('toast')
  if (!el) {
    el = document.createElement('div')
    el.id = 'toast'
    el.style.cssText = 'position:fixed;top:50%;left:50%;transform:translate(-50%,-50%);background:rgba(0,0,0,.7);color:#fff;padding:16px 24px;border-radius:8px;z-index:9999;font-size:14px;pointer-events:none;transition:opacity .3s;'
    document.body.appendChild(el)
  }
  el.textContent = msg
  el.style.opacity = '1'
  clearTimeout(el._timer)
  el._timer = setTimeout(() => { el.style.opacity = '0' }, 2000)
}

export function request(options) {
  const { url, method = 'GET', data = {}, params = {}, requireAuth = true } = options

  let fullUrl = BASE_URL + url
  const paramStr = Object.entries(params)
    .filter(([_, v]) => v !== undefined && v !== null && v !== '')
    .map(([k, v]) => `${encodeURIComponent(k)}=${encodeURIComponent(v)}`)
    .join('&')
  if (paramStr) fullUrl += (url.includes('?') ? '&' : '?') + paramStr

  const header = { 'Content-Type': 'application/json' }
  if (requireAuth) {
    const token = getToken()
    const userId = getUserId()
    if (token) header['Authorization'] = `Bearer ${token}`
    if (userId) header['X-User-Id'] = userId
  }

  const fetchOptions = { method, headers: header }
  if (method !== 'GET' && method !== 'DELETE') {
    fetchOptions.body = JSON.stringify(data)
  }

  return fetch(fullUrl, fetchOptions)
    .then(res => res.json())
    .then(({ code, message, data: responseData }) => {
      if (code === 200) return responseData
      showToast(message || '请求失败')
      return Promise.reject(new Error(message))
    })
    .catch(err => {
      showToast(err.message || '网络错误')
      return Promise.reject(err)
    })
}

export function get(url, params = {}) { return request({ url, method: 'GET', params }) }
export function post(url, data = {}) { return request({ url, method: 'POST', data }) }
export function put(url, data = {}) { return request({ url, method: 'PUT', data }) }
export function del(url) { return request({ url, method: 'DELETE' }) }
