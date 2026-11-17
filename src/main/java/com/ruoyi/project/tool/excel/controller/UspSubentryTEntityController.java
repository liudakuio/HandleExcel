package com.ruoyi.project.tool.excel.controller;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.framework.web.controller.BaseController;
import com.ruoyi.project.tool.excel.domain.dto.UspSubentryTEntityUpdateDto;
import com.ruoyi.project.tool.excel.service.IUspSubentryTEntityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 物流单箱号信息接口（只读 + 生成修改语句）。
 * <p>
 * 本接口不提供任何写库能力：update-sql 只返回语句文本，由人工自行执行。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/tool/subentrytentity")
public class UspSubentryTEntityController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(UspSubentryTEntityController.class);

    private final IUspSubentryTEntityService uspSubentryTEntityService;

    public UspSubentryTEntityController(IUspSubentryTEntityService uspSubentryTEntityService) {
        this.uspSubentryTEntityService = uspSubentryTEntityService;
    }

    /**
     * 条件列表查询，物流单内码与箱号均可为空（为空即不过滤）。
     */
    @GetMapping("/list")
    public AjaxResult list(@RequestParam(value = "fentryid", required = false) Long fentryid,
                           @RequestParam(value = "sendboxno", required = false) String sendboxno) {
        try {
            return success(uspSubentryTEntityService.listByCondition(fentryid, sendboxno));
        } catch (Exception e) {
            log.error("查询物流单箱号信息失败，fentryid={}", fentryid, e);
            return error("查询物流单箱号信息失败：" + rootMessage(e));
        }
    }

    /**
     * 条件分页查询，pageSize 上限 500。
     */
    @GetMapping("/page")
    public AjaxResult page(@RequestParam(value = "fentryid", required = false) Long fentryid,
                           @RequestParam(value = "sendboxno", required = false) String sendboxno,
                           @RequestParam(value = "pageNum", defaultValue = "1") long pageNum,
                           @RequestParam(value = "pageSize", defaultValue = "20") long pageSize) {
        try {
            return success(uspSubentryTEntityService.pageByCondition(fentryid, sendboxno, pageNum, pageSize));
        } catch (Exception e) {
            log.error("分页查询物流单箱号信息失败，fentryid={}", fentryid, e);
            return error("分页查询物流单箱号信息失败：" + rootMessage(e));
        }
    }

    /**
     * 条件条数统计。
     */
    @GetMapping("/count")
    public AjaxResult count(@RequestParam(value = "fentryid", required = false) Long fentryid,
                            @RequestParam(value = "sendboxno", required = false) String sendboxno) {
        try {
            return success(uspSubentryTEntityService.countByCondition(fentryid, sendboxno));
        } catch (Exception e) {
            log.error("统计物流单箱号信息失败，fentryid={}", fentryid, e);
            return error("统计物流单箱号信息失败：" + rootMessage(e));
        }
    }

    /**
     * 生成单条明细的 UPDATE 语句文本（不写库）。
     * <p>
     * 请求体：{"fdetailid":123,"fentryid":1001,"sendboxno":"BX001","changes":{"fk_usp_net_weight":"12.50"}}
     */
    @PostMapping("/update-sql")
    public AjaxResult updateSql(@RequestBody UspSubentryTEntityUpdateDto dto) {
        try {
            return success(uspSubentryTEntityService.buildUpdateSql(dto));
        } catch (IllegalArgumentException e) {
            return error(e.getMessage());
        } catch (Exception e) {
            log.error("生成物流单修改语句失败，fdetailid={}", dto == null ? null : dto.getFdetailid(), e);
            return error("生成物流单修改语句失败：" + rootMessage(e));
        }
    }

    /**
     * 批量生成多条明细的 UPDATE 语句文本（不写库）。
     * <p>
     * 请求体为数组：[{"fdetailid":123,"changes":{"fk_usp_net_weight":"12.50"}}]
     */
    @PostMapping("/update-sql/batch")
    public AjaxResult updateSqlBatch(@RequestBody List<UspSubentryTEntityUpdateDto> rows) {
        try {
            return success(uspSubentryTEntityService.buildUpdateSqlBatch(rows));
        } catch (IllegalArgumentException e) {
            return error(e.getMessage());
        } catch (Exception e) {
            log.error("批量生成物流单修改语句失败，行数={}", rows == null ? 0 : rows.size(), e);
            return error("批量生成物流单修改语句失败：" + rootMessage(e));
        }
    }

    /**
     * 取出异常链中最具体的错误信息，便于前端直接展示。
     */
    private String rootMessage(Throwable e) {
        Throwable cause = e;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        String message = cause.getMessage();
        return (message == null || message.trim().isEmpty()) ? cause.getClass().getSimpleName() : message;
    }
}
