/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
package cn.zhuatech.fms.controller;

import cn.zhuatech.fms.common.ApiResponse;
import cn.zhuatech.fms.service.ReceiptJournal;
import cn.zhuatech.fms.service.ReceiptJournal.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
@RestController
@RequestMapping("/api/fms/collections")
@PreAuthorize("hasAnyRole('ADMIN','FINANCE_MANAGER')")
public class ReceiptController {
    private final ReceiptJournal journal;
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public ReceiptController(ReceiptJournal journal){this.journal=journal;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @GetMapping("/position")
    public ApiResponse<Position> position(){return ApiResponse.ok(journal.position());}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @GetMapping("/invoices")
    public ApiResponse<Page<OpenItem>> invoices(@RequestParam(defaultValue="") String q,
            @RequestParam(defaultValue="true") boolean open,@RequestParam(defaultValue="1") int page){
        return ApiResponse.ok(journal.items(q,open,page));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @GetMapping
    public ApiResponse<Page<Slip>> list(@RequestParam(defaultValue="") String q,
           @RequestParam(required=false) Long account,@RequestParam(defaultValue="all") String status,
           @RequestParam(defaultValue="1") int page){
        return ApiResponse.ok(journal.journal(q,account,status,page));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @PostMapping
    public ApiResponse<Ack> post(@RequestBody @Valid Command data){
        return ApiResponse.ok(journal.collect(data));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record Correction(@NotBlank @Size(max=200) String reason){}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/reverse")
    public ApiResponse<Ack> reverse(@PathVariable long id,@Valid @RequestBody Correction body){
        return ApiResponse.ok(journal.reverse(id,body.reason()));
    }
}
