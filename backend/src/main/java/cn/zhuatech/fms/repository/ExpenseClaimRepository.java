/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
package cn.zhuatech.fms.repository;
import cn.zhuatech.fms.model.ExpenseClaim;import org.springframework.data.jpa.repository.JpaRepository;import java.util.List;
/**
 * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
 */
public interface ExpenseClaimRepository extends JpaRepository<ExpenseClaim,Long>{/**
                                                                                  * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
                                                                                  */
List<ExpenseClaim> findAllByOrderByExpenseDateDesc();
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    List<ExpenseClaim> findBySubmittedByOrderByExpenseDateDescIdDesc(String login);

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    java.util.Optional<ExpenseClaim> findBySubmittedByAndRequestKey(String username,String requestKey);
}
