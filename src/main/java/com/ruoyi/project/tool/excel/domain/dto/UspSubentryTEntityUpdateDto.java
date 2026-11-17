package com.ruoyi.project.tool.excel.domain.dto;

import lombok.Data;

import java.util.Map;

/**
 * 修改物流单（生成 UPDATE 语句）的请求入参。
 * <p>
 * 只承载传输内容，不含任何 SQL / 持久化逻辑；Service 仅据此拼装 UPDATE 语句文本，
 * 不会把任何内容写回数据库。
 *
 * @author ruoyi
 */
@Data
public class UspSubentryTEntityUpdateDto {

    /** 明细内码（主键，必填） */
    private Long fdetailid;

    /** 单据内码（可选，仅用于存在性校验） */
    private Long fentryid;

    /** 明细序号（可选，用于按单据内码 + 序号定位明细） */
    private Integer fseq;

    /** 箱号（可选：HTTP 接口用于存在性校验，Excel 流程用于定位明细） */
    private String sendboxno;

    /** 待修改列，key 为真实 snake_case 列名，value 为新值；仅白名单列允许提交 */
    private Map<String, Object> changes;
}
