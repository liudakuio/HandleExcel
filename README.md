# 若依风格 Excel 处理示例（最轻量）

单页 HTML 上传 Excel → 后端 EasyExcel 读入 → 预留业务处理 TODO → 写出 xlsx 文件流 → 浏览器自动下载。
除了这条主链路，其余业务逻辑由使用者补充。

## 环境

- JDK 8、Maven 3.9
- Spring Boot 2.5.15、EasyExcel 3.3.4
- 依赖仅 `spring-boot-starter-web` + `easyexcel` + `lombok`（provided，编译期生效），无数据库、无安全框架
- `ExcelVo` 用 `@Data` 由 Lombok 生成 getter/setter；IDE 需安装 Lombok 插件并开启注解处理

## 运行

```bash
mvn "-Dmaven.resolver.transport=wagon" spring-boot:run
```

> JDK 8 + Maven 3.9 环境下，默认 resolver transport 下载 jar 阶段可能报 `Could not transfer artifact`，
> 必须加 `-Dmaven.resolver.transport=wagon`（PowerShell 下该参数必须带引号，否则会被拆成两个参数）；
> 打包同理：`mvn "-Dmaven.resolver.transport=wagon" package`。

启动后访问 <http://localhost:8080/index.html>。

## 接口

| 项 | 说明 |
| --- | --- |
| 地址 | `POST /tool/excel/process` |
| 请求 | `multipart/form-data`，字段 `file`（`.xlsx` / `.xls`，上限 20MB）、`insertFentryIds`（新增 fentryid，可空）、`updateFentryIds`（修改 fentryid，可空） |
| 成功 | `200` + `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet` 附件流，文件名 `处理结果.xlsx` |
| 失败 | `400` / `500` + `AjaxResult` JSON：`{"code":400,"msg":"错误原因"}` |

另有「修改物流单」专用接口：

| 地址 | `POST /tool/excel/update-logistics` |
| --- | --- |
| 请求 | `multipart/form-data`，字段 `file`（`.xlsx` / `.xls`，上限 20MB） |
| 成功 | `200` + xlsx 附件流，文件名 `修改物流单结果.xlsx`，`updateSql` 列写回生成的 UPDATE 语句 |
| 失败 | `400` / `500` + `AjaxResult` JSON |

物流单箱号信息的只读查询接口（`/tool/subentrytentity`）：

| 地址 | 说明 |
| --- | --- |
| `GET /tool/subentrytentity/list?fentryid=&sendboxno=` | 条件列表查询（箱号模糊匹配） |
| `GET /tool/subentrytentity/page?fentryid=&sendboxno=&pageNum=1&pageSize=20` | 条件分页查询，`pageSize` 上限 500 |
| `GET /tool/subentrytentity/count?fentryid=&sendboxno=` | 条件条数统计 |
| `POST /tool/subentrytentity/update-sql` | 生成单条 UPDATE 语句文本（不写库） |
| `POST /tool/subentrytentity/update-sql/batch` | 批量生成 UPDATE 语句文本（不写库） |

## 新增 / 修改 fentryid 规则

- 两个输入框均支持多个 fentryid：英文逗号、中文逗号、空格、换行都可作为分隔符，后端拆分去重后与 `fentryid` 列（I 列）精确匹配。
- 当前只做匹配统计：`insertSql`（J 列）与 `updateSql`（K 列）暂统一置空，新表 SQL 确定后再补充生成逻辑。
- 「修改 fentryid」本次仅随请求提交并参与统计，不生成 UPDATE 语句。

## 补充业务逻辑的位置

数据模型：`src/main/java/com/ruoyi/project/tool/excel/domain/ExcelVo.java`，字段依次为
`fk_usp_sendboxno`、`fk_usp_wxno`、`fk_usp_srcsubentryid`、`fseq`、`fk_usp_arrived`、`fk_usp_realqty`、
`fdetailid`、`fk_usp_detailqty`、`fentryid`，以及 `insertSql`、`updateSql`，
通过 `@ExcelProperty(value = "表头名", index = N)` 对应 Excel 第 1~11 列（A~K）。
除 `fseq` 为 `Integer` 外，其余业务字段均为 `String`。

业务逻辑集中在
`src/main/java/com/ruoyi/project/tool/excel/service/impl/ExcelProcessServiceImpl.java` 的
`doBusiness(List<ExcelVo> rows, String insertFentryIds, String updateFentryIds)` 方法：

- `rows.get(i).getFentryid()` 读取 I 列，用 `setFentryid(...)` 写回；空单元格通常为 `null`，按需判空
- 按 fentryid 分组给 `fseq` 递增编号，`fdetailid` 填雪花 ID
- `insertSql` / `updateSql` 当前统一置空，新表 SQL 确定后在匹配分支中补充
- 读入/写出、响应头、异常处理都已封装好，补充逻辑时无需改动 IO 代码
- 读入默认跳过第 1 行表头、写出会带表头；若上传文件无表头，在 `process` 的读入链上加
  `.headRowNumber(0)`，并在写出链上加 `.needHead(false)`

## 修改物流单（单按钮页面）

`src/main/resources/static/logistics.html` 是第二个独立页面：**页面上只有一个「修改物流单」按钮**。

流程：

1. 点击按钮 → 弹出系统文件选择框（`accept=".xlsx,.xls"`）；
2. 选中文件后前端自动以 `multipart/form-data` 提交到 `POST /tool/excel/update-logistics`；
3. 后端按 `LogisticsExcelVo` 读入采购物流单模板（20 列 A~T）→ 逐行定位物流单箱号明细 → 生成 `UPDATE` 语句写回结果文件的 `updateSql` 列（U 列）；
4. 前端把结果文件存成 `修改物流单结果.xlsx` 并自动下载。

后端只生成语句，**不会写回数据库**（数据源 `hikari.read-only: true` 亦是兜底）。

### 物流单 Excel 表头（A~T）

| 列 | 表头 | VO 字段 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
| A | 采购物流单 | `purchaseLogisticsBillno` | `String` | 采购物流单单号 |
| B | 收货通知单 | `receivingNoticeBillno` | `String` | 收货通知单单号 |
| C | fentryid | `fentryid` | `String` | 单据内码 |
| D | fdetailid | `fdetailid` | `String` | 明细内码 |
| E | fseq | `fseq` | `Integer` | 明细序号 |
| F | fk_usp_sendboxno | `fkUspSendboxno` | `String` | 箱号 |
| G | fk_usp_wxno | `fkUspWxno` | `String` | 委外单号 |
| H | fk_usp_issh | `fkUspIssh` | `String` | 是否收货 |
| I | fk_usp_associatedqty | `fkUspAssociatedqty` | `String` | 关联数量 |
| J | fk_usp_srcsubentryid | `fkUspSrcsubentryid` | `String` | 来源子单据内码 |
| K | fk_usp_arrived | `fkUspArrived` | `String` | 到货信息 |
| L | fk_usp_detailnum | `fkUspDetailnum` | `String` | 明细数量 |
| M | fk_usp_detailqty | `fkUspDetailqty` | `String` | 装箱数量 |
| N | fk_usp_supliot | `fkUspSupliot` | `String` | 供应商批号 |
| O | fk_usp_gross_weight | `fkUspGrossWeight` | `String` | 毛重 |
| P | fk_usp_length | `fkUspLength` | `String` | 长 |
| Q | fk_usp_net_weight | `fkUspNetWeight` | `String` | 净重 |
| R | fk_usp_volume | `fkUspVolume` | `String` | 体积 |
| S | fk_usp_height | `fkUspHeight` | `String` | 高 |
| T | fk_usp_width | `fkUspWidth` | `String` | 宽 |
| U | updateSql | `updateSql` | `String` | 输出列：生成的 UPDATE 语句（原文件可无此列） |

明细定位优先级：`fdetailid` → `fentryid` + `fseq` → `fentryid` + 箱号 → 箱号；
定位不到的行留空并记日志，不影响其它行。

### 物流单箱号信息实体

`src/main/java/com/ruoyi/project/tool/excel/domain/UspSubentryTEntity.java`，对应 `public.tk_usp_subentrytentity`：

| 列 | Java 字段 | 类型 | 说明 |
| --- | --- | --- | --- |
| `fentryid` | `fentryid` | `Long` | 单据内码 |
| `fdetailid` | `fdetailid` | `Long` | 明细内码（主键，`IdType.INPUT`） |
| `fseq` | `fseq` | `Integer` | 明细序号 |
| `fk_usp_sendboxno` | `fkUspSendboxno` | `String` | 箱号 |
| `fk_usp_wxno` | `fkUspWxno` | `String` | 委外单号 |
| `fk_usp_issh` | `fkUspIssh` | `String` | 是否收货 |
| `fk_usp_associatedqty` | `fkUspAssociatedqty` | `BigDecimal` | 关联数量（可空） |
| `fk_usp_srcsubentryid` | `fkUspSrcsubentryid` | `Long` | 来源子单据内码（可空） |
| `fk_usp_arrived` | `fkUspArrived` | `String` | 到货信息 |
| `fk_usp_detailnum` | `fkUspDetailnum` | `BigDecimal` | 明细数量（可空） |
| `fk_usp_detailqty` | `fkUspDetailqty` | `BigDecimal` | 装箱数量（可空） |
| `fk_usp_supliot` | `fkUspSupliot` | `String` | 供应商批号 |
| `fk_usp_gross_weight` | `fkUspGrossWeight` | `String` | 毛重 |
| `fk_usp_length` | `fkUspLength` | `String` | 长 |
| `fk_usp_net_weight` | `fkUspNetWeight` | `String` | 净重 |
| `fk_usp_volume` | `fkUspVolume` | `String` | 体积 |
| `fk_usp_height` | `fkUspHeight` | `String` | 高 |
| `fk_usp_width` | `fkUspWidth` | `String` | 宽 |

可修改列白名单（只有这些列会出现在 `SET` 子句，标识列 `fentryid` / `fdetailid` / `fseq` / `fk_usp_srcsubentryid` 禁止修改）：
`fk_usp_sendboxno`、`fk_usp_wxno`、`fk_usp_issh`、`fk_usp_associatedqty`、`fk_usp_arrived`、
`fk_usp_detailnum`、`fk_usp_detailqty`、`fk_usp_supliot`、`fk_usp_gross_weight`、`fk_usp_length`、
`fk_usp_net_weight`、`fk_usp_volume`、`fk_usp_height`、`fk_usp_width`。

文本列统一加单引号并把 `'` 转义成 `''`，数值列用 `-?\d+(\.\d+)?` 校验，不合法直接跳过该行。

## 已知限制

- 采用 `head(ExcelVo.class)` + `doReadSync()` 全量读入 + 内存写出，示例级数据量（20MB 以内）适用；
  大文件建议改为 `AnalysisEventListener` 分批读 + `ExcelWriter` 流式写出。
- `ExcelVo` 固定映射 11 列（A~I 业务列 + `insertSql` / `updateSql`），列数由注解决定。
- `insertSql` / `updateSql` 生成逻辑尚未实现，当前两个输入框只参与命中统计，两列统一置空。
- 成功返回文件流，因此不套 `AjaxResult` 包装；错误分支仍使用 `AjaxResult`，前端按 `response.ok` 分流。
- 未包含登录鉴权、数据库、全局异常处理、单元测试等工程能力。
- 「修改物流单」只生成 `UPDATE` 语句文本，不落库；执行前需人工核对语句与目标表。
- 物流单箱号信息表在截图中来自 `uspprod_de...` 库，而当前数据源为 `uspprod_scm`；
  若该表不在当前库中，查询与生成语句会返回数据库错误（前端原样透出后端 `msg` 便于定位）。
