package com.ruoyi.project.tool.excel.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 采购收货单箱号信息实体，对应 public.tk_usp_receivingboxentry。
 * <p>
 * 字段类型按数据库定义映射：int8 → Long，int4 → Integer，numeric(23,10) → BigDecimal，
 * varchar → String。fdetailid 为主键，由业务侧雪花 ID 赋值，故使用 IdType.INPUT。
 *
 * @author ruoyi
 */
@Data
@TableName(value = "tk_usp_receivingboxentry", schema = "public")
public class UspReceivingBoxEntry {

    /** 单据内码 */
    private Long fentryid;

    /** 明细内码（主键） */
    @TableId(value = "fdetailid", type = IdType.INPUT)
    private Long fdetailid;

    /** 明细序号 */
    private Integer fseq;

    /** 箱号 */
    private String fkUspSendboxno;

    /** 委外单号 */
    private String fkUspWxno;

    /** 到货信息 */
    private String fkUspArrived;

    /** 来源子单据内码 */
    private Long fkUspSrcsubentryid;

    /** 明细数量 */
    private BigDecimal fkUspDetailqty;

    /** 实际数量 */
    private BigDecimal fkUspRealqty;
}
