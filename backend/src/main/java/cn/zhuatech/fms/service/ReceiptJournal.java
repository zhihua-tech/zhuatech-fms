/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
package cn.zhuatech.fms.service;

import cn.zhuatech.fms.common.BusinessException;
import cn.zhuatech.fms.common.PostingConflict;
import cn.zhuatech.fms.model.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
@Service
@Transactional(readOnly=true)
public class ReceiptJournal {
    private static final ZoneId ZONE=ZoneId.of("Asia/Shanghai");
    private final EntityManager em;
    private final CurrentUserService users;

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public ReceiptJournal(EntityManager em,CurrentUserService users){
        this.em=em;
        this.users=users;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record Split(@NotNull @Positive Long invoiceId,
            @NotNull @DecimalMin("0.01") @Digits(integer=14,fraction=2) BigDecimal value,
            @NotNull @PositiveOrZero @Digits(integer=14,fraction=2) BigDecimal expectedCollected) {}
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record Command(@NotNull @Positive Long accountId, @NotBlank @Size(max=64) String bankTrace,
            @NotNull @PastOrPresent LocalDate valueDate, @NotBlank @Size(max=100) String payer,
            @NotNull @DecimalMin("0.01") @Digits(integer=14,fraction=2) BigDecimal amount,
            @Size(max=200) String note,@NotEmpty @Size(max=50) List<@NotNull @Valid Split> lines) {}
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record LineView(Long invoiceId,String number,String value,String beforeAmount,String afterAmount){}
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record Slip(Long id,Long accountId,String accountCode,String bankTrace,String payer,
          LocalDate valueDate,String amount,String note,String enteredBy,LocalDateTime enteredAt,
          String reversedBy,LocalDateTime reversedAt,String reversalReason,String initialBalance,String initialFree,String voidBalance,String voidFree,List<LineView> lines){}
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record Ack(boolean replay,Slip receipt){}
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record Account(Long id,String code,String name,String currency,String balance,String free,String status){}
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record OpenItem(Long id,String number,String customer,String source,LocalDate due,
          String total,String collected,String remaining,String status,String owner){}
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record Page<T>(List<T> items,long total,int page){}
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record Position(String actor,String role,List<Account> accounts){}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private UserAccount actor(){
        UserAccount user=users.get();
        if(!user.isEnabled()||user.getRole()==UserAccount.Role.EMPLOYEE)
            throw new AccessDeniedException("仅财务和管理员可办理");
        return user;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private String clean(String raw,int limit,boolean required){
        String value=raw==null?"":raw.strip();
        if((required&&value.isBlank())||value.length()>limit||value.codePoints().anyMatch(Character::isISOControl))
            throw new BusinessException("请输入符合长度的单行内容");
        return value;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private static String money(BigDecimal value){return value.setScale(2).toPlainString();}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private CashAccount lock(Long id){
        CashAccount account=em.find(CashAccount.class,id,LockModeType.PESSIMISTIC_WRITE);
        if(account==null)throw new BusinessException("收款账户不存在");
        return account;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private Receivable invoice(Long id){
        Receivable row=em.find(Receivable.class,id,LockModeType.PESSIMISTIC_WRITE);
        if(row==null)throw new BusinessException("应收单不存在");
        return row;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private List<ReceiptLine> lines(Long receiptId){
        return em.createQuery("from ReceiptLine where receiptId=:id order by receivableId",ReceiptLine.class)
            .setParameter("id",receiptId).getResultList();
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private Slip slip(CashReceipt h){
        var children=lines(h.getId()).stream().map(r->{
            var ar=em.find(Receivable.class,r.getReceivableId());
            return new LineView(ar.getId(),ar.getReceivableNo(),money(r.getAmount()),
                money(r.getCollectedBefore()),money(r.getCollectedBefore().add(r.getAmount())));
        }).toList();
        return new Slip(h.getId(),h.getAccountId(),em.find(CashAccount.class,h.getAccountId()).getAccountCode(),
            h.getBankTrace(),h.getPayer(),h.getValueDate(),money(h.getAmount()),h.getNote(),h.getEnteredBy(),
            h.getEnteredAt(),h.getReversedBy(),h.getReversedAt(),h.getReversalReason(),money(h.getBalanceBefore()),money(h.getFreeBefore()),
            h.getReversalBalance()==null?null:money(h.getReversalBalance()),
            h.getReversalFree()==null?null:money(h.getReversalFree()),children);
    }


    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Position position(){
        var user=actor();
        var accounts=em.createQuery("from CashAccount order by accountCode",CashAccount.class).getResultList();
        return new Position(user.getUsername(),user.getRole().name(),accounts.stream()
            .map(a->new Account(a.getId(),a.getAccountCode(),a.getAccountName(),a.getCurrency(),money(a.getBalance()),
                money(a.getAvailableBalance()),a.getStatus())).toList());
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private String query(String key,int page){
        if(page<1||page>1000000)throw new BusinessException("页码错误");
        return "%"+clean(key,100,false).replace("!","!!").replace("%","!%").replace("_","!_")+"%";
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Page<OpenItem> items(String key,boolean open,int page){
        actor();
        String term=query(key,page);
        String clause=" from Receivable x where (x.receivableNo like :q escape '!' or x.customerName like :q escape '!' or "+
            "x.sourceDocument like :q escape '!')"+(open?" and x.receivedAmount<x.amount":"");
        long count=em.createQuery("select count(x)"+clause,Long.class).setParameter("q",term).getSingleResult();
        var data=em.createQuery("select x"+clause+" order by x.dueDate,x.id",Receivable.class)
            .setParameter("q",term).setFirstResult((page-1)*25).setMaxResults(25).getResultList();
        LocalDate today=LocalDate.now(ZONE);
        return new Page<>(data.stream().map(r->{
            var remaining=r.getAmount().subtract(r.getReceivedAmount());
            return new OpenItem(r.getId(),r.getReceivableNo(),r.getCustomerName(),r.getSourceDocument(),r.getDueDate(),
                money(r.getAmount()),money(r.getReceivedAmount()),money(remaining),
                remaining.signum()==0?"已结清":r.getDueDate().isBefore(today)?"已逾期":r.getStatus(),r.getOwner());
        }).toList(),count,page);
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Page<Slip> journal(String key,Long account,String status,int page){
        actor();
        String term=query(key,page);
        String clause=" from CashReceipt x where (x.bankTrace like :q escape '!' or x.payer like :q escape '!' "+
            "or x.enteredBy like :q escape '!' or exists(select l.id from ReceiptLine l,Receivable r where l.receivableId=r.id "+
            "and l.receiptId=x.id and r.receivableNo like :q escape '!'))"+
            (account==null?"":" and x.accountId=:account")+switch(status){
                case "open" -> " and x.reversedAt is null";
                case "void" -> " and x.reversedAt is not null";
                case "all" -> "";
                default -> throw new BusinessException("请核对流水状态");
            };
        var total=em.createQuery("select count(x)"+clause,Long.class).setParameter("q",term);
        var found=em.createQuery("select x"+clause+" order by x.id desc",CashReceipt.class).setParameter("q",term);
        if(account!=null){
            total.setParameter("account",account);
            found.setParameter("account",account);
        }
        var data=found.setFirstResult((page-1)*25).setMaxResults(25).getResultList();
        return new Page<>(data.stream().map(this::slip).toList(),total.getSingleResult(),page);
    }


    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private void adjust(CashAccount account,BigDecimal delta){
        try{account.applyDeposit(delta);}
        catch(IllegalArgumentException e){throw new PostingConflict(e.getMessage());}
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private Ack retry(CashReceipt posted,Command request,String who,String payer,String remark,Map<Long,Split> rows){
        var existing=lines(posted.getId());
        boolean same=who.equals(posted.getEnteredBy())&&payer.equals(posted.getPayer())&&
            remark.equals(posted.getNote())&&posted.getAmount().compareTo(request.amount())==0&&
            posted.getValueDate().equals(request.valueDate())&&rows.size()==existing.size()&&
            existing.stream().allMatch(r->{
                Split input=rows.get(r.getReceivableId());
                return input!=null && input.value().compareTo(r.getAmount())==0 &&
                    input.expectedCollected().compareTo(r.getCollectedBefore())==0;
            });
        if(!same||posted.getReversedBy()!=null)throw new PostingConflict("流水号已登记或冲销，请核对原单");
        return new Ack(true,slip(posted));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Ack collect(Command request){
        String who=actor().getUsername();
        String trace=clean(request.bankTrace(),64,true).toUpperCase(Locale.ROOT);
        if(!trace.matches("[A-Z0-9][A-Z0-9._/-]{0,63}"))throw new BusinessException("请核对银行流水号格式");
        String payer=clean(request.payer(),100,true);
        String note=clean(request.note(),200,false);
        var ordered=new TreeMap<Long,Split>();
        for(var split:request.lines()){
            if(split==null)throw new BusinessException("核销明细不能为空");
            if(ordered.putIfAbsent(split.invoiceId(),split)!=null)throw new BusinessException("同一张应收单请合并金额");
        }
        var total=ordered.values().stream().map(Split::value).reduce(BigDecimal.ZERO,BigDecimal::add);
        if(total.compareTo(request.amount())!=0)throw new BusinessException("分配合计与实际到账不一致");
        var account=lock(request.accountId());
        var previous=em.createQuery("from CashReceipt where accountId=:account and bankTrace=:trace",CashReceipt.class)
            .setParameter("account",account.getId()).setParameter("trace",trace).getResultList();
        if(!previous.isEmpty())return retry(previous.get(0),request,who,payer,note,ordered);
        if(!"正常".equals(account.getStatus())||!"CNY".equals(account.getCurrency()))
            throw new BusinessException("仅支持正常的人民币账户");
        var head=new CashReceipt(account.getId(),trace,payer,total,request.valueDate(),who,note,account);
        em.persist(head);
        String customer=null;
        for(var split:ordered.values()){
            var ar=invoice(split.invoiceId());
            if(customer!=null&&!ar.getCustomerName().equals(customer))throw new BusinessException("仅可合并同一客户的应收单");
            customer=ar.getCustomerName();
            if(ar.getReceivedAmount().compareTo(split.expectedCollected())!=0)
                throw new PostingConflict("应收金额已更新，请刷新重选："+ar.getReceivableNo());
            if(split.value().compareTo(ar.getAmount().subtract(ar.getReceivedAmount()))>0)
                throw new BusinessException("核销额超过未收余额："+ar.getReceivableNo());
            em.persist(new ReceiptLine(head.getId(),ar,split.value()));
            ar.recordReceipt(split.value());
        }
        adjust(account,total);
        em.flush();
        return new Ack(false,slip(head));
    }


    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Ack reverse(long id,String reason){
        UserAccount reviewer=actor();
        if(reviewer.getRole()!=UserAccount.Role.ADMIN)throw new AccessDeniedException("需管理员冲销");
        String who=reviewer.getUsername();
        String note=clean(reason,200,true);
        var ids=em.createQuery("select r.accountId from CashReceipt r where r.id=:id",Long.class)
            .setParameter("id",id).getResultList();
        if(ids.isEmpty())throw new BusinessException("流水不存在");
        var account=lock(ids.get(0));
        var head=em.find(CashReceipt.class,id,LockModeType.PESSIMISTIC_WRITE);
        if(who.equals(head.getEnteredBy()))throw new AccessDeniedException("经办人不能自行冲销");
        if(head.getReversedBy()!=null){
            if(who.equals(head.getReversedBy())&&note.equals(head.getReversalReason()))return new Ack(true,slip(head));
            throw new PostingConflict("流水已经冲销，请核对原始记录");
        }
        if(!"正常".equals(account.getStatus()))throw new BusinessException("账户非正常，请核对");
        var entries=lines(id);
        if(entries.isEmpty()||entries.stream().map(ReceiptLine::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add)
                .compareTo(head.getAmount())!=0)throw new PostingConflict("原始分录不完整，不能冲销");
        for(var line:entries){
            try{invoice(line.getReceivableId()).undoReceipt(line.getAmount(),LocalDate.now(ZONE));}
            catch(IllegalArgumentException e){throw new PostingConflict(e.getMessage());}
        }
        head.reverse(who,note,account);
        adjust(account,head.getAmount().negate());
        em.flush();
        return new Ack(false,slip(head));
    }
}
