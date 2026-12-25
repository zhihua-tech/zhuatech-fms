<!-- Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ -->
<script setup>
import {reactive,computed,onMounted,ref} from 'vue'
import http,{leave} from '../api/http'
import {cents,decimal,display} from '../api/collections.mjs'
import '../assets/collections.css'
const ready=ref(false),writing=ref(false),busy=ref(false),who=ref(null),search=ref(''),filter=ref('')
const problem=ref(''),notice=ref(''),error=ref(''),doc=ref(null),target=ref(),list=ref([]),funds=ref([])
const form=reactive({}),note=ref(''),next=ref('APPROVE'),budget=ref(''),agreed=ref(false)
const now=()=>new Intl.DateTimeFormat('sv-SE',{timeZone:'Asia/Shanghai'}).format(new Date())
const own=computed(()=>who.value?.role==='EMPLOYEE')
const selected=computed(()=>funds.value.find(b=>b.id===budget.value))
const candidates=computed(()=>funds.value.filter(b=>b.department===doc.value?.department&&String(b.fiscalYear)===doc.value.expenseDate.slice(0,4)))
const matched=computed(()=>list.value.filter(x=>(!filter.value||filter.value===x.status)&&
  [x.claimNo,x.claimant,x.purpose,x.department,x.category,x.budgetRef].some(k=>k?.toLowerCase().includes(search.value.toLowerCase()))))
const states=computed(()=>[...new Set(list.value.map(r=>r.status))])

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function money(n){return display(typeof n==='number'?n.toFixed(2):n)}
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function headroom(b){
  return cents(b.annualAmount.toFixed(2))-cents(b.actualAmount.toFixed(2))-cents(b.occupiedAmount.toFixed(2))
}
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
async function load(){
  busy.value=true
  problem.value=''
  try{
    const actor=(await http.get('/auth/me')).data.data
    const results=await Promise.all([http.get('/fms/expenses'),actor.role==='EMPLOYEE'?null:http.get('/fms/budgets')])
    list.value=results[0].data.data
    funds.value=results[1]?.data.data||[]
    who.value=actor
    ready.value=true
  }catch(e){ready.value=false;problem.value=e.response?.data?.message||'读取异常，请重试'}
  finally{busy.value=false}
}
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function start(item=null){
  doc.value=item;note.value=budget.value=error.value=''
  agreed.value=false
  next.value='APPROVE'
  if(!item)Object.assign(form,{requestKey:Array.from(crypto.getRandomValues(new Uint8Array(16)),n=>n.toString(16).padStart(2,'0')).join(''),claimant:who.value.displayName,expenseDate:now(),amount:'',purpose:'',category:'交通费',department:''})
  target.value.showModal()
}
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
async function submit(){
  if(!agreed.value||writing.value)return
  writing.value=true
  error.value=''
  try{
    const path='/fms/expenses'+(doc.value?'/'+doc.value.id+'/decision':'')
    let body
    if(doc.value){
      body={action:next.value,note:note.value.trim(),budgetId:next.value==='APPROVE'?budget.value:null}
      if(!body.note)throw Error('请填写处理意见')
    }else{
      const amount=cents(form.amount)
      if(amount<=0n||amount>99999999999999n)throw Error('金额应大于零且整数位不超过 12 位')
      body={...form,amount:decimal(amount)}
    }
    const saved=(await http.post(path,body)).data.data
    notice.value=saved.claimNo+' · '+saved.status
    target.value.close()
    filter.value=search.value=''
    await load()
  }catch(e){error.value=e.response?.data?.message||(e.isAxiosError?'请刷新核对单据，再决定是否重试':e.message);agreed.value=false}
  finally{writing.value=false}
}
onMounted(load)
</script>
<template>
  <div class="journal">
    <header><b>知华 FMS</b><span>财务运营　/　费用报销</span>
      <small>{{who?.displayName}}</small><button @click="leave();$router.replace('/login')" :disabled="writing">退出登录</button>
    </header>
    <main>
      <div class="j-tools"><h1>{{own?'我的报销':'预算与费用'}}</h1>
        <router-link v-if="ready&&!own" to="/admin/cockpit">财务驾驶舱</router-link>
        <button :disabled="busy" @click="load()">刷新</button>
        <button class="j-primary" :disabled="!ready||busy" @click="start()">新建报销</button>
      </div>
      <p v-if="problem" role="alert">{{problem}}</p><p v-if="notice" role="status">{{notice}}</p>
      <section class="j-list" v-if="ready">
        <div class="j-tools">
          <input type="search" v-model.trim="search" placeholder="申请单号、部门、事由或预算" aria-label="查询申请" maxlength="100">
          <select v-model="filter" aria-label="单据状态"><option value="">全部状态</option><option v-for="s in states" :key="s">{{s}}</option></select>
          <button @click="search=filter=''">重置</button> 共 {{matched.length}} 条
        </div>
        <div class="j-table">
          <table>
            <thead><tr><th>报销单号</th><th>申请人</th><th>费用部门</th><th>类别</th><th>发生日期</th><th class="num">金额（元）</th><th>状态</th><th>关联预算</th><th>操作</th></tr></thead>
            <tbody><tr v-for="r in matched" :key="r.id">
              <td><button class="j-link" @click="start(r)">{{r.claimNo}}</button></td>
              <td>{{r.claimant}}</td><td>{{r.department}}</td><td>{{r.category}}</td><td>{{r.expenseDate}}</td>
              <td class="num">{{money(r.amount)}}</td><td>{{r.status}}</td><td>{{r.budgetRef||'—'}}</td>
              <td><button class="j-link" @click="start(r)">{{!own&&r.status==='待审批'&&r.reviewable?'复核':'查看'}}</button></td>
            </tr><tr v-if="!matched.length"><td colspan="9">无匹配记录</td></tr></tbody>
          </table>
        </div>
        <template v-if="!own">
          <h2>预算执行</h2>
          <div class="j-table"><table>
            <thead><tr><th>预算编号</th><th>年度</th><th>责任部门</th><th>科目</th><th>预算金额</th><th>已占用</th><th>已执行</th><th>可用</th><th>状态</th></tr></thead>
            <tbody><tr v-for="b in funds" :key="b.id">
              <td>{{b.budgetNo}}</td><td>{{b.fiscalYear}}</td><td>{{b.department}}</td><td>{{b.subjectName}}</td>
              <td>{{money(b.annualAmount)}}</td><td>{{money(b.occupiedAmount)}}</td><td>{{money(b.actualAmount)}}</td><td>{{money(decimal(headroom(b)))}}</td><td>{{b.status}}</td>
            </tr><tr v-if="!funds.length"><td colspan="9">暂无可复核预算</td></tr></tbody>
          </table></div>
        </template>
      </section>
    </main>
    <dialog ref="target" class="j-panel" @cancel="writing&&$event.preventDefault()" aria-labelledby="claim-heading">
      <div class="j-tools"><h2 id="claim-heading">{{doc?doc.claimNo:'新建报销'}}</h2>
        <button :disabled="writing" @click="target.close()">关闭</button></div>
      <div v-if="doc">
        <h3>{{doc.claimant}}　{{doc.department}} · {{doc.category}}　￥{{money(doc.amount)}}</h3>
        <p>{{doc.expenseDate}}　{{doc.status}}　{{doc.purpose}}</p>
        <p v-if="doc.reviewedAt">复核：{{doc.reviewedBy}}　{{doc.reviewedAt.replace('T',' ').slice(0,19)}}　{{doc.decisionNote}}</p>
        <p v-if="doc.budgetRef">关联预算 {{doc.budgetRef}}　批准后占用 {{money(doc.reservedAfter)}}</p>
        <p v-if="!own&&doc.status==='待审批'&&!doc.reviewable">仅其他复核人员可处理已核实提交身份的申请。</p>
      </div>
      <form v-if="!doc||doc.reviewable" @submit.prevent="submit">
        <fieldset class="j-inputs" :disabled="writing" @input="agreed=false" @change="agreed=false">
          <template v-if="!doc">
            <label>申请人<input readonly :value="form.claimant"></label>
            <label>费用部门<input required maxlength="40" v-model.trim="form.department" placeholder="与预算部门名称一致"></label>
            <label>费用类别<input required v-model.trim="form.category" maxlength="40"></label>
            <label>发生日期<input required type="date" :max="now()" v-model="form.expenseDate"></label>
            <label>报销金额（元）<input required v-model.trim="form.amount" inputmode="decimal" maxlength="15"></label>
            <label>费用事由<input required maxlength="160" v-model.trim="form.purpose"></label>
          </template>
          <template v-else>
            <label>决定<select v-model="next"><option value="APPROVE">通过并占用预算</option><option value="RETURN">驳回</option></select></label>
            <label v-if="next==='APPROVE'">预算单<select required v-model="budget"><option disabled value="">请选择同部门同年度预算</option>
              <option v-for="b in candidates" :key="b.id" :value="b.id">{{b.budgetNo}} · {{b.subjectName}} · 可用 {{money(decimal(headroom(b)))}}</option>
            </select></label>
            <label>处理意见<input required v-model.trim="note" maxlength="160"></label>
            <p v-if="selected&&next==='APPROVE'">通过后可用 {{money(decimal(headroom(selected)-cents(doc.amount.toFixed(2))))}} 元</p>
          </template>
        </fieldset>
        <p v-if="error" role="alert">{{error}}</p>
        <div class="j-tools j-foot">
          <label><input type="checkbox" v-model="agreed" :disabled="writing"> 已核对申请与金额</label>
          <button class="j-primary" :disabled="writing||!agreed">{{doc?'确认复核':'提交申请'}}</button>
        </div>
      </form>
    </dialog>
  </div>
</template>
