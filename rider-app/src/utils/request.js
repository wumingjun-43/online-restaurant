/**
 * HTTP 请求封装（H5 版本 — 使用 fetch）
 */
export function request(options) {
  const { url, method = 'GET', data = {}, params = {}, requireAuth = true } = options
  let fullUrl = '/api' + url
  const paramStr = Object.entries(params)
    .filter(([_, v]) => v !== undefined && v !== null && v !== '')
    .map(([k, v]) => `${encodeURIComponent(k)}=${encodeURIComponent(v)}`)
    .join('&')
  if (paramStr) fullUrl += (url.includes('?') ? '&' : '?') + paramStr

  const header = { 'Content-Type': 'application/json' }
  if (requireAuth) {
    const token = localStorage.getItem('rider_token') || sessionStorage.getItem('rider_token')
    if (token) header['X-Rider-Token'] = token
  }

  const fetchOptions = { method, headers: header }
  if (method !== 'GET' && method !== 'DELETE') fetchOptions.body = JSON.stringify(data)

  return fetch(fullUrl, fetchOptions)
    .then(res => res.json())
    .then(({ code, message, data: responseData }) => {
      if (code === 200) return responseData
      uni.showToast({ title: message || '请求失败' })
      return Promise.reject(new Error(message))
    })
    .catch(err => { uni.showToast({ title: '网络错误' }); return Promise.reject(err) })
}

export function get(url, params = {}) { return request({ url, method: 'GET', params }) }
export function post(url, data = {}) { return request({ url, method: 'POST', data }) }
export function put(url, data = {}) { return request({ url, method: 'PUT', data }) }
export function del(url) { return request({ url, method: 'DELETE' }) }
