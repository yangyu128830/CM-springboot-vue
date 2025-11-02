/**
 * 数据导出工具函数
 */

// 导出为CSV格式
export function exportToCSV(data, filename, headers = null) {
  if (!data || data.length === 0) {
    throw new Error('没有数据可以导出')
  }

  let csvContent = ''

  // 如果没有提供表头，尝试从数据中提取
  if (!headers) {
    headers = Object.keys(data[0])
  }

  // 添加表头
  csvContent += headers.join(',') + '\n'

  // 添加数据行
  data.forEach(row => {
    const values = headers.map(header => {
      const value = row[header]
      // 处理包含逗号或引号的值
      if (typeof value === 'string' && (value.includes(',') || value.includes('"'))) {
        return '"' + value.replace(/"/g, '""') + '"'
      }
      return value || ''
    })
    csvContent += values.join(',') + '\n'
  })

  // 下载文件
  downloadFile(csvContent, filename + '.csv', 'text/csv')
}

// 导出为Excel格式
export function exportToExcel(data, filename, headers = null) {
  if (!data || data.length === 0) {
    throw new Error('没有数据可以导出')
  }

  // 如果没有提供表头，尝试从数据中提取
  if (!headers) {
    headers = Object.keys(data[0])
  }

  let excelContent = '<table><thead><tr>'

  // 添加表头
  headers.forEach(header => {
    excelContent += `<th>${header}</th>`
  })
  excelContent += '</tr></thead><tbody>'

  // 添加数据行
  data.forEach(row => {
    excelContent += '<tr>'
    headers.forEach(header => {
      const value = row[header] || ''
      excelContent += `<td>${value}</td>`
    })
    excelContent += '</tr>'
  })
  excelContent += '</tbody></table>'

  // 创建HTML文件
  const htmlContent = `
    <html xmlns:o="urn:schemas-microsoft-com:office:office" xmlns:x="urn:schemas-microsoft-com:office:excel" xmlns="http://www.w3.org/TR/REC-html40">
    <head>
      <meta charset="utf-8" />
      <title>${filename}</title>
    </head>
    <body>
      ${excelContent}
    </body>
    </html>
  `

  downloadFile(htmlContent, filename + '.xls', 'application/vnd.ms-excel')
}

// 导出为JSON格式
export function exportToJSON(data, filename) {
  if (!data || data.length === 0) {
    throw new Error('没有数据可以导出')
  }

  const jsonContent = JSON.stringify(data, null, 2)
  downloadFile(jsonContent, filename + '.json', 'application/json')
}

// 通用下载文件函数
function downloadFile(content, filename, mimeType) {
  const blob = new Blob([content], { type: mimeType })
  const url = window.URL.createObjectURL(blob)

  const link = document.createElement('a')
  link.href = url
  link.download = filename
  link.style.display = 'none'

  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)

  // 释放URL对象
  window.URL.revokeObjectURL(url)
}

// 格式化导出数据
export function formatExportData(data, type) {
  return data.map(item => {
    const formatted = { ...item }

    // 格式化日期字段
    Object.keys(formatted).forEach(key => {
      if (key.toLowerCase().includes('date') || key.toLowerCase().includes('time')) {
        if (formatted[key]) {
          formatted[key] = new Date(formatted[key]).toLocaleString('zh-CN')
        }
      }
    })

    // 格式化状态字段
    if (formatted.status !== undefined) {
      const statusMap = {
        'active': '活跃',
        'inactive': '非活跃',
        'success': '成功',
        'failed': '失败',
        'processing': '处理中'
      }
      formatted.status = statusMap[formatted.status] || formatted.status
    }

    return formatted
  })
}

// 获取导出文件名
export function getExportFilename(type, timestamp = true) {
  const baseName = `数据_${type}`
  if (!timestamp) return baseName

  const now = new Date()
  const dateStr = now.toISOString().split('T')[0]
  const timeStr = now.toTimeString().split(' ')[0].replace(/:/g, '-')

  return `${baseName}_${dateStr}_${timeStr}`
}

// 导出选项配置
export const EXPORT_OPTIONS = {
  csv: {
    label: 'CSV格式',
    mimeType: 'text/csv',
    extension: 'csv'
  },
  excel: {
    label: 'Excel格式',
    mimeType: 'application/vnd.ms-excel',
    extension: 'xls'
  },
  json: {
    label: 'JSON格式',
    mimeType: 'application/json',
    extension: 'json'
  }
}
