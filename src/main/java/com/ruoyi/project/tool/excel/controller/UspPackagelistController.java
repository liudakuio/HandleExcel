package com.ruoyi.project.tool.excel.controller;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.project.tool.excel.service.IUspPackagelistService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * tk_usp_packagelist 只读查询接口。
 * <p>
 * 示例：
 * <ul>
 *     <li>GET /tool/packagelist/list?fentryid=1001</li>
 *     <li>GET /tool/packagelist/page?fentryid=1001&amp;pageNum=1&amp;pageSize=10</li>
 *     <li>GET /tool/packagelist/count?fentryid=1001</li>
 * </ul>
 * 不提供任何新增、修改、删除接口。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/tool/packagelist")
public class UspPackagelistController extends BaseController {

    private final IUspPackagelistService uspPackagelistService;

    public UspPackagelistController(IUspPackagelistService uspPackagelistService) {
        this.uspPackagelistService = uspPackagelistService;
    }

    /**
     * 条件列表查询，fentryid 不传时查询全部。
     */
    @GetMapping("/list")
    public AjaxResult list(@RequestParam(value = "fentryid", required = false) Long fentryid) {
        return success(uspPackagelistService.listByFentryid(fentryid));
    }

    /**
     * 分页查询，fentryid 不传时查询全部。
     */
    @GetMapping("/page")
    public AjaxResult page(@RequestParam(value = "fentryid", required = false) Long fentryid,
                           @RequestParam(value = "pageNum", defaultValue = "1") long pageNum,
                           @RequestParam(value = "pageSize", defaultValue = "10") long pageSize) {
        return success(uspPackagelistService.pageByFentryid(fentryid, pageNum, pageSize));
    }

    /**
     * 条数统计。
     */
    @GetMapping("/count")
    public AjaxResult count(@RequestParam(value = "fentryid", required = false) Long fentryid) {
        return success(uspPackagelistService.countByFentryid(fentryid));
    }
}
