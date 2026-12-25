<!-- Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ -->
<script setup>
import {profile,leave} from '../api/http'
const who=profile()

const groups=[
  {label:'财务运营',items:[['/admin/cockpit','财务驾驶舱','⌂'],['/admin/treasury','资金管理','￥'],['/admin/settlement','收付结算','⇄'],['/admin/budget','预算与费用','▤']]},
  {label:'分析与协同',items:[['/admin/reports','经营分析','⌁'],['/employee/expenses','员工报销台','◇']]}
]
</script>
<template><div class="app-shell"><aside class="sidebar">
  <div class="brand-mark"><span>ZH</span><div><b>ZhuaTech FMS</b><small>FINANCE OPERATIONS</small></div></div>
  <div class="tenant"><i></i><span><b>上海如静知华信息科技有限公司</b><small>财务管理</small></span></div>
  <section v-for="g in groups" :key="g.label"><p>{{g.label}}</p><nav><RouterLink v-for="x in g.items" :key="x[0]" :to="x[0]"><i>{{x[2]}}</i><span>{{x[1]}}</span></RouterLink></nav></section>
  <div class="license-note"><b>社区源码版</b><span>仅限个人非商业学习交流</span><a href="https://www.zhuatech.cn/">zhuatech.cn ↗</a></div>
  <div class="profile"><span>{{who?.displayName?.slice(0,1)||'财'}}</span><div><b>{{who?.displayName||'本地预览'}}</b><small>{{who?.username}}</small></div>
    <button @click="leave();$router.replace('/login')">退出</button></div>
 </aside><main class="workspace"><header class="topbar"><div class="crumb"><small>财务运营中心 /</small><b><slot name="title"/></b></div><label class="search">⌕<input placeholder="搜索单据、客户、供应商或科目"/><kbd>⌘ K</kbd></label><div class="top-actions"><button>?</button><button class="bell">♢<i></i></button><span>2026 / 07 / 31</span></div></header><div class="page"><slot/></div><footer>© 2026 上海如静知华信息科技有限公司 · <a href="https://www.zhuatech.cn/">知华科技</a></footer></main>
</div></template>
