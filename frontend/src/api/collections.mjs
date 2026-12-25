/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
const centsPattern=/^(?:0|[1-9][0-9]{0,13})(?:[.][0-9]{1,2})?$/
const tracePattern=/^[A-Z0-9][A-Z0-9._/-]{0,63}$/

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export function cents(value){
  const raw=String(value??'').trim()
  if(!centsPattern.test(raw))throw new Error('请输入最多两位小数的人民币金额')
  const [a,b='']=raw.split('.')
  return BigInt(a)*100n+BigInt(b.padEnd(2,'0'))
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export function decimal(n){
  return (n<0n?'-':'')+(n<0n?-n:n)/100n+'.'+String((n<0n?-n:n)%100n).padStart(2,'0')
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export function display(value){
  return String(value).replace(/\B(?=(\d{3})+(?!\d))/g,',')
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export function allocate(input,items){
  if(!items.length||items.length>50)throw Error('一次请选择 1 至 50 张应收单')
  const bankTrace=input.bankTrace.trim().toUpperCase()
  if(!tracePattern.test(bankTrace))throw Error('流水号需以英文或数字开头，可含 . / - _，最多 64 位')
  const amount=cents(input.amount)
  if(amount<=0n)throw Error('到账金额必须大于零')
  if(!input.accountId||!input.valueDate||!input.payer.trim())throw Error('请核对账户、交易日期与付款方')
  let sum=0n
  const lines=items.map(row=>{
    if(row.customer!==items[0].customer)throw Error('只能合并同一客户的应收单')
    const value=cents(row.apply)
    if(value===0n||value>cents(row.remaining))throw Error(row.number+' 核销金额须为正且不超过未收余额')
    sum+=value
    return {invoiceId:row.id,expectedCollected:row.collected,value:decimal(value)}
  })
  if(new Set(lines.map(x=>x.invoiceId)).size!==lines.length)throw Error('存在重复单据')
  if(sum!==amount)throw Error('待分配余额为 '+decimal(amount-sum)+' 元，请检查分摊金额')
  return {accountId:input.accountId,bankTrace,payer:input.payer.trim(),valueDate:input.valueDate,amount:decimal(amount),note:input.note.trim(),lines}
}

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
export function csvLedger(records) {
  const data=[['收款单','到账日','账户','银行流水','付款方','状态','原到账金额','核销单号','核销前','核销额','核销后','当前有效核销','登记人','登记时间','摘要','冲销人','冲销时间','冲销原因','入账前余额','入账前可用','冲销前余额','冲销前可用']]
  for(const row of records)row.lines.forEach((line,i)=>{
    data.push([row.id,row.valueDate,row.accountCode,row.bankTrace,row.payer,row.reversedAt?'已冲销':'已入账',
      i?'':row.amount,line.number,line.beforeAmount,line.value,line.afterAmount,row.reversedAt?'0.00':line.value,
      row.enteredBy,row.enteredAt,row.note,row.reversedBy,row.reversedAt,row.reversalReason,
      ...[row.initialBalance,row.initialFree,row.voidBalance,row.voidFree].map(x=>i?'':x)])
  })
  return '\uFEFF'+data.map(row=>row.map(x=>{
    const cell=String(x??'')
    return '"'+(/^[+=@-]/u.test(cell.trimStart())||/^[\n\t\r]/.test(cell)?"'":'')+cell.replaceAll('"','""')+'"'
  }).join(',')).join('\r\n')+'\r\n'
}
