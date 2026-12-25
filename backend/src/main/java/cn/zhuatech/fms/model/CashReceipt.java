/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
package cn.zhuatech.fms.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
@Entity
@Table(name="fms_cash_receipt",uniqueConstraints=@UniqueConstraint(columnNames={"account_id","bank_trace"}))
public class CashReceipt {
    @Column(precision=16,scale=2,nullable=false)
    private BigDecimal balanceBefore;
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public BigDecimal getBalanceBefore(){return balanceBefore;}
    @Column(precision=16,scale=2,nullable=false)
    private BigDecimal freeBefore;
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public BigDecimal getFreeBefore(){return freeBefore;}
    @Column(precision=16,scale=2,nullable=true)
    private BigDecimal reversalBalance;
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public BigDecimal getReversalBalance(){return reversalBalance;}
    @Column(precision=16,scale=2,nullable=true)
    private BigDecimal reversalFree;
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public BigDecimal getReversalFree(){return reversalFree;}
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="account_id",nullable=false)
    private Long accountId;
    @Column(name="bank_trace",nullable=false,length=64)
    private String bankTrace;
    @Column(name="payer",nullable=false,length=100)
    private String payer;
    @Column(name="amount",nullable=false,precision=16,scale=2)
    private BigDecimal amount;
    @Column(name="value_date",nullable=false)
    private LocalDate valueDate;
    @Column(name="entered_by",nullable=false,length=40)
    private String enteredBy;
    @Column(name="entered_at",nullable=false)
    private LocalDateTime enteredAt;
    @Column(name="note",nullable=false,length=200)
    private String note;
    @Column(name="reversed_by",length=40)
    private String reversedBy;
    @Column(name="reversed_at")
    private LocalDateTime reversedAt;
    @Column(name="reversal_reason",length=200)
    private String reversalReason;

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    protected CashReceipt(){}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public CashReceipt(long account,String trace,String customer,BigDecimal amount,LocalDate date,String actor,String note,CashAccount ledger){
        this.balanceBefore=ledger.getBalance();
        this.freeBefore=ledger.getAvailableBalance();
        this.accountId=account;
        this.bankTrace=trace;
        this.payer=customer;
        this.amount=amount;
        this.valueDate=date;
        this.enteredBy=actor;
        this.note=note;
        this.enteredAt=LocalDateTime.now(ZoneId.of("Asia/Shanghai"));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public void reverse(String login,String reason,CashAccount ledger){
        if(reversedBy!=null)throw new IllegalStateException("流水已冲销");
        this.reversalBalance=ledger.getBalance();
        this.reversalFree=ledger.getAvailableBalance();
        this.reversedAt=LocalDateTime.now(ZoneId.of("Asia/Shanghai"));
        this.reversedBy=login;
        this.reversalReason=reason;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Long getId(){return id;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Long getAccountId(){return accountId;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getBankTrace(){return bankTrace;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getPayer(){return payer;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public BigDecimal getAmount(){return amount;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public LocalDate getValueDate(){return valueDate;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getEnteredBy(){return enteredBy;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public LocalDateTime getEnteredAt(){return enteredAt;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getNote(){return note;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getReversedBy(){return reversedBy;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public LocalDateTime getReversedAt(){return reversedAt;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getReversalReason(){return reversalReason;}
}
