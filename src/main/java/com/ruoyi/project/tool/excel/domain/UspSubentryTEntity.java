package com.ruoyi.project.tool.excel.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 物流单箱号信息实体，对应 public.tk_usp_subentrytentity。
 * <p>
 * 字段类型按数据库定义映射：int8 → Long，int4 → Integer，numeric(23,10) → BigDecimal，
 * varchar / char → String。fdetailid 为主键，由业务侧雪花 ID 赋值，故使用 IdType.INPUT。
 * 可空列（fk_usp_associatedqty、fk_usp_srcsubentryid、fk_usp_detailnum、fk_usp_detailqty）
 * 使用包装类型，允许为 null。
 * <p>
 * 本实体仅用于只读查询，Service 层不会对其执行任何写操作。
 *
 * @author ruoyi
 */
@Data
@TableName(value = "tk_usp_subentrytentity", schema = "public")
public class UspSubentryTEntity {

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

    /** 是否收货 */
    private String fkUspIssh;

    /** 关联数量 */
    private BigDecimal fkUspAssociatedqty;

    /** 来源子单据内码 */
    private Long fkUspSrcsubentryid;

    /** 到货信息 */
    private String fkUspArrived;

    /** 明细数量 */
    private BigDecimal fkUspDetailnum;

    /** 明细数量（装箱数量） */
    private BigDecimal fkUspDetailqty;

    /** 供应商批号 */
    private String fkUspSupliot;

    /** 毛重 */
    private String fkUspGrossWeight;

    /** 长 */
    private String fkUspLength;

    /** 净重 */
    private String fkUspNetWeight;

    /** 体积 */
    private String fkUspVolume;

    /** 高 */
    private String fkUspHeight;

    /** 宽 */
    private String fkUspWidth;
}
