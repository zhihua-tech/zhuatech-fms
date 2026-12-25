/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
import assert from 'node:assert/strict'
import test from 'node:test'
import {allocate,cents,decimal,csvLedger,display} from '../src/api/collections.mjs'
const form={amount:'0.30',accountId:1,valueDate:'2026-01-20',bankTrace:' ar/02 ',payer:'A',note:''}
const a={number:'A1',id:1,customer:'甲',remaining:'0.10',collected:'10.00',apply:'0.1'}
const b={...a,number:'A2',id:2,remaining:'0.20',apply:'0.2'}
test('Decimal cents never round the integer boundary',()=>{
  assert.equal(decimal(cents('99999999999999.99')),'99999999999999.99')
  assert.equal(decimal(cents('0.1')+cents('0.2')),'0.30')
  assert.equal(decimal(-7n),'-0.07')
  assert.equal(display('1200000.70'),'1,200,000.70')
})
test('rejects fractional cents, exponents and invalid syntax',()=>{
  for(const x of ['','0.123','1e3','+8.1','01.92','-2','1,000','2.','100000000000000'])assert.throws(()=>cents(x))
})
test('one bank reference, separate collected snapshots',()=>{
  const body=allocate(form,[a,b])
  assert.equal(body.bankTrace,'AR/02')
  assert.equal(body.amount,'0.30')
  assert.equal(body.lines.length,2)
  assert.equal(body.lines[1].expectedCollected,'10.00')
})
test('mixed customers, over-allocation and duplicates are not posted',()=>{
  for(const rows of [[],[a],[a,a],[a,{...b,customer:'乙'}],[a,{...b,apply:'0.3'}],[a,{...b,apply:'0'}]])
    assert.throws(()=>allocate(form,rows))
})
test('CSV exports one gross amount and zero active revenue after a reversal',()=>{
  const text=csvLedger([{bankTrace:'U-098',payer:'=formula',amount:'75.64',reversedAt:'2026-02-01',
    lines:[{value:'30.00'},{value:'45.64'}]}])
  assert.equal(text.split('75.64').length,2)
  assert.ok(text.includes("'=formula"))
  assert.ok(text.includes('已冲销'))
})
