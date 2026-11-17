package com.ruoyi.project.tool.excel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.project.tool.excel.domain.UspSubentryTEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 物流单箱号信息 Mapper，对应 public.tk_usp_subentrytentity。
 * <p>
 * 只承载 SELECT：Service 层不会调用任何 insert / update / delete 方法，
 * 「修改物流单」仅生成 UPDATE 语句文本供人工执行。
 * <p>
 * 自定义 SQL 见 resources/mapper/tool/excel/UspSubentryTEntityMapper.xml。
 *
 * @author ruoyi
 */
public interface UspSubentryTEntityMapper extends BaseMapper<UspSubentryTEntity> {

    /**
     * 按箱号查询单条记录，取 fseq 最小的一条。
     *
     * @param sendboxno 箱号（fk_usp_sendboxno）
     * @return 箱号信息，不存在时返回 null
     */
    UspSubentryTEntity selectBySendboxno(@Param("sendboxno") String sendboxno);

    /**
     * 批量按明细内码查询，用于批量生成修改语句时一次性校验记录是否存在。
     *
     * @param fdetailids 明细内码集合
     * @return 命中的明细记录
     */
    List<UspSubentryTEntity> selectByFdetailids(@Param("fdetailids") List<Long> fdetailids);

    /**
     * 按单据内码 + 明细序号定位明细，命中多条时取 fdetailid 最小的一条。
     *
     * @param fentryid 单据内码
     * @param fseq     明细序号
     * @return 命中的明细，不存在时返回 null
     */
    UspSubentryTEntity selectByFentryidAndSeq(@Param("fentryid") Long fentryid, @Param("fseq") Integer fseq);

    /**
     * 按单据内码 + 箱号定位明细，命中多条时取 fseq 最小的一条。
     *
     * @param fentryid  单据内码
     * @param sendboxno 箱号
     * @return 命中的明细，不存在时返回 null
     */
    UspSubentryTEntity selectByFentryidAndSendboxno(@Param("fentryid") Long fentryid,
                                                     @Param("sendboxno") String sendboxno);

    UspSubentryTEntity selectByCode(String purchaseLogisticsBillno);
}
