```
public R<List<GcmcwcVo>> getAllGcmcwcList(@Valid @RequestBody SlgcwcymaztzqkhzPageListBo bo) {
    PageParam pageParam = BeanCopyUtils.copy(bo,new PageParam());
    Page<GcmcwcVo> page = ymazwctzService.getAllGcmcwcList(pageParam,bo);
    return R.ok(page);
}

public void exportAllGcmcwcData(@Valid @RequestBody SlgcwcymaztzqkhzPageListBo bo) {
    Page<GcmcwcVo> page = ymazwctzService.getAllGcmcwcList(null,bo);
    List<GcmcwcVo> data = page.getRecords();
    try {
        final javax.servlet.http.HttpServletResponse response = ServletUtils.getResponse();
        FileUtils.setAttachmentResponseHeader(response, "水利工程完成移民安置投资情况汇总台账"+ DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN)+".xls");
        EasyExcel.write(response.getOutputStream(),GcmcwcVo.class)
                .excelType(ExcelTypeEnum.XLS)
                //一定要设置true，否则写入结束时不会自动关闭文件流
                .autoCloseStream(true)
                .sheet("Sheet1")
                .doWrite(data);
    }catch (Exception e){
        e.printStackTrace();
        R.serviceException("导出移民安置完成投资情况汇总失败",e.getMessage());
    }
}
```