/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
package cn.zhuatech.fms;

import cn.zhuatech.fms.model.*;
import cn.zhuatech.fms.repository.*;
import cn.zhuatech.fms.service.ReceiptJournal;
import jakarta.persistence.EntityManager;
import java.util.*;
import java.util.concurrent.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.JsonNode;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.junit.jupiter.api.Assertions.*;

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
@SpringBootTest
@AutoConfigureMockMvc
class ReceiptJournalTests {
    @Autowired MockMvc mvc;
    @Autowired EntityManager em;
    @Autowired TransactionTemplate tx;
    @Autowired ReceivableRepository invoices;
    @Autowired CashAccountRepository accounts;
    final JsonMapper json=new JsonMapper();
    final String token=UUID.randomUUID().toString().substring(0,9);
    final String url="/api/fms/collections";
    Long bank,first,second,other;
    String finance,admin,staff;

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    String login(String name)throws Exception{
        return "Bearer "+call("POST","/api/auth/login","",Map.of("username",name,"password",name+"123"),200).get("token").asText();
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @BeforeEach void prepare()throws Exception{
        finance=login("finance");
        admin=login("admin");
        staff=login("employee");
        bank=accounts.save(new CashAccount(token,"分账专户","测试行","一般户",
           new BigDecimal("135.40"),new BigDecimal("121.17"),"CNY","正常")).getId();
        first=newInvoice("A","甲方");
        second=newInvoice("B","甲方");
        other=newInvoice("C","乙方");
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private long newInvoice(String code,String customer){
        return invoices.save(new Receivable(token+code,customer,"合同",new BigDecimal("100.00"),
            new BigDecimal("24.87"),LocalDate.now().minusDays(3),"财务","部分收款")).getId();
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @AfterEach void cleanup(){
        tx.executeWithoutResult(st->{
            em.createQuery("delete from ReceiptLine where receiptId in (select id from CashReceipt where accountId=:a)")
                .setParameter("a",bank).executeUpdate();
            em.createQuery("delete from CashReceipt where accountId=:a").setParameter("a",bank).executeUpdate();
            invoices.deleteAllById(List.of(first,second,other));
            accounts.deleteById(bank);
        });
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    JsonNode call(String method,String path,String auth,Object body,int expected)throws Exception{
        var request=request(org.springframework.http.HttpMethod.valueOf(method),path).header("Authorization",auth);
        if(body!=null)request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body));
        var response=mvc.perform(request).andReturn().getResponse();
        assertEquals(expected,response.getStatus(),path+" "+response.getContentAsString().substring(0,Math.min(85,response.getContentAsString().length())));
        return json.readTree(response.getContentAsString()).get("data");
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    Map<String,Object> line(long id,String value){
        return Map.of("invoiceId",id,"value",value,"expectedCollected","24.87");
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    Map<String,Object> post(String trace,String amount,List<?> list){
        return new HashMap<>(Map.of("accountId",bank,"bankTrace",trace,"amount",amount,"payer","甲方",
            "valueDate",LocalDate.now().minusDays(1).toString(),"lines",list));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    void position(String total,String free,String received){
        var cash=accounts.findById(bank).orElseThrow();
        assertEquals(total,cash.getBalance().toPlainString());
        assertEquals(free,cash.getAvailableBalance().toPlainString());
        assertEquals(received,invoices.findById(first).orElseThrow().getReceivedAmount().toPlainString());
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void splitAndReversalHaveEvidenceAndExactBalances()throws Exception{
        var data=post(token,"85.24",List.of(line(first,"75.13"),line(second,"10.11")));
        var ack=call("POST",url,finance,data,200);
        long id=ack.get("receipt").get("id").asLong();
        assertFalse(ack.get("replay").asBoolean());
        assertTrue(call("POST",url,finance,data,200).get("replay").asBoolean());
        assertEquals("已结清",invoices.findById(first).orElseThrow().getStatus());
        position("220.64","206.41","100.00");
        String path=url+"/"+id+"/reverse";
        var request=Map.of("reason","银行原路退回");
        call("POST",path,finance,request,403);
        assertFalse(call("POST",path,admin,request,200).get("replay").asBoolean());
        assertTrue(call("POST",path,admin,request,200).get("replay").asBoolean());
        call("POST",path,admin,Map.of("reason","其他原因"),409);
        call("POST",url,finance,data,409);
        assertEquals("部分收款",invoices.findById(first).orElseThrow().getStatus());
        position("135.40","121.17","24.87");
        var ledger=call("GET",url+"?account="+bank+"&status=void&q="+token,finance,null,200);
        assertEquals(1,ledger.get("total").asInt());
        var slip=ledger.get("items").get(0);
        assertEquals(2,slip.get("lines").size());
        assertEquals("135.40",slip.get("initialBalance").asText());
        assertEquals("121.17",slip.get("initialFree").asText());
        assertEquals("220.64",slip.get("voidBalance").asText());
        assertEquals("206.41",slip.get("voidFree").asText());
        assertEquals("admin",slip.get("reversedBy").asText());
        assertEquals("finance",slip.get("enteredBy").asText());
        assertEquals(3,call("GET",url+"/invoices?q="+token,finance,null,200).get("total").asInt());
        call("GET",url+"?page=0",admin,null,400);
        assertEquals(0,call("GET",url+"?q=%25",admin,null,200).get("total").asInt());
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void rejectsBadSplitsAndRollsBackEveryRow()throws Exception{
        for(var bad:List.of(post(token,"4.00",List.of(line(first,"3.00"))),
                post(token,"4.00",List.of(line(first,"1.00"),line(other,"3.00"))),
                post(token,"4.00",List.of(line(first,"2.00"),line(first,"2.00"))),
                post(token,"4.001",List.of(line(first,"4.001"))),
                post(token,"82",List.of(line(first,"1"),line(second,"81"))))){
            call("POST",url,finance,bad,400);
            position("135.40","121.17","24.87");
            assertEquals(0,call("GET",url+"?account="+bank,admin,null,200).get("total").asInt());
        }
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void employeeCannotReadAndEntryClerkCannotSelfReverse()throws Exception{
        var data=post(token,"2.11",List.of(line(first,"2.11")));
        for(var suffix:List.of("","/invoices","/position"))call("GET",url+suffix,staff,null,403);
        call("POST",url,staff,data,403);
        var own=call("POST",url,admin,data,200).get("receipt").get("id").asLong();
        call("POST",url+"/"+own+"/reverse",admin,Map.of("reason","自己操作"),403);
        data.put("payer","变更付款人");
        call("POST",url,admin,data,409);
        position("137.51","123.28","26.98");
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void twoConcurrentCopiesOneCreditOnly()throws Exception{
        var data=post(token,"15.32",List.of(line(first,"15.32")));
        var start=new CyclicBarrier(2);
        try(var pool=Executors.newFixedThreadPool(2)){
            Callable<Boolean> replay=()->{
                start.await(10,TimeUnit.SECONDS);
                return call("POST",url,finance,data,200).get("replay").asBoolean();
            };
            var a=pool.submit(replay);
            var b=pool.submit(replay);
            assertNotEquals(a.get(15,TimeUnit.SECONDS),b.get(15,TimeUnit.SECONDS));
        }
        position("150.72","136.49","40.19");
        call("POST",url,finance,post(token+"-2","3.11",List.of(line(first,"3.11"))),409);
        position("150.72","136.49","40.19");
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void spentBalancePreventsPartialRollback()throws Exception{
        var data=post(token,"11.60",List.of(line(first,"11.60")));
        long id=call("POST",url,finance,data,200).get("receipt").get("id").asLong();
        tx.executeWithoutResult(st->em.find(CashAccount.class,bank).applyDeposit(new BigDecimal("-130.00")));
        call("POST",url+"/"+id+"/reverse",admin,Map.of("reason","重复登记"),409);
        position("17.00","2.77","36.47");
        assertNull(em.find(CashReceipt.class,id).getReversedAt());
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void reversalUsesItsOwnSnapshotWithoutErasingLaterDeposits()throws Exception{
        long id=call("POST",url,finance,post(token,"11.60",List.of(line(first,"11.60"))),200)
            .get("receipt").get("id").asLong();
        call("POST",url,finance,post(token+"-next","8.53",List.of(line(second,"8.53"))),200);
        var result=call("POST",url+"/"+id+"/reverse",admin,Map.of("reason","原单退回"),200).get("receipt");
        assertEquals("135.40",result.get("initialBalance").asText());
        assertEquals("155.53",result.get("voidBalance").asText());
        assertEquals("141.30",result.get("voidFree").asText());
        position("143.93","129.70","24.87");
        assertEquals("33.40",invoices.findById(second).orElseThrow().getReceivedAmount().toPlainString());
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void personalClaimsAlwaysUseServerIdentityAndNeverReturnOtherPeople() throws Exception{
        String path="/api/fms/expenses";
        for(var endpoint:List.of("accounts","receivables","payables","dashboard","budgets"))
            call("GET","/api/fms/"+endpoint,staff,null,403);
        var doc=Map.of("claimant","财务部主管","department","工程部","category","交通费","purpose",token,
            "amount","126.32","expenseDate",LocalDate.now().minusDays(1).toString());
        String otherNo=call("POST",path,finance,doc,200).get("claimNo").asText();
        var saved=call("POST",path,staff,doc,200);
        assertNotEquals("财务部主管",saved.get("claimant").asText());
        var mine=call("GET",path,staff,null,200);
        assertTrue(mine.toString().contains(saved.get("claimNo").asText()));
        assertFalse(mine.toString().contains(otherNo));
        assertTrue(call("GET",path,admin,null,200).toString().contains(otherNo));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void budgetCannotBeDoubleBookedAcrossApprovers() throws Exception {
        Long budget=tx.execute(st->{
            var row=new cn.zhuatech.fms.model.Budget("BG-"+token,"项目运营","工程服务",LocalDate.now().getYear(),
                new BigDecimal("100.00"),new BigDecimal("15.00"),new BigDecimal("25.00"),"执行中");
            em.persist(row);
            return row.getId();
        });
        String path="/api/fms/expenses";
        var doc=Map.of("claimant","测试","department","项目运营","category","交通费","purpose",token,
            "amount","50.00","expenseDate",LocalDate.now().toString());
        String a=path+"/"+call("POST",path,staff,doc,200).get("id").asLong()+"/decision";
        String b=path+"/"+call("POST",path,staff,doc,200).get("id").asLong()+"/decision";
        String c=path+"/"+call("POST",path,admin,doc,200).get("id").asLong()+"/decision";
        var vote=Map.of("action","APPROVE","budgetId",budget,"note","符合规定");
        call("POST",a,staff,vote,403);
        call("POST",c,admin,vote,403);
        call("POST",a,admin,Map.of("action","APPROVE","note","未选预算"),400);
        var start=new CyclicBarrier(2);
        try(var pool=Executors.newFixedThreadPool(2)){
            var jobs=new ArrayList<Future<Integer>>();
            for(String u:List.of(a,b))jobs.add(pool.submit(()->{
                start.await(10,TimeUnit.SECONDS);
                return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(u)
                  .header("Authorization",admin).contentType(MediaType.APPLICATION_JSON)
                  .content(json.writeValueAsString(vote))).andReturn().getResponse().getStatus();
            }));
            int x=jobs.get(0).get(15,TimeUnit.SECONDS);
            int y=jobs.get(1).get(15,TimeUnit.SECONDS);
            assertTrue((x==200&&y==400)||(x==400&&y==200),"concurrent results="+x+","+y);
            assertEquals("待付款",call("POST",x==200?a:b,admin,vote,200).get("status").asText());
            call("POST",x==200?a:b,finance,vote,409);
            var rejection=Map.of("action","RETURN","note","补充交通凭证");
            assertEquals("已驳回",call("POST",x==200?b:a,admin,rejection,200).get("status").asText());
            assertEquals("65.00",em.find(cn.zhuatech.fms.model.Budget.class,budget).getOccupiedAmount().toPlainString());
        }
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void retryingClaimPreservesOriginalSubmission() throws Exception {
        String url="/api/fms/expenses";
        var claim=new HashMap<>(Map.of("claimant","经办员","department","服务中心","category","交通费",
            "purpose","客户回访","expenseDate",LocalDate.now().toString(),"amount","60.10","requestKey",UUID.randomUUID().toString().replace("-","")));
        var original=call("POST",url,staff,claim,200);
        assertEquals(original.get("claimNo"),call("POST",url,staff,claim,200).get("claimNo"));
        claim.put("amount","79.00");
        call("POST",url,staff,claim,409);
        assertNotEquals(original.get("claimNo"),call("POST",url,finance,claim,200).get("claimNo"));
    }
}
