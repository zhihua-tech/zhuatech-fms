/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
package cn.zhuatech.fms.repository;
import cn.zhuatech.fms.model.Receivable;import org.springframework.data.jpa.repository.JpaRepository;import java.util.List;import java.util.Optional;
/**
 * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
 */
public interface ReceivableRepository extends JpaRepository<Receivable,Long>{/**
                                                                              * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
                                                                              */
Optional<Receivable> findByReceivableNo(String no);/**
                                                                                                                                 * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
                                                                                                                                 */
List<Receivable> findAllByOrderByDueDateAsc();
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select r from Receivable r where r.id=:id")
    Optional<Receivable> lockForReceipt(@org.springframework.data.repository.query.Param("id") Long id);
}
