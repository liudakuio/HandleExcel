package com.ruoyi.project.tool.excel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.project.tool.excel.domain.UspSubentryTEntity;
import com.ruoyi.project.tool.excel.domain.dto.UspSubentryTEntityUpdateDto;
import com.ruoyi.project.tool.excel.mapper.UspSubentryTEntityMapper;
import com.ruoyi.project.tool.excel.service.IUspSubentryTEntityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 物流单箱号信息服务实现（只读）。
 * <p>
 * 查询只调用 BaseMapper 的 selectList / selectPage / selectCount 与 XML 中的两条 SELECT；
 * 「修改物流单」仅在内存中拼装 UPDATE 语句文本，不会执行任何写操作。
 *
 * @author ruoyi
 */
@Service
public class UspSubentryTEntityServiceImpl implements IUspSubentryTEntityService {

    private static final Logger log = LoggerFactory.getLogger(UspSubentryTEntityServiceImpl.class);

    /** 单页最大条数，与分页插件上限保持一致 */
    private static final long MAX_PAGE_SIZE = 500L;

    /** 生成语句时的目标表（带 schema，避免受 search_path 影响） */
    private static final String TABLE_NAME = "public.tk_usp_subentrytentity";

    /** 数值型列的校验正则 */
    private static final Pattern NUMERIC_PATTERN = Pattern.compile("-?\\d+(\\.\\d+)?");

    /**
     * 允许修改的列白名单（有序，保证同一输入产出稳定可 diff 的 SQL）。
     * <p>
     * fentryid、fdetailid、fseq、fk_usp_srcsubentryid 属于标识列，禁止出现在 SET 子句。
     */
    private static final Map<String, ColumnType> UPDATABLE_COLUMNS = new LinkedHashMap<>();

    static {
        UPDATABLE_COLUMNS.put("fk_usp_sendboxno", ColumnType.STRING);
        UPDATABLE_COLUMNS.put("fk_usp_wxno", ColumnType.STRING);
        UPDATABLE_COLUMNS.put("fk_usp_issh", ColumnType.STRING);
        UPDATABLE_COLUMNS.put("fk_usp_associatedqty", ColumnType.NUMERIC);
        UPDATABLE_COLUMNS.put("fk_usp_arrived", ColumnType.STRING);
        UPDATABLE_COLUMNS.put("fk_usp_detailnum", ColumnType.NUMERIC);
        UPDATABLE_COLUMNS.put("fk_usp_detailqty", ColumnType.NUMERIC);
        UPDATABLE_COLUMNS.put("fk_usp_supliot", ColumnType.STRING);
        UPDATABLE_COLUMNS.put("fk_usp_gross_weight", ColumnType.STRING);
        UPDATABLE_COLUMNS.put("fk_usp_length", ColumnType.STRING);
        UPDATABLE_COLUMNS.put("fk_usp_net_weight", ColumnType.STRING);
        UPDATABLE_COLUMNS.put("fk_usp_volume", ColumnType.STRING);
        UPDATABLE_COLUMNS.put("fk_usp_height", ColumnType.STRING);
        UPDATABLE_COLUMNS.put("fk_usp_width", ColumnType.STRING);
    }

    private final UspSubentryTEntityMapper uspSubentryTEntityMapper;

    public UspSubentryTEntityServiceImpl(UspSubentryTEntityMapper uspSubentryTEntityMapper) {
        this.uspSubentryTEntityMapper = uspSubentryTEntityMapper;
    }

    @Override
    public List<UspSubentryTEntity> listByCondition(Long fentryid, String sendboxno) {
        return uspSubentryTEntityMapper.selectList(buildQuery(fentryid, sendboxno));
    }

    @Override
    public Page<UspSubentryTEntity> pageByCondition(Long fentryid, String sendboxno, long pageNum, long pageSize) {
        long safePageNum = pageNum < 1 ? 1L : pageNum;
        long safePageSize = pageSize < 1 ? 10L : Math.min(pageSize, MAX_PAGE_SIZE);
        return uspSubentryTEntityMapper.selectPage(new Page<>(safePageNum, safePageSize),
                buildQuery(fentryid, sendboxno));
    }

    @Override
    public long countByCondition(Long fentryid, String sendboxno) {
        Long count = uspSubentryTEntityMapper.selectCount(buildQuery(fentryid, sendboxno));
        return count == null ? 0L : count;
    }

    @Override
    public Map<String, Object> buildUpdateSql(UspSubentryTEntityUpdateDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("请求参数不能为空");
        }
        if (dto.getFdetailid() == null) {
            throw new IllegalArgumentException("明细内码(fdetailid)不能为空");
        }
        Map<String, Object> changes = normalizeChanges(dto.getChanges());

        UspSubentryTEntity entity = uspSubentryTEntityMapper.selectById(dto.getFdetailid());
        if (entity == null) {
            throw new IllegalArgumentException("明细内码 " + dto.getFdetailid() + " 在物流单箱号信息中不存在");
        }
        assertMatch(entity, dto);
        return buildItem(entity, changes);
    }

    @Override
    public List<Map<String, Object>> buildUpdateSqlBatch(List<UspSubentryTEntityUpdateDto> rows) {
        return buildItems(rows, true);
    }

    @Override
    public List<Map<String, Object>> buildUpdateSqlForExisting(List<UspSubentryTEntityUpdateDto> rows) {
        return buildItems(rows, false);
    }

    @Override
    public Map<String, Object> buildUpdateSqlByKey(UspSubentryTEntityUpdateDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("请求参数不能为空");
        }
        Map<String, Object> changes = normalizeChanges(dto.getChanges());
        UspSubentryTEntity entity = resolveTarget(dto);
        if (entity == null) {
            return null;
        }
        if (dto.getFentryid() != null && !dto.getFentryid().equals(entity.getFentryid())) {
            log.info("单据内码 {} 与明细内码 {} 不匹配，已跳过", dto.getFentryid(), dto.getFdetailid());
            return null;
        }
        return buildItem(entity, changes);
    }

    @Override
    public UspSubentryTEntity selectByCode(String purchaseLogisticsBillno) {
        UspSubentryTEntity entity = uspSubentryTEntityMapper.selectByCode(purchaseLogisticsBillno);
        return entity;
    }

    /**
     * 按关键列定位明细：fdetailid → fentryid + fseq → fentryid + 箱号 → 箱号。
     */
    private UspSubentryTEntity resolveTarget(UspSubentryTEntityUpdateDto dto) {
        if (dto.getFdetailid() != null) {
            return uspSubentryTEntityMapper.selectById(dto.getFdetailid());
        }
        String boxno = (dto.getSendboxno() == null || dto.getSendboxno().trim().isEmpty())
                ? null : dto.getSendboxno().trim();
        if (dto.getFentryid() != null && dto.getFseq() != null) {
            return uspSubentryTEntityMapper.selectByFentryidAndSeq(dto.getFentryid(), dto.getFseq());
        }
        if (dto.getFentryid() != null && boxno != null) {
            return uspSubentryTEntityMapper.selectByFentryidAndSendboxno(dto.getFentryid(), boxno);
        }
        if (boxno != null) {
            return uspSubentryTEntityMapper.selectBySendboxno(boxno);
        }
        return null;
    }

    /**
     * 批量拼装修改语句。
     *
     * @param rows   待生成语句的明细
     * @param strict true 表示记录不存在时抛异常；false 表示跳过不存在的记录
     */
    private List<Map<String, Object>> buildItems(List<UspSubentryTEntityUpdateDto> rows, boolean strict) {
        if (rows == null || rows.isEmpty()) {
            throw new IllegalArgumentException("没有需要生成语句的明细");
        }
        List<Long> ids = new ArrayList<>(rows.size());
        for (UspSubentryTEntityUpdateDto dto : rows) {
            if (dto == null) {
                throw new IllegalArgumentException("请求参数不能为空");
            }
            if (dto.getFdetailid() == null) {
                throw new IllegalArgumentException("明细内码(fdetailid)不能为空");
            }
            ids.add(dto.getFdetailid());
        }

        List<UspSubentryTEntity> entities = uspSubentryTEntityMapper.selectByFdetailids(ids);
        Map<Long, UspSubentryTEntity> entityMap = new HashMap<>();
        if (entities != null) {
            for (UspSubentryTEntity entity : entities) {
                entityMap.put(entity.getFdetailid(), entity);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>(rows.size());
        for (UspSubentryTEntityUpdateDto dto : rows) {
            try {
                UspSubentryTEntity entity = entityMap.get(dto.getFdetailid());
                if (entity == null) {
                    if (strict) {
                        throw new IllegalArgumentException("明细内码 " + dto.getFdetailid() + " 在物流单箱号信息中不存在");
                    }
                    log.info("明细内码 {} 在物流单箱号信息中不存在，已跳过", dto.getFdetailid());
                    continue;
                }
                assertMatch(entity, dto);
                Map<String, Object> changes = normalizeChanges(dto.getChanges());
                result.add(buildItem(entity, changes));
            } catch (IllegalArgumentException e) {
                if (strict) {
                    throw e;
                }
                log.warn("跳过明细内码 {}：{}", dto.getFdetailid(), e.getMessage());
            }
        }
        log.info("生成物流单修改语句 {} 条（仅生成文本，未写库）", result.size());
        return result;
    }

    /**
     * 只读查询条件：物流单内码精确匹配，箱号模糊匹配；结果固定按 fentryid、fseq 升序。
     */
    private LambdaQueryWrapper<UspSubentryTEntity> buildQuery(Long fentryid, String sendboxno) {
        String boxno = (sendboxno == null || sendboxno.trim().isEmpty()) ? null : sendboxno.trim();
        LambdaQueryWrapper<UspSubentryTEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(fentryid != null, UspSubentryTEntity::getFentryid, fentryid)
                .like(boxno != null, UspSubentryTEntity::getFkUspSendboxno, boxno)
                .orderByAsc(UspSubentryTEntity::getFentryid)
                .orderByAsc(UspSubentryTEntity::getFseq);
        return wrapper;
    }

    /**
     * 校验入参中的单据内码 / 箱号与库中记录是否一致，避免改错行。
     */
    private void assertMatch(UspSubentryTEntity entity, UspSubentryTEntityUpdateDto dto) {
        if (dto.getFentryid() != null && !dto.getFentryid().equals(entity.getFentryid())) {
            throw new IllegalArgumentException("明细内码 " + dto.getFdetailid() + " 不属于物流单 " + dto.getFentryid());
        }
        String boxno = dto.getSendboxno();
        if (boxno != null && !boxno.trim().isEmpty()
                && !boxno.trim().equals(entity.getFkUspSendboxno())) {
            throw new IllegalArgumentException("明细内码 " + dto.getFdetailid() + " 的箱号与 " + boxno.trim() + " 不一致");
        }
    }

    /**
     * 校验待修改列：列名必须在白名单内，并按白名单顺序重排，保证输出稳定可 diff。
     */
    private Map<String, Object> normalizeChanges(Map<String, Object> changes) {
        if (changes == null || changes.isEmpty()) {
            throw new IllegalArgumentException("没有需要修改的列");
        }
        Map<String, Object> normalized = new LinkedHashMap<>();
        for (String column : UPDATABLE_COLUMNS.keySet()) {
            for (Map.Entry<String, Object> entry : changes.entrySet()) {
                if (entry.getKey() != null && column.equals(entry.getKey().trim().toLowerCase(Locale.ROOT))) {
                    normalized.put(column, entry.getValue());
                }
            }
        }
        if (normalized.isEmpty()) {
            StringBuilder invalid = new StringBuilder();
            for (String column : changes.keySet()) {
                if (invalid.length() > 0) {
                    invalid.append("、");
                }
                invalid.append(column);
            }
            throw new IllegalArgumentException("不允许修改以下列：" + invalid);
        }
        return normalized;
    }

    /**
     * 组装单条明细的返回体：明细内码、箱号、实际修改的列与语句文本。
     */
    private Map<String, Object> buildItem(UspSubentryTEntity entity, Map<String, Object> changes) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("fdetailid", entity.getFdetailid());
        item.put("sendboxno", entity.getFkUspSendboxno());
        item.put("fields", new ArrayList<>(changes.keySet()));
        item.put("sql", buildSql(entity, changes));
        return item;
    }

    /**
     * 拼装 UPDATE 语句文本：只做字符串拼接，不执行任何写操作。
     */
    private String buildSql(UspSubentryTEntity entity, Map<String, Object> changes) {
        StringBuilder sets = new StringBuilder();
        for (Map.Entry<String, Object> entry : changes.entrySet()) {
            if (sets.length() > 0) {
                sets.append(", ");
            }
            sets.append(entry.getKey()).append(" = ").append(renderValue(entry.getKey(), entry.getValue()));
        }
        return "UPDATE " + TABLE_NAME + " SET " + sets + " WHERE fdetailid = " + entity.getFdetailid() + ";";
    }


    /**
     * 渲染字面量：文本列加引号并转义单引号，数值列做格式校验。
     */
    private String renderValue(String column, Object value) {
        ColumnType type = UPDATABLE_COLUMNS.get(column);
        if (value == null) {
            return "NULL";
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return type == ColumnType.NUMERIC ? "NULL" : "''";
        }
        if (type == ColumnType.NUMERIC) {
            if (!NUMERIC_PATTERN.matcher(text).matches()) {
                throw new IllegalArgumentException("列 " + column + " 需要填写数值，当前值：" + text);
            }
            return text;
        }
        return "'" + text.replace("'", "''") + "'";
    }

    /** 可修改列的值类型 */
    private enum ColumnType {
        /** 文本列 */
        STRING,
        /** 数值列 */
        NUMERIC
    }
}
