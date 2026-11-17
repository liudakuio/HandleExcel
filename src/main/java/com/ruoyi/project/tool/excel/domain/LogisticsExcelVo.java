package com.ruoyi.project.tool.excel.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.project.tool.excel.converter.NullableIntegerConverter;
import lombok.Data;

/**
 * 物流单 Excel 行数据对象：对应采购物流单导出模板的 20 列表头（A~T）。
 * <p>
 * 除 fseq 用 Integer 外，其余字段统一用 String，兼容 Excel 中文本/数值混写。
 * 第 21 列 updateSql 为输出列：写入后端生成的 UPDATE 语句文本，原文件可无此列。
 *
 * @author ruoyi
 */
@Data
public class LogisticsExcelVo {

    /** A 列：采购物流单 */
    @ExcelProperty(value = "采购物流单", index = 0)
    private String purchaseLogisticsBillno;

    /** B 列：收货通知单 */
    @ExcelProperty(value = "收货通知单", index = 1)
    private String receivingNoticeBillno;

    /** C 列：fentryid，单据内码 */
    @ExcelProperty(value = "fentryid", index = 2)
    private String fentryid;

    /** D 列：fdetailid，明细内码 */
    @ExcelProperty(value = "fdetailid", index = 3)
    private String fdetailid;

    /** E 列：fseq，空单元格读入为 null */
    @ExcelProperty(value = "fseq", index = 4, converter = NullableIntegerConverter.class)
    private Integer fseq;

    /** F 列：fk_usp_sendboxno，箱号 */
    @ExcelProperty(value = "fk_usp_sendboxno", index = 5)
    private String fkUspSendboxno;

    /** G 列：fk_usp_wxno，委外单号 */
    @ExcelProperty(value = "fk_usp_wxno", index = 6)
    private String fkUspWxno;

    /** H 列：fk_usp_issh，是否收货 */
    @ExcelProperty(value = "fk_usp_issh", index = 7)
    private String fkUspIssh;

    /** I 列：fk_usp_associatedqty，关联数量 */
    @ExcelProperty(value = "fk_usp_associatedqty", index = 8)
    private String fkUspAssociatedqty;

    /** J 列：fk_usp_srcsubentryid，来源子单据内码 */
    @ExcelProperty(value = "fk_usp_srcsubentryid", index = 9)
    private String fkUspSrcsubentryid;

    /** K 列：fk_usp_arrived，到货信息 */
    @ExcelProperty(value = "fk_usp_arrived", index = 10)
    private String fkUspArrived;

    /** L 列：fk_usp_detailnum，明细数量 */
    @ExcelProperty(value = "fk_usp_detailnum", index = 11)
    private String fkUspDetailnum;

    /** M 列：fk_usp_detailqty，装箱数量 */
    @ExcelProperty(value = "fk_usp_detailqty", index = 12)
    private String fkUspDetailqty;

    /** N 列：fk_usp_supliot，供应商批号 */
    @ExcelProperty(value = "fk_usp_supliot", index = 13)
    private String fkUspSupliot;

    /** O 列：fk_usp_gross_weight，毛重 */
    @ExcelProperty(value = "fk_usp_gross_weight", index = 14)
    private String fkUspGrossWeight;

    /** P 列：fk_usp_length，长 */
    @ExcelProperty(value = "fk_usp_length", index = 15)
    private String fkUspLength;

    /** Q 列：fk_usp_net_weight，净重 */
    @ExcelProperty(value = "fk_usp_net_weight", index = 16)
    private String fkUspNetWeight;

    /** R 列：fk_usp_volume，体积 */
    @ExcelProperty(value = "fk_usp_volume", index = 17)
    private String fkUspVolume;

    /** S 列：fk_usp_height，高 */
    @ExcelProperty(value = "fk_usp_height", index = 18)
    private String fkUspHeight;

    /** T 列：fk_usp_width，宽 */
    @ExcelProperty(value = "fk_usp_width", index = 19)
    private String fkUspWidth;

    /** U 列：updateSql，输出列 —— 后端生成的 UPDATE 语句文本 */
    @ExcelProperty(value = "updateSql", index = 20)
    private String updateSql;
}

