package com.ruoyi.project.tool.excel.service;

import com.ruoyi.project.tool.excel.domain.ExcelVo;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Excel 处理服务
 *
 * @author ruoyi
 */
public interface IExcelProcessService {

    /**
     * 读入 Excel → 业务处理 → 写出 xlsx 字节
     *
     * @param inputStream     上传文件输入流，由调用方负责关闭
     * @param insertFentryIds 「新增 fentryid」输入值，多个值以逗号/空白分隔，可为空
     * @param updateFentryIds 「修改 fentryid」输入值，本次仅接收预留，不参与计算
     * @return 处理后 Excel 文件的字节内容
     */
    byte[] process(InputStream inputStream, String insertFentryIds, String updateFentryIds) throws IOException;

    /**
     * 【唯一业务扩展点】使用者在此补充详细业务逻辑，默认原样返回。
     * <p>
     * insertFentryIds / updateFentryIds 当前只参与命中统计，
     * insertSql、updateSql 暂统一置空，待新表 SQL 确定后再补充。
     *
     * @param rows            按 ExcelVo 字段映射读入的行数据
     * @param insertFentryIds 新增 fentryid，多个值以逗号/空白分隔，可为空
     * @param updateFentryIds 修改 fentryid，多个值以逗号/空白分隔，可为空
     * @return 需要写出的行数据
     */
    List<ExcelVo> doBusiness(List<ExcelVo> rows, String insertFentryIds, String updateFentryIds);

    /**
     * 修改物流单：读入 Excel → 匹配物流单箱号信息 → 生成 UPDATE 语句 → 写出 xlsx 字节。
     * <p>
     * 仅生成语句文本写入结果文件的 updateSql 列，不会写回数据库。
     *
     * @param inputStream 上传文件输入流，由调用方负责关闭
     * @return 处理后 Excel 文件的字节内容
     * @throws IOException 读写失败
     */
    byte[] processLogistics(InputStream inputStream) throws IOException;
}
