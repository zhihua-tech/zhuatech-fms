<!-- Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ -->
<script setup>
import {ref,onMounted} from 'vue'
import http from '../../api/http'
import AdminShell from '../../components/AdminShell.vue'
import {display} from '../../api/collections.mjs'
import '../../assets/collections.css'
const metrics=ref(null),waiting=ref(false),warning=ref('')
const rows=[
  ['可用资金','availableCash','/admin/treasury'],['未收金额','receivableAmount','/admin/settlement'],
  ['逾期应收','overdueReceivable','/admin/settlement'],['未付金额','payableAmount','/admin/cockpit#payables'],
  ['待处理报销','expensePending','/admin/budget']
]
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
async function fetchBoard(){
  waiting.value=true
  warning.value=''
  try{
    metrics.value=(await http.get('/fms/dashboard')).data.data
  }catch(e){metrics.value=null;warning.value=e.response?.data?.message||'财务数据暂不可用'}
  finally{waiting.value=false}
}
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function value(n){
  return typeof n==='number'?display(n.toFixed(2)):'—'
}
onMounted(fetchBoard)
</script>
<template>
  <AdminShell>
    <template #title>财务驾驶舱</template>
    <div class="journal j-console">
      <div class="j-tools"><h1>财务驾驶舱</h1>
        <button @click="fetchBoard" :disabled="waiting">{{waiting?'正在加载…':'刷新'}}</button>
        <router-link to="/admin/settlement">收付结算</router-link></div>
      <p role="alert" v-if="warning">{{warning}}</p>
      <template v-if="metrics">
        <div class="j-banks">
          <button v-for="[name,field,path] in rows" :key="field" @click="field==='payableAmount'?$refs.pay.scrollIntoView({block:'center'}):$router.push(path)">
            {{name}} · CNY<b>{{value(metrics[field])}}</b>
          </button>
        </div>
        <section class="j-list">
          <div class="j-tools"><h2>近期应收</h2><router-link to="/admin/settlement">全部应收</router-link></div>
          <div class="j-table"><table><thead><tr><th>单据编号</th><th>客户</th><th>到期日</th><th class="num">应收</th><th class="num">已收</th><th>责任人</th><th>状态</th></tr></thead>
            <tbody>
              <tr v-for="r in metrics.upcomingReceivables" :key="r.id">
                <td><router-link :to="{path:'/admin/settlement',query:{number:r.receivableNo}}">{{r.receivableNo}}</router-link></td>
                <td>{{r.customerName}}</td><td>{{r.dueDate}}</td><td class="num">{{value(r.amount)}}</td><td class="num">{{value(r.receivedAmount)}}</td><td>{{r.owner}}</td><td>{{r.status}}</td>
              </tr>
              <tr v-if="!metrics.upcomingReceivables.length"><td colspan="7">暂无应收</td></tr>
            </tbody>
          </table></div>
          <h2 ref="pay">近期应付</h2>
          <div class="j-table"><table><thead><tr><th>单据编号</th><th>供应商名称</th><th>到期日</th><th class="num">应付</th><th class="num">已付</th><th>申请人</th><th>状态</th></tr></thead>
            <tbody>
              <tr v-for="r in metrics.upcomingPayables" :key="r.id"><td>{{r.payableNo}}</td><td>{{r.supplierName}}</td>
                <td>{{r.dueDate}}</td><td class="num">{{value(r.amount)}}</td><td class="num">{{value(r.paidAmount)}}</td><td>{{r.applicant}}</td><td>{{r.status}}</td>
              </tr>
              <tr v-if="!metrics.upcomingPayables.length"><td colspan="7">暂无应付</td></tr>
            </tbody>
          </table></div>
        </section>
      </template>
    </div>
  </AdminShell>
</template>
