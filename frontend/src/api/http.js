/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
import axios from 'axios'

const http=axios.create({baseURL:'/api',timeout:16000})
const tokenName='zhuatech_fms_token'
const userName='zhuatech_fms_user'
localStorage.removeItem(tokenName)

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export function leave(){
  sessionStorage.removeItem(tokenName)
  sessionStorage.removeItem(userName)
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export function profile(){
  try{return JSON.parse(sessionStorage.getItem(userName)||'null')}catch{return null}
}
http.interceptors.request.use(config=>{
  config.session=sessionStorage.getItem(tokenName)
  if(config.session)config.headers.Authorization='Bearer '+config.session
  return config
})
http.interceptors.response.use(
  response=>{
    if(response.config.session!==sessionStorage.getItem(tokenName))throw new Error('登录身份已变更')
    return response
  },
  error=>{
    if(error.response?.status===401&&error.config?.session&&error.config.session===sessionStorage.getItem(tokenName)){
      leave()
      location.replace('/login')
    }
    return Promise.reject(error)
  }
)

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export async function login(username,password) {
  leave()
  const response=await http.post('/auth/login',{username,password})
  const payload=response.data?.data
  if(!payload?.token||!payload?.user?.username)throw Error('未获取到登录身份')
  sessionStorage.setItem(userName,JSON.stringify(payload.user))
  sessionStorage.setItem(tokenName,payload.token)
  return payload
}
export default http
