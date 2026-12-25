/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
package cn.zhuatech.fms.service;

import cn.zhuatech.fms.common.BusinessException;
import cn.zhuatech.fms.dto.FinanceDto.*;
import cn.zhuatech.fms.model.*;
import cn.zhuatech.fms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cn.zhuatech.fms.common.PostingConflict;
import java.math.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
 */
@Service
@Transactional(readOnly=true)
public class FinanceService {
    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager manager;
    private final CurrentUserService current;
    private final CashAccountRepository accounts; private final ReceivableRepository receivables; private final PayableRepository payables; private final ExpenseClaimRepository expenses; private final BudgetRepository budgets;
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    public FinanceService(CurrentUserService current,CashAccountRepository accounts,ReceivableRepository receivables,PayableRepository payables,ExpenseClaimRepository expenses,BudgetRepository budgets){this.current=current;this.accounts=accounts;this.receivables=receivables;this.payables=payables;this.expenses=expenses;this.budgets=budgets;}

    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    public Dashboard dashboard(){
        var accountList=accounts.findAll(); var receivableList=receivables.findAllByOrderByDueDateAsc(); var payableList=payables.findAllByOrderByDueDateAsc(); var expenseList=expenses.findAllByOrderByExpenseDateDesc(); var budgetList=budgets.findByFiscalYearOrderByDepartmentAsc(LocalDate.now().getYear());
        BigDecimal cash=sum(accountList.stream().map(CashAccount::getBalance).toList());
        BigDecimal available=sum(accountList.stream().map(CashAccount::getAvailableBalance).toList());
        BigDecimal ar=sum(receivableList.stream().map(x->x.getAmount().subtract(x.getReceivedAmount())).toList());
        BigDecimal overdue=sum(receivableList.stream().filter(x->x.getDueDate().isBefore(LocalDate.now())&&!"已结清".equals(x.getStatus())).map(x->x.getAmount().subtract(x.getReceivedAmount())).toList());
        BigDecimal ap=sum(payableList.stream().map(x->x.getAmount().subtract(x.getPaidAmount())).toList());
        BigDecimal pending=sum(expenseList.stream().filter(x->"待审批".equals(x.getStatus())||"待付款".equals(x.getStatus())).map(ExpenseClaim::getAmount).toList());
        BigDecimal annual=sum(budgetList.stream().map(Budget::getAnnualAmount).toList()); BigDecimal actual=sum(budgetList.stream().map(Budget::getActualAmount).toList());
        BigDecimal rate=annual.signum()==0?BigDecimal.ZERO:actual.multiply(new BigDecimal("100")).divide(annual,1,RoundingMode.HALF_UP);
        return new Dashboard(cash,available,ar,overdue,ap,pending,rate,receivableList.stream().limit(6).map(ReceivableView::from).toList(),payableList.stream().limit(6).map(PayableView::from).toList());
    }
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    private BigDecimal sum(List<BigDecimal> values){return values.stream().reduce(BigDecimal.ZERO,BigDecimal::add);}
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    public List<AccountView> accounts(){return accounts.findAll().stream().map(AccountView::from).toList();}
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    public List<ReceivableView> receivables(){return receivables.findAllByOrderByDueDateAsc().stream().map(ReceivableView::from).toList();}
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    public List<PayableView> payables(){return payables.findAllByOrderByDueDateAsc().stream().map(PayableView::from).toList();}
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    public List<ExpenseView> expenses(){
        var who=current.get();
        var rows=who.getRole()==UserAccount.Role.EMPLOYEE
            ?expenses.findBySubmittedByOrderByExpenseDateDescIdDesc(who.getUsername())
            :expenses.findAllByOrderByExpenseDateDesc();
        return rows.stream().map(row->ExpenseView.forActor(row,who)).toList();
    }
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    public List<BudgetView> budgets(){return budgets.findByFiscalYearOrderByDepartmentAsc(LocalDate.now().getYear()).stream().map(BudgetView::from).toList();}
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    @Transactional public ReceivableView createReceivable(CreateReceivableRequest request){if(receivables.findByReceivableNo(request.receivableNo()).isPresent())throw new BusinessException("应收单号已存在");return ReceivableView.from(receivables.save(new Receivable(request.receivableNo(),request.customerName(),request.sourceDocument(),request.amount(),BigDecimal.ZERO,request.dueDate(),request.owner(),"待收款")));}
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    @Transactional
    public ReceivableView recordReceipt(Long id,RecordReceiptRequest request){
        if(request.amount().scale()>2 || request.amount().precision()-request.amount().scale()>14)
            throw new BusinessException("请核对收款金额位数");
        var item=receivables.lockForReceipt(id).orElseThrow(()->new BusinessException("应收记录不存在"));
        if(item.getReceivedAmount().add(request.amount()).compareTo(item.getAmount())>0)
            throw new BusinessException("收款金额不能超过剩余应收");
        item.recordReceipt(request.amount());
        return ReceivableView.from(item);
    }
    /**
     * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
     */
    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public ExpenseView submitExpense(SubmitExpenseRequest request){
        var user=current.get();
        if(request.requestKey()!=null){
            manager.lock(user,jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
            var prior=expenses.findBySubmittedByAndRequestKey(user.getUsername(),request.requestKey());
            if(prior.isPresent()){
                var row=prior.get();
                if(!request.purpose().strip().equals(row.getPurpose())||!request.category().strip().equals(row.getCategory())
                        ||!request.department().strip().equals(row.getDepartment())||!request.expenseDate().equals(row.getExpenseDate())
                        ||request.amount().compareTo(row.getAmount())!=0)
                    throw new PostingConflict("请求号已被使用，原申请内容不同");
                return ExpenseView.from(row);
            }
        }
        String no="BX-"+java.util.UUID.randomUUID().toString().replace("-","").substring(0,26);
        var claim=new ExpenseClaim(no,user.getDisplayName(),request.department().strip(),request.category().strip(),
            request.purpose().strip(),request.amount(),request.expenseDate(),"待审批");
        claim.submittedBy(user.getUsername(),request.requestKey());
        return ExpenseView.from(expenses.save(claim));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Transactional
    public ExpenseView reviewExpense(long id,DecisionRequest req){
        var checker=current.get();
        if(!checker.isEnabled()||checker.getRole()==UserAccount.Role.EMPLOYEE)
            throw new org.springframework.security.access.AccessDeniedException("需要财务复核权限");
        var item=manager.find(ExpenseClaim.class,id,jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
        if(item==null)throw new BusinessException("申请不存在");
        if(item.getSubmittedBy()==null)throw new BusinessException("历史申请请核对原始人员资料");
        if(item.getSubmittedBy().equals(checker.getUsername()))
            throw new org.springframework.security.access.AccessDeniedException("不能审批自己的申请");
        String note=req.note().strip();
        if(item.getReviewedBy()!=null){
            var code=req.budgetId()==null?null:budgets.findById(req.budgetId()).map(Budget::getBudgetNo).orElse("");
            if(item.getReviewedBy().equals(checker.getUsername())&&item.getDecisionNote().equals(note)
                    &&("APPROVE".equals(req.action())==(item.getBudgetRef()!=null))&&java.util.Objects.equals(code,item.getBudgetRef()))
                return ExpenseView.from(item);
            throw new PostingConflict("单据已处理，请刷新核对");
        }
        if(!"待审批".equals(item.getStatus()))throw new BusinessException("仅待审批申请可处理");
        Budget target=null;
        if("APPROVE".equals(req.action())){
            if(req.budgetId()==null)throw new BusinessException("请选择占用预算");
            target=manager.find(Budget.class,req.budgetId(),jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
            if(target==null||!target.getDepartment().equals(item.getDepartment())||
                   item.getExpenseDate().getYear()!=target.getFiscalYear())throw new BusinessException("预算与费用部门或年度不符");
            try{target.reserve(item.getAmount());}
            catch(IllegalArgumentException e){throw new BusinessException(e.getMessage());}
        }else if(req.budgetId()!=null)throw new BusinessException("退回时不可占用预算");
        item.review(checker.getUsername(),note,target);
        manager.flush();
        return ExpenseView.from(item);
    }
}
