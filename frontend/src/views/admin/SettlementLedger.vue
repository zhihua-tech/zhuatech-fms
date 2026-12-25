<!-- Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ -->
<script setup>
import {computed,ref,reactive,onMounted} from 'vue'
import {useRoute} from 'vue-router'
import http from '../../api/http'
import {allocate,cents,decimal,display,csvLedger} from '../../api/collections.mjs'
import '../../assets/collections.css'
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function cashDelta(before,amount,sign=1n){
  return display(decimal(cents(before)+sign*cents(amount)))
}
const props=defineProps({initial:{type:String,default:'ar'}})
const uri='/fms/collections'
const who=ref({accounts:[]}), page=ref(1), total=ref(0), data=ref([]), view=ref(props.initial)
const bank=ref(''),status=ref('all'),term=ref(''), unsettled=ref(true), issue=ref(''),ok=ref('')
const waiting=ref(false),posting=ref(false),details=ref(null),correction=ref(''),confirm=ref(false)
const basket=ref([]),draft=reactive({}),panel=ref(),error=ref(''),last=ref(null)
const today=()=>new Intl.DateTimeFormat('sv-SE',{timeZone:'Asia/Shanghai'}).format(new Date())
const busy=computed(()=>posting.value||waiting.value)
const ar=computed(()=>view.value==='ar')
const manager=computed(()=>who.value.role==='ADMIN')
const pages=computed(()=>Math.max(1,Math.ceil(total.value/25)))
const chosen=computed(()=>who.value.accounts.find(t=>t.id===draft.accountId))
const eligible=computed(()=>who.value.accounts.filter(x=>x.currency==='CNY'&&x.status==='正常'))
const outcome=computed(()=>{
  try{
    const applied=basket.value.reduce((v,r)=>v+cents(r.apply),0n)
    return {sum:decimal(applied),delta:decimal(cents(draft.amount||'0')-applied),after:chosen.value?decimal(cents(chosen.value.free)+applied):''}
  }catch{return null}
})
let serial=0

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
async function refresh(num=1){
  if(posting.value)return
  const id=++serial
  waiting.value=true
  issue.value=''
  const params={q:term.value,page:num,...(ar.value?{open:unsettled.value}:{status:status.value,account:bank.value||undefined})}
  try{
    const [info,rows]=await Promise.all([http.get(uri+'/position'),http.get(uri+(ar.value?'/invoices':''),{params})])
    if(id!==serial)return
    who.value=info.data.data
    const result=rows.data.data
    if(!result.items.length&&num>1)return await refresh(Math.max(1,Math.ceil(result.total/25)))
    page.value=num
    total.value=result.total
    data.value=result.items
  }catch(e){
    if(id!==serial)return
    issue.value=e.response?.data?.message||'台账读取失败，请重试'
    data.value=[];total.value=0
    if([401,403].includes(e.response?.status)){who.value={accounts:[]};basket.value=[]}
  }finally{if(id===serial)waiting.value=false}
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function tab(id,search=''){
  if(posting.value)return
  if(view.value!==id){data.value=[];total.value=0;page.value=1}
  view.value=id
  term.value=search
  status.value='all';bank.value='';unsettled.value=true
  refresh()
}
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function choose(row){
  const pos=basket.value.findIndex(r=>r.id===row.id)
  if(pos>=0){basket.value.splice(pos,1);return}
  if(basket.value.length>=50||basket.value.length&&basket.value[0].customer!==row.customer){
    issue.value='请在同一客户名下选择，不能超过 50 单';return
  }
  issue.value=''
  basket.value.push({...row,apply:row.remaining})
}
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function inspect(row=null){
  error.value=correction.value=''
  confirm.value=false
  details.value=row
  if(!row&&!draft.bankTrace&&!draft.amount){
    Object.assign(draft,{accountId:eligible.value[0]?.id||'',valueDate:today(),bankTrace:'',payer:basket.value[0]?.customer||'',amount:'',note:''})
  }
  panel.value.showModal()
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
async function commit(){
  if(busy.value||!confirm.value)return
  posting.value=true
  error.value=''
  ok.value=''
  const item=details.value
  try{
    const payload=item?{reason:correction.value.trim()}:allocate(draft,basket.value)
    if(item&&!payload.reason)throw Error('请说明冲销原因')
    const response=await http.post(uri+(item?'/'+item.id+'/reverse':''),payload)
    const {replay,receipt}=response.data.data
    const text=receipt.bankTrace+'　¥ '+display(receipt.amount)
    ok.value=(replay?'已处理，未重复记账：':item?'已冲销：':'收款已登记：')+text
    basket.value=[]
    for(const k of Object.keys(draft))delete draft[k]
    last.value=receipt
    panel.value.close()
  }catch(e){
    if(!e.response&&e.isAxiosError)error.value='响应中断，请先查流水。若需重试，请勿改动流水号和分配明细。'
    else error.value=e.response?.data?.message||e.message
    confirm.value=false
    return
  }finally{posting.value=false}
  tab('history',last.value.bankTrace)
}
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function download(){
  const a=document.createElement('a')
  a.download='receipt-lines-'+today()+'-p'+page.value+'.csv'
  a.href=URL.createObjectURL(new Blob([csvLedger(data.value)],{type:'text/csv;charset=utf-8'}))
  a.click()
  setTimeout(()=>URL.revokeObjectURL(a.href),2500)
}
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function clear(){
  basket.value=[]
  for(const k of Object.keys(draft))delete draft[k]
  issue.value=''
}
/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
function exit(){
  if(posting.value)return
  clear()
  sessionStorage.removeItem('zhuatech_fms_token')
  sessionStorage.removeItem('zhuatech_fms_user')
  location.replace('/login')
}
const route=useRoute()
onMounted(()=>{
 if(typeof route.query.number==='string'){
   term.value=route.query.number.slice(0,100)
   unsettled.value=false
 }
 refresh()
})
</script>
<template>
  <div class="journal">
    <header><b>知华 FMS</b><span>财务运营　/　收付结算</span>
      <small>{{who.actor}}　{{manager?'财务管理':who.actor?'资金经理':''}}</small>
      <button @click="exit" :disabled="posting">退出登录</button>
    </header>
    <main>
      <div class="j-tools">
        <h1>{{props.initial==='history'?'资金管理':'收付结算'}}</h1>
        <button :disabled="busy" @click="refresh(page)">刷新</button>
        <button v-if="!ar" :disabled="busy||!data.length" @click="download">导出本页明细</button>
      </div>
      <p role="alert" v-if="issue">{{issue}}</p>
      <p role="status" v-if="ok">{{ok}}</p>
      <section class="j-banks" aria-label="资金账户">
        <button v-for="a in who.accounts" :key="a.id" :disabled="busy"
          @click="tab('history');bank=a.id;refresh()">
          <strong>{{a.name}}</strong>　{{a.currency}} · {{a.status}}
          <b>{{display(a.balance)}}</b>可用 {{display(a.free)}}　{{a.code}}
        </button>
      </section>
      <nav><button :class="{active:ar}" :disabled="busy" @click="tab('ar')">应收核销</button>
        <button :class="{active:!ar}" :disabled="busy" @click="tab('history')">收款流水</button>
        <router-link v-if="props.initial!=='history'" to="/admin/treasury">资金管理</router-link>
        <router-link v-else to="/admin/settlement">收付结算</router-link>
        <router-link to="/admin/cockpit">财务驾驶舱</router-link>
      </nav>
      <section class="j-list">
        <form class="j-tools" @submit.prevent="refresh()">
          <input type="search" maxlength="100" v-model.trim="term" :disabled="busy" aria-label="搜索台账"
            :placeholder="ar?'应收单号、客户或合同':'流水号、付款方、经办人或应收单号'">
          <label v-if="ar"><input v-model="unsettled" type="checkbox" @change="refresh()" :disabled="busy"> 仅未结清</label>
          <template v-else>
            <select v-model="bank" aria-label="筛选账户" @change="refresh()" :disabled="busy">
              <option value="">全部账户</option><option v-for="a in who.accounts" :key="a.id" :value="a.id">{{a.name}}</option>
            </select>
            <select v-model="status" aria-label="流水状态" @change="refresh()" :disabled="busy">
              <option value="all">全部状态</option><option value="open">已入账</option><option value="void">已冲销</option>
            </select>
          </template>
          <button :disabled="busy">查询</button>
          <button type="button" :disabled="busy" @click="tab(view)">重置</button>
        </form>
        <div class="j-tools j-selection" v-if="ar&&basket.length">
          <strong>{{basket[0].customer}}</strong><span>已选 {{basket.length}} 张</span>
          <button class="j-primary" :disabled="busy||!eligible.length" @click="inspect()">登记收款</button>
          <button :disabled="busy" @click="clear()">清空</button>
          <span v-if="!eligible.length">无正常的人民币账户</span>
        </div>
        <div class="j-table"><table>
          <thead v-if="ar"><tr><th>选择</th><th>应收单号</th><th>客户名称</th><th>来源单据</th><th>到期日</th>
            <th class="num">应收金额</th><th class="num">已收金额</th><th class="num">未收余额</th><th>状态</th><th>操作</th></tr></thead>
          <thead v-else><tr><th>到账日</th><th>流水号</th><th>收款账户</th><th>付款方</th><th>关联单数</th><th class="num">到账金额</th><th>登记人</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="row in data" :key="view+row.id">
              <template v-if="ar">
                <td><input type="checkbox" :aria-label="'选择 '+row.number" :checked="basket.some(x=>x.id===row.id)"
                  :disabled="busy||row.remaining==='0.00'" @change="choose(row)"></td>
                <td>{{row.number}}</td><td>{{row.customer}}</td><td>{{row.source}}</td>
                <td :class="{danger:row.due<today()&&row.remaining!=='0.00'}">{{row.due}}</td>
                <td class="num">{{display(row.total)}}</td><td class="num">{{display(row.collected)}}</td><td class="num">{{display(row.remaining)}}</td>
                <td>{{row.status}}</td><td><button class="j-link" :disabled="busy" @click="tab('history',row.number)">查流水</button></td>
              </template>
              <template v-else>
                <td>{{row.valueDate}}</td><td><button class="j-link" @click="inspect(row)">{{row.bankTrace}}</button></td>
                <td>{{row.accountCode}}</td><td>{{row.payer}}</td><td>{{row.lines?.length}}</td><td class="num">{{display(row.amount)}}</td>
                <td>{{row.enteredBy}}</td><td>{{row.reversedAt?'已冲销':'已入账'}}</td><td><button class="j-link" @click="inspect(row)">查看详情</button></td>
              </template>
            </tr>
            <tr v-if="!data.length"><td colspan="10">{{waiting?'正在读取…':issue?'查询失败':'暂无匹配记录'}}</td></tr>
          </tbody>
        </table></div>
        <div class="j-tools j-foot">共 {{total}} 条　{{page}} / {{pages}}
          <button :disabled="busy||page<=1" @click="refresh(page-1)">上一页</button>
          <button :disabled="busy||page>=pages" @click="refresh(page+1)">下一页</button>
        </div>
      </section>
    </main>
    <dialog class="j-panel" ref="panel" @cancel="posting&&$event.preventDefault()" aria-labelledby="j-label">
      <div class="j-tools"><h2 id="j-label">{{details?'收款详情 · '+details.bankTrace:'登记收款'}}</h2>
        <button :disabled="posting" @click="panel.close()">关闭</button></div>
      <p v-if="error" role="alert">{{error}}</p>
      <form v-if="!details" @submit.prevent="commit">
        <fieldset class="j-inputs" :disabled="posting" @input="confirm=false" @change="confirm=false">
          <label>到账账户<select v-model="draft.accountId" required><option v-for="a in eligible" :value="a.id" :key="a.id">{{a.code}} · {{a.name}}</option></select></label>
          <label>银行流水号<input required v-model.trim="draft.bankTrace" maxlength="64" placeholder="银行回单上的交易流水号"></label>
          <label>付款方<input required v-model.trim="draft.payer" maxlength="100"></label>
          <label>到账日期<input required type="date" :max="today()" v-model="draft.valueDate"></label>
          <label>到账金额（元）<input required v-model.trim="draft.amount" inputmode="decimal" maxlength="17" placeholder="按银行回单录入"></label>
          <label>摘要<input v-model.trim="draft.note" maxlength="200" placeholder="选填"></label>
        </fieldset>
        <h3>本次核销 · {{basket[0]?.customer}}</h3>
        <div class="j-table"><table>
          <thead><tr><th>应收单号</th><th>未收</th><th>核销金额</th><th>操作</th></tr></thead>
          <tbody><tr v-for="r in basket" :key="r.id">
            <td>{{r.number}}</td><td>{{display(r.remaining)}}</td>
            <td><input required v-model.trim="r.apply" :disabled="posting" :aria-label="'核销额 '+r.number" inputmode="decimal" maxlength="17" @input="confirm=false"></td>
            <td><button class="j-link" type="button" :disabled="posting" @click="choose(r);confirm=false;if(!basket.length){clear();panel.close()}">移除</button></td>
          </tr></tbody>
        </table></div>
        <dl class="j-proof" v-if="outcome">
          <dt>已分配</dt><dd>{{display(outcome.sum)}}</dd><dt>待分配</dt>
          <dd :class="{danger:outcome.delta!=='0.00'}">{{display(outcome.delta)}}</dd>
          <dt>入账后可用余额（预计）</dt><dd>{{display(outcome.after)}}</dd>
        </dl>
        <p v-else role="alert">请核对金额格式，最多保留两位小数。</p>
        <div class="j-tools j-foot">
          <label><input type="checkbox" v-model="confirm" :disabled="posting"> 已核对银行回单与分摊明细</label>
          <button class="j-primary" :disabled="posting||!confirm||outcome?.delta!=='0.00'||!eligible.some(a=>a.id===draft.accountId)">{{posting?'提交中…':'确认入账'}}</button>
        </div>
      </form>
      <template v-else>
        <p>{{details.accountCode}}　{{details.valueDate}}　{{details.payer}}　<b>￥{{display(details.amount)}}</b></p>
        <dl class="j-proof">
          <dt>入账前余额 / 可用</dt><dd>{{display(details.initialBalance)}} / {{display(details.initialFree)}}</dd>
          <dt>入账后余额 / 可用</dt><dd>{{cashDelta(details.initialBalance,details.amount)}} / {{cashDelta(details.initialFree,details.amount)}}</dd>
          <template v-if="details.reversedAt">
            <dt>冲销前余额 / 可用</dt><dd>{{display(details.voidBalance)}} / {{display(details.voidFree)}}</dd>
            <dt>冲销后余额 / 可用</dt><dd>{{cashDelta(details.voidBalance,details.amount,-1n)}} / {{cashDelta(details.voidFree,details.amount,-1n)}}</dd>
          </template>
        </dl>
        <p>{{details.enteredBy}}　{{details.enteredAt.replace('T',' ').slice(0,19)}}　{{details.note}}</p>
        <div class="j-table"><table>
          <thead><tr><th>应收单号</th><th>原已收</th><th>本次核销</th><th>入账后已收</th></tr></thead>
          <tbody><tr v-for="r in details.lines" :key="r.invoiceId"><td>{{r.number}}</td>
            <td>{{display(r.beforeAmount)}}</td><td>{{display(r.value)}}</td><td>{{display(r.afterAmount)}}</td></tr></tbody>
        </table></div>
        <p v-if="details.reversedAt" role="status">已冲销 · {{details.reversedBy}}　{{details.reversedAt.replace('T',' ').slice(0,19)}}　{{details.reversalReason}}</p>
        <form v-else-if="manager&&details.enteredBy!==who.actor" @submit.prevent="commit">
          <h3>整笔冲销</h3>
          <p>恢复 {{details.lines.length}} 张应收单的未收余额，并从账户 {{details.accountCode}} 中扣减 ￥{{display(details.amount)}}。</p>
          <label>冲销原因<input v-model.trim="correction" :disabled="posting" maxlength="200" required @input="confirm=false"></label>
          <div class="j-tools j-foot">
            <label><input type="checkbox" v-model="confirm" :disabled="posting"> 已核实原始流水和金额</label>
            <button class="j-danger" :disabled="posting||!confirm||!correction">确认冲销</button>
          </div>
        </form>
        <p v-else>需由非经办管理员办理冲销。</p>
      </template>
    </dialog>
  </div>
</template>
