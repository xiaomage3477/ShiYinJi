import request from '../utils/request'

export function getModelConfigs(params) {
  return request({ url: '/model-config/list', method: 'get', params })
}

export function createModelConfig(data) {
  return request({ url: '/model-config', method: 'post', data })
}

export function updateModelConfig(id, data) {
  return request({ url: '/model-config/' + id, method: 'put', data })
}

export function deleteModelConfig(id) {
  return request({ url: '/model-config/' + id, method: 'delete' })
}
