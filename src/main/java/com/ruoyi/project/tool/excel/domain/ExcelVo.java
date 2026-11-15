package com.ruoyi.project.tool.excel.domain;

import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.project.tool.excel.converter.NullableIntegerConverter;
import lombok.Data;

/**
 * Excel 行数据对象：按 @ExcelProperty 的 index 与上传文件的列一一对应。
 * <p>
 * 列顺序：A~I 为业务数据，J 为 insertSql，K 为 updateSql。
 * 除 fseq 用 Integer 外，其余业务字段统一用 String，兼容 Excel 中文本/数值混写。
 *
 * @author ruoyi
 */
@Data
public class ExcelVo {

    /** A 列：fk_usp_sendboxno */
    @ExcelProperty(value = "fk_usp_sendboxno", index = 0)
    private String fkUspSendboxno;

    /** B 列：fk_usp_wxno */
    @ExcelProperty(value = "fk_usp_wxno", index = 1)
    private String fkUspWxno;

    /** C 列：fk_usp_srcsubentryid */
    @ExcelProperty(value = "fk_usp_srcsubentryid", index = 2)
    private String fkUspSrcsubentryid;

    /** D 列：fseq，空单元格读入为 null */
    @ExcelProperty(value = "fseq", index = 3, converter = NullableIntegerConverter.class)
    private Integer fseq;

    /** E 列：fk_usp_arrived */
    @ExcelProperty(value = "fk_usp_arrived", index = 4)
    private String fkUspArrived;

    /** F 列：fk_usp_realqty */
    @ExcelProperty(value = "fk_usp_realqty", index = 5)
    private String fkUspRealqty;

    /** G 列：fdetailid */
    @ExcelProperty(value = "fdetailid", index = 6)
    private String fdetailid;

    /** H 列：fk_usp_detailqty */
    @ExcelProperty(value = "fk_usp_detailqty", index = 7)
    private String fkUspDetailqty;

    /** I 列：fentryid */
    @ExcelProperty(value = "fentryid", index = 8)
    private String fentryid;

    /** J 列：insertSql，新表公式确定前暂不生成 */
    @ExcelProperty(value = "insertSql", index = 9)
    private String insertSql;

    /** K 列：updateSql，后续补充 */
    @ExcelProperty(value = "updateSql", index = 10)
    private String code;
}
