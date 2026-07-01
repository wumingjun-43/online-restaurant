/**
 * uni-app API Polyfill for H5 debugging
 */
const uni = {
  getStorageSync(key) {
    return localStorage.getItem(key) || sessionStorage.getItem(key) || ''
  },
  setStorageSync(key, val) {
    localStorage.setItem(key, val)
    sessionStorage.setItem(key, val)
  },
  removeStorageSync(key) {
    localStorage.removeItem(key)
    sessionStorage.removeItem(key)
  },
  navigateTo({ url }) { window.location.hash = url },
  redirectTo({ url }) { window.location.hash = url },
  navigateBack(delta = 1) { history.back(delta) },
  switchTab({ url }) { window.location.hash = url },
  showToast({ title, icon = 'none' }) {
    let el = document.getElementById('toast')
    if (!el) {
      el = document.createElement('div')
      el.id = 'toast'
      el.style.cssText = 'position:fixed;top:50%;left:50%;transform:translate(-50%,-50%);background:rgba(0,0,0,.7);color:#fff;padding:16px 24px;border-radius:8px;z-index:9999;font-size:14px;text-align:center;max-width:80vw;pointer-events:none;transition:opacity .3s;'
      document.body.appendChild(el)
    }
    el.textContent = title
    el.style.opacity = '1'
    clearTimeout(el._timer)
    el._timer = setTimeout(() => { el.style.opacity = '0' }, 2000)
  },
  showModal({ title, content, success }) {
    const ok = confirm(`${title}\n\n${content}`)
    if (success) success({ confirm: ok, cancel: !ok })
  },
  chooseImage({ count = 9, success }) {
    const input = document.createElement('input')
    input.type = 'file'; input.multiple = true; input.accept = 'image/*'
    input.onchange = (e) => {
      const files = Array.from(e.target.files).slice(0, count)
      success({ tempFilePaths: files.map(f => URL.createObjectURL(f)) })
    }
    input.click()
  },
  makePhoneCall({ phoneNumber }) { window.location.href = `tel:${phoneNumber}` },
  openLocation({ latitude, longitude, name, address }) {
    window.open(`https://uri.amap.com/marker?position=${longitude},${latitude}&name=${name}&address=${address}`, '_blank')
  },
  getSystemInfoSync() { return { screenWidth: window.innerWidth, screenHeight: window.innerHeight, platform: 'h5' } },
}
window.uni = uni
export default uni
