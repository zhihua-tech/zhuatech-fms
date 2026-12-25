/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
package cn.zhuatech.fms.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
@Entity
@Table(name="fms_receipt_line",uniqueConstraints=@UniqueConstraint(columnNames={"receipt_id","receivable_id"}))
public class ReceiptLine {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="receipt_id",nullable=false)
    private Long receiptId;
    @Column(name="receivable_id",nullable=false)
    private Long receivableId;
    @Column(name="amount",nullable=false,precision=16,scale=2)
    private BigDecimal amount;
    @Column(name="collected_before",nullable=false,precision=16,scale=2)
    private BigDecimal collectedBefore;

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    protected ReceiptLine(){}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public ReceiptLine(long receiptId,Receivable ar,BigDecimal amount){
        this.receiptId=receiptId;
        this.receivableId=ar.getId();
        this.amount=amount;
        this.collectedBefore=ar.getReceivedAmount();
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Long getId(){return id;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Long getReceiptId(){return receiptId;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Long getReceivableId(){return receivableId;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public BigDecimal getAmount(){return amount;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public BigDecimal getCollectedBefore(){return collectedBefore;}
}
