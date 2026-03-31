import { createStore } from 'vuex'

export default createStore({
  state: {
    // 用户信息
    user: null,
    // 认证token
    token: localStorage.getItem('token') || null,
    // 应用加载状态
    loading: false
  },
  
  mutations: {
    // 设置用户信息
    SET_USER(state, user) {
      state.user = user
      if (user) {
        localStorage.setItem('user', JSON.stringify(user))
      }
    },
    
    // 设置token
    SET_TOKEN(state, token) {
      state.token = token
      if (token) {
        localStorage.setItem('token', token)
      }
    },
    
    // 清除用户信息
    CLEAR_USER(state) {
      state.user = null
      localStorage.removeItem('user')
    },
    
    // 清除token
    CLEAR_TOKEN(state) {
      state.token = null
      localStorage.removeItem('token')
    },
    
    // 设置加载状态
    SET_LOADING(state, loading) {
      state.loading = loading
    }
  },
  
  actions: {
    // 登录
    login({ commit }, { user, token }) {
      commit('SET_USER', user)
      commit('SET_TOKEN', token)
    },
    
    // 退出登录
    logout({ commit }) {
      commit('CLEAR_USER')
      commit('CLEAR_TOKEN')
    },
    
    // 更新用户信息
    updateUser({ commit }, user) {
      commit('SET_USER', user)
    }
  },
  
  getters: {
    // 是否已登录
    isLoggedIn: state => !!state.token,
    
    // 获取用户信息
    currentUser: state => state.user,
    
    // 获取token
    currentToken: state => state.token
  }
})
