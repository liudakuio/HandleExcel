package com.ruoyi.project.tool.excel.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 包装明细实体，对应 public.tk_usp_packagelist。
 * <p>
 * 字段类型按 insertSql 公式的拼接方式推断：fentryid、fseq、fk_usp_package_weight、
 * fk_usp_packageunit 为数值，lotno/boxno/packageno/reno 为文本，crush_date 为时间。
 * 如与实际表结构不一致，直接调整字段类型即可。
 *
 * @author ruoyi
 */
@Data
@TableName("tk_usp_packagelist")
public class UspPackagelist {

    /** 单据内码 */
    private Long fentryid;

    /** 明细内码 */
    private Long fdetailid;

    /** 明细序号 */
    private Integer fseq;

    /** 批号 */
    private String fkUspSiLotno;

    /** 箱号 */
    private String fkUspBoxno;

    /** 包装号 */
    private String fkUspPackageno;

    /** 包装重量 */
    private BigDecimal fkUspPackageWeight;

    /** 包装单位 */
    private BigDecimal fkUspPackageunit;

    /** 备注 */
    private String fkUspReno;

    /** 压棒日期 */
    private LocalDateTime fkUspSiRodCrushDate;
}
