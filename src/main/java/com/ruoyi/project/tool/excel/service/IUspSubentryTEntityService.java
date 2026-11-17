package com.ruoyi.project.tool.excel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.project.tool.excel.domain.UspSubentryTEntity;
import com.ruoyi.project.tool.excel.domain.dto.UspSubentryTEntityUpdateDto;

import java.util.List;
import java.util.Map;

/**
 * 物流单箱号信息服务（只读）。
 * <p>
 * 查询能力之外，仅提供「生成 UPDATE 语句文本」的纯字符串拼装方法，
 * 任何方法都不会把数据写回数据库。
 *
 * @author ruoyi
 */
public interface IUspSubentryTEntityService {

    /**
     * 按物流单内码 / 箱号过滤查询箱号明细列表，条件为空时查全部。
     * 结果按 fentryid、fseq 升序。
     *
     * @param fentryid  物流单内码，可为空
     * @param sendboxno 箱号，模糊匹配，可为空
     * @return 明细列表
     */
    List<UspSubentryTEntity> listByCondition(Long fentryid, String sendboxno);

    /**
     * 按物流单内码 / 箱号过滤分页查询，pageSize 上限 500。
     *
     * @param fentryid  物流单内码，可为空
     * @param sendboxno 箱号，模糊匹配，可为空
     * @param pageNum   页码，从 1 开始
     * @param pageSize  每页条数，最大 500
     * @return 分页结果
     */
    Page<UspSubentryTEntity> pageByCondition(Long fentryid, String sendboxno, long pageNum, long pageSize);

    /**
     * 按物流单内码 / 箱号过滤统计条数。
     *
     * @param fentryid  物流单内码，可为空
     * @param sendboxno 箱号，模糊匹配，可为空
     * @return 命中条数
     */
    long countByCondition(Long fentryid, String sendboxno);

    /**
     * 生成单条明细的 UPDATE 语句文本（不执行任何写操作）。
     *
     * @param dto 明细内码与待修改列
     * @return 含 fdetailid、sendboxno、fields（实际修改的列）、sql（语句文本）
     * @throws IllegalArgumentException 参数非法、列不在白名单或记录不存在
     */
    Map<String, Object> buildUpdateSql(UspSubentryTEntityUpdateDto dto);

    /**
     * 批量生成多条明细的 UPDATE 语句文本（不执行任何写操作）。
     * <p>
     * 先用一次 IN 查询批量校验记录是否存在，再逐条拼装语句，整体复杂度 O(n)。
     *
     * @param rows 明细内码与待修改列的集合
     * @return 每项含 fdetailid、sendboxno、fields、sql
     * @throws IllegalArgumentException 参数非法、列不在白名单或记录不存在
     */
    List<Map<String, Object>> buildUpdateSqlBatch(List<UspSubentryTEntityUpdateDto> rows);

    /**
     * 批量生成多条明细的 UPDATE 语句文本（不执行任何写操作），跳过库中不存在的记录。
     * <p>
     * 用于 Excel 批处理场景：匹配不到的行留空，不影响其余行。
     *
     * @param rows 明细内码与待修改列的集合
     * @return 每项含 fdetailid、sendboxno、fields、sql
     */
    List<Map<String, Object>> buildUpdateSqlForExisting(List<UspSubentryTEntityUpdateDto> rows);

    /**
     * 按关键列定位明细并生成 UPDATE 语句文本（不执行任何写操作）。
     * <p>
     * 定位优先级：fdetailid → fentryid + fseq → fentryid + 箱号 → 箱号；
     * 箱号只用于定位，不与库中箱号做一致性校验（Excel 行的箱号可能正是待写入的新值）。
     *
     * @param dto 明细内码 / 单据内码 / 序号 / 箱号 与待修改列
     * @return 含 fdetailid、sendboxno、fields、sql；未定位到明细时返回 null
     */
    Map<String, Object> buildUpdateSqlByKey(UspSubentryTEntityUpdateDto dto);

    UspSubentryTEntity selectByCode(String purchaseLogisticsBillno);
}
