package com.ruoyi.project.tool.excel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.project.tool.excel.domain.UspPackagelist;

import java.util.List;

/**
 * tk_usp_packagelist 只读查询服务。
 * <p>
 * 仅暴露查询能力，不提供新增、修改、删除方法。
 *
 * @author ruoyi
 */
public interface IUspPackagelistService {

    /**
     * 按 fentryid 查询明细列表（fentryid 为空时查询全部），按 fentryid、fseq 升序。
     */
    List<UspPackagelist> listByFentryid(Long fentryid);

    /**
     * 按 fentryid 分页查询，fentryid 为空时查询全部。
     */
    Page<UspPackagelist> pageByFentryid(Long fentryid, long pageNum, long pageSize);

    /**
     * 按 fentryid 统计条数，fentryid 为空时统计全表。
     */
    long countByFentryid(Long fentryid);
}
