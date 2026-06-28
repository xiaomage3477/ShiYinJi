import request from '../utils/request'

export function uploadRecording(formData) {
  return request({ url: '/recording/upload', method: 'post', data: formData, headers: { 'Content-Type': 'multipart/form-data' }, timeout: 600000 })
}

export function getRecording(id) {
  return request({ url: '/recording/' + id, method: 'get' })
}

export function getRecordings(params) {
  return request({ url: '/recording/list', method: 'get', params })
}

export function deleteRecording(id) {
  return request({ url: '/recording/' + id, method: 'delete' })
}

export function restoreRecording(id) {
  return request({ url: '/recording/' + id + '/restore', method: 'put' })
}

export function toggleImportant(id) {
  return request({ url: '/recording/' + id + '/important', method: 'put' })
}

export function moveToFolder(id, folderId) {
  return request({ url: '/recording/' + id + '/move', method: 'put', params: { folderId } })
}
