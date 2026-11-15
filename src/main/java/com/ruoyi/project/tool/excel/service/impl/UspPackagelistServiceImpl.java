package com.ruoyi.project.tool.excel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.project.tool.excel.domain.UspPackagelist;
import com.ruoyi.project.tool.excel.mapper.UspPackagelistMapper;
import com.ruoyi.project.tool.excel.service.IUspPackagelistService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * tk_usp_packagelist 只读查询实现：只调用 BaseMapper 的 selectList / selectPage / selectCount。
 *
 * @author ruoyi
 */
@Service
public class UspPackagelistServiceImpl implements IUspPackagelistService {

    private final UspPackagelistMapper uspPackagelistMapper;

    public UspPackagelistServiceImpl(UspPackagelistMapper uspPackagelistMapper) {
        this.uspPackagelistMapper = uspPackagelistMapper;
    }

    @Override
    public List<UspPackagelist> listByFentryid(Long fentryid) {
        return uspPackagelistMapper.selectList(buildQuery(fentryid));
    }

    @Override
    public Page<UspPackagelist> pageByFentryid(Long fentryid, long pageNum, long pageSize) {
        return uspPackagelistMapper.selectPage(new Page<>(pageNum, pageSize), buildQuery(fentryid));
    }

    @Override
    public long countByFentryid(Long fentryid) {
        Long count = uspPackagelistMapper.selectCount(buildQuery(fentryid));
        return count == null ? 0L : count;
    }

    /**
     * 只读查询条件：fentryid 可选，结果固定按 fentryid、fseq 升序。
     */
    private LambdaQueryWrapper<UspPackagelist> buildQuery(Long fentryid) {
        LambdaQueryWrapper<UspPackagelist> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(fentryid != null, UspPackagelist::getFentryid, fentryid)
                .orderByAsc(UspPackagelist::getFentryid)
                .orderByAsc(UspPackagelist::getFseq);
        return wrapper;
    }
}
