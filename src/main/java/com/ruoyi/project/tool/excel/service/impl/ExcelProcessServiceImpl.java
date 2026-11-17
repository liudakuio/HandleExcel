package com.ruoyi.project.tool.excel.service.impl;

import com.alibaba.excel.EasyExcel;
import com.ruoyi.common.utils.uuid.SnowflakeIdUtils;
import com.ruoyi.project.tool.excel.domain.ExcelVo;
import com.ruoyi.project.tool.excel.domain.LogisticsExcelVo;
import com.ruoyi.project.tool.excel.domain.UspReceivingBoxEntry;
import com.ruoyi.project.tool.excel.domain.UspSubentryTEntity;
import com.ruoyi.project.tool.excel.domain.dto.UspSubentryTEntityUpdateDto;
import com.ruoyi.project.tool.excel.mapper.UspPackagelistMapper;
import com.ruoyi.project.tool.excel.mapper.UspReceivingBoxEntryMapper;
import com.ruoyi.project.tool.excel.service.IExcelProcessService;
import com.ruoyi.project.tool.excel.service.IUspSubentryTEntityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * Excel 处理服务实现：只负责读写与调用业务扩展点，不含任何业务逻辑。
 *
 * @author ruoyi
 */
@Service
public class ExcelProcessServiceImpl implements IExcelProcessService {

    @Resource
    private UspReceivingBoxEntryMapper uspReceivingBoxEntryMapper;

    @Resource
    private IUspSubentryTEntityService uspSubentryTEntityService;

    private static final Logger log = LoggerFactory.getLogger(ExcelProcessServiceImpl.class);


    @Override
    public byte[] process(InputStream inputStream, String insertFentryIds, String updateFentryIds) throws IOException {
        // 1. 按 ExcelVo 的 @ExcelProperty(index) 读入；默认跳过第 1 行表头
        List<ExcelVo> rows = EasyExcel.read(inputStream)
                .head(ExcelVo.class)
                .autoCloseStream(false)
                .sheet()
                .doReadSync();

        // 2. 业务处理（唯一扩展点）
        List<ExcelVo> result = doBusiness(rows, insertFentryIds, updateFentryIds);

        // 3. 写出到内存流，由 Controller 以附件形式返回；写出时按 ExcelVo 的 value 生成表头
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        EasyExcel.write(outputStream)
                .head(ExcelVo.class)
                .sheet("处理结果")
                .doWrite(result == null ? Collections.<ExcelVo>emptyList() : result);
        return outputStream.toByteArray();
    }

    @Override
    public byte[] processLogistics(InputStream inputStream) throws IOException {
        // 1. 读入 ExcelVo，列结构与上传模板一致
        List<LogisticsExcelVo> rows = EasyExcel.read(inputStream)
                .head(LogisticsExcelVo.class)
                .autoCloseStream(false)
                .sheet()
                .doReadSync();

        // 2. 业务处理：匹配物流单箱号信息并生成 UPDATE 语句
        List<LogisticsExcelVo> result = doLogisticsBusiness(rows);

        // 3. 写出到内存流，由 Controller 以附件形式返回
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        EasyExcel.write(outputStream)
                .head(LogisticsExcelVo.class)
                .sheet("修改物流单结果")
                .doWrite(result == null ? Collections.<LogisticsExcelVo>emptyList() : result);
        return outputStream.toByteArray();
    }

    /**
     * 修改物流单业务：按明细内码匹配物流单箱号信息（public.tk_usp_subentrytentity），
     * 生成 UPDATE 语句写入结果文件的 updateSql 列。只生成语句，不写库。
     */
    private List<LogisticsExcelVo> doLogisticsBusiness(List<LogisticsExcelVo> rows) {
        if (rows == null || rows.isEmpty()) {
            return rows;
        }
        //存放行号的Map
        HashMap<String, Integer> integerHashMap = new HashMap<>();
        //缓存查询数据
        HashMap<String, UspSubentryTEntity> entityHashMap = new HashMap<>();
        for (LogisticsExcelVo row : rows) {
            row.setFdetailid(String.valueOf(SnowflakeIdUtils.nextId()));
            UspSubentryTEntity uspSubentryTEntity = null;
            if (!entityHashMap.containsKey(row.getPurchaseLogisticsBillno())) {
                uspSubentryTEntity = uspSubentryTEntityService.selectByCode(row.getPurchaseLogisticsBillno());
                entityHashMap.put(row.getPurchaseLogisticsBillno(), uspSubentryTEntity);
            } else {
                uspSubentryTEntity = entityHashMap.get(row.getPurchaseLogisticsBillno());
            }
            row.setFentryid(String.valueOf(uspSubentryTEntity.getFentryid()));
            row.setFseq(uspSubentryTEntity.getFseq());

            if (integerHashMap.containsKey(row.getFentryid())) {
                Integer current = integerHashMap.get(row.getFentryid());
                Integer add = current + 1;
                row.setFseq(add);
                integerHashMap.put(row.getFentryid(), add);
            } else {
                integerHashMap.put(row.getFentryid(), 1);
                row.setFseq(1);
            }
        }

        return rows;
    }

    @Override
    public List<ExcelVo> doBusiness(List<ExcelVo> rows, String insertFentryIds, String updateFentryIds) {
        System.out.println("进入成功");
        if (rows == null || rows.isEmpty()) {
            return rows;
        }

        HashMap<String, Integer> integerHashMap = new HashMap<>();
        for (ExcelVo row : rows) {
            if (row == null) {
                continue;
            }
            UspReceivingBoxEntry uspReceivingBoxEntry = uspReceivingBoxEntryMapper.selectByCode(row.getCode());
            // 原有逻辑：fdetailid 填雪花 ID，fseq 按 fentryid 分组从 1 递增
            row.setFdetailid(String.valueOf(SnowflakeIdUtils.nextId()));
            row.setFentryid(String.valueOf(uspReceivingBoxEntry.getFentryid()));
            if (integerHashMap.containsKey(row.getFentryid())) {
                Integer current = integerHashMap.get(row.getFentryid());
                Integer add = current + 1;
                row.setFseq(add);
                integerHashMap.put(row.getFentryid(), add);
            } else {
                integerHashMap.put(row.getFentryid(), 1);
                row.setFseq(1);
            }
        }

        System.out.println("=====打印去重后的entrtyid======");
        for (Map.Entry<String, Integer> entry : integerHashMap.entrySet()) {
            System.out.println(entry.getKey());
        }
//        log.info("fentryid 匹配完成（SQL 暂未生成）：新增输入 {} 个，修改输入 {} 个，数据行 {} 行，新增命中 {} 行，修改命中 {} 行",
//                insertIdSet.size(), updateIdSet.size(), rows.size(), insertMatchedRows, updateMatchedRows);
        return rows;
    }

    /**
     * 拆分「新增/修改 fentryid」输入：英文逗号、中文逗号、空白、换行均可作为分隔符。
     * 结果去空、去重并做数值归一化。
     */
    private Set<String> parseFentryIds(String raw) {
        Set<String> ids = new HashSet<>();
        if (raw == null || raw.trim().isEmpty()) {
            return ids;
        }
        for (String part : raw.split("[,，\\s]+")) {
            String id = normalizeFentryId(part);
            if (id != null && !id.isEmpty()) {
                ids.add(id);
            }
        }
        return ids;
    }

    /**
     * fentryid 归一化：去首尾空白，并把 Excel 数值单元格可能读出的 "1001.0" 归一为 "1001"。
     */
    private String normalizeFentryId(String fentryId) {
        if (fentryId == null) {
            return null;
        }
        String value = fentryId.trim();
        if (value.matches("-?\\d+\\.0+")) {
            value = value.substring(0, value.indexOf('.'));
        }
        return value;
    }
}
