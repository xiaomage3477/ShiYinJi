import Vue from 'vue'
import Router from 'vue-router'

Vue.use(Router)

export default new Router({
  routes: [
    { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
    {
      path: '/',
      component: () => import('../views/Layout.vue'),
      redirect: '/dashboard',
      children: [
        { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue') },
        { path: 'recordings', name: 'AllRecordings', component: () => import('../views/AllRecordings.vue') },
        { path: 'important', name: 'Important', component: () => import('../views/Important.vue') },
        { path: 'deleted', name: 'Deleted', component: () => import('../views/Deleted.vue') },
        { path: 'recording/:id', name: 'RecordingDetail', component: () => import('../views/RecordingDetail.vue') },
        { path: 'model-config', name: 'ModelConfig', component: () => import('../views/ModelConfig.vue') },
        { path: 'folder/:id', name: 'FolderView', component: () => import('../views/AllRecordings.vue') }
      ]
    }
  ]
})
