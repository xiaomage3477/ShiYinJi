import Vue from 'vue'
import Vuex from 'vuex'
import Cookies from 'js-cookie'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    token: Cookies.get('token') || '',
    userId: Cookies.get('userId') || '',
    username: Cookies.get('username') || '',
    nickname: Cookies.get('nickname') || ''
  },
  mutations: {
    SET_TOKEN(state, token) { state.token = token; Cookies.set('token', token, { expires: 1 }) },
    SET_USER(state, { userId, username, nickname }) {
      state.userId = userId; state.username = username; state.nickname = nickname
      Cookies.set('userId', userId, { expires: 1 })
      Cookies.set('username', username, { expires: 1 })
      Cookies.set('nickname', nickname, { expires: 1 })
    },
    LOGOUT(state) {
      state.token = ''; state.userId = ''; state.username = ''; state.nickname = ''
      Cookies.remove('token'); Cookies.remove('userId'); Cookies.remove('username'); Cookies.remove('nickname')
    }
  }
})
