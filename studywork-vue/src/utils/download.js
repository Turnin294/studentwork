import { ElMessage } from 'element-plus'

const EXCEL_MIME = 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'

const getBlobText = (blob) => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(reader.result || '')
    reader.onerror = reject
    reader.readAsText(blob)
  })
}

const tryReadErrorMessage = async (blob) => {
  const contentType = blob.type || ''
  if (!contentType.includes('json') && !contentType.includes('text')) {
    return ''
  }

  const text = await getBlobText(blob)
  if (!text) return ''

  try {
    const data = JSON.parse(text)
    return data.message || data.msg || data.error || text
  } catch {
    return text
  }
}

export const downloadExcel = async (data, filename) => {
  const blob = data instanceof Blob ? data : new Blob([data], { type: EXCEL_MIME })
  const errorMessage = await tryReadErrorMessage(blob)

  if (errorMessage) {
    ElMessage.error(errorMessage)
    throw new Error(errorMessage)
  }

  if (!blob.size) {
    const message = '导出文件为空'
    ElMessage.error(message)
    throw new Error(message)
  }

  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
}
