/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
import {createRouter,createWebHistory} from 'vue-router'
import {profile} from '../api/http'
import LoginView from '../views/LoginView.vue'
import FinanceCockpit from '../views/admin/FinanceCockpit.vue'
import TreasuryCenter from '../views/admin/TreasuryCenter.vue'
import SettlementLedger from '../views/admin/SettlementLedger.vue'
import BudgetExpense from '../views/admin/BudgetExpense.vue'
import ExpenseWorkbench from '../views/member/ExpenseWorkbench.vue'

const router=createRouter({history:createWebHistory(),routes:[
  {path:'/',redirect:'/admin/cockpit'}, {path:'/login',component:LoginView},
  {path:'/admin/cockpit',component:FinanceCockpit}, {path:'/admin/treasury',component:TreasuryCenter},
  {path:'/admin/settlement',component:SettlementLedger}, {path:'/admin/budget',component:BudgetExpense},
  {path:'/admin/reports',component:FinanceCockpit}, {path:'/employee/expenses',component:ExpenseWorkbench}
]})
router.beforeEach(to=>{
  if(to.path==='/login'||import.meta.env.VITE_DEMO_MODE==='true')return true
  if(!sessionStorage.getItem('zhuatech_fms_token'))return {path:'/login',query:{next:to.fullPath}}
  if(to.path.startsWith('/admin/')&&profile()?.role==='EMPLOYEE')return '/employee/expenses'
  return true
})
export default router
