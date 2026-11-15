package com.ruoyi.project.tool.excel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.project.tool.excel.domain.UspReceivingBoxEntry;
import org.apache.ibatis.annotations.Param;

/**
 * 采购收货单箱号信息 Mapper，对应 public.tk_usp_receivingboxentry。
 * <p>
 * 自定义 SQL 见 resources/mapper/tool/excel/UspReceivingBoxEntryMapper.xml。
 *
 * @author ruoyi
 */
public interface UspReceivingBoxEntryMapper extends BaseMapper<UspReceivingBoxEntry> {

    /**
     * 按箱号查询单条记录，取 fseq 最小的一条。
     *
     * @param code 箱号（fk_usp_sendboxno）
     * @return 箱号信息，不存在时返回 null
     */
    UspReceivingBoxEntry selectByCode(@Param("code") String code);
}
