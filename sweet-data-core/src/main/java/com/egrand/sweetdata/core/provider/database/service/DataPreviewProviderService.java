package com.egrand.sweetdata.core.provider.database.service;

import com.egrand.sweetdata.core.provider.database.DataSourceWrap;
import com.egrand.sweetdata.core.provider.database.vo.PreviewDataVO;
import com.egrand.sweetdata.core.provider.database.vo.PreviewDownloadVO;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 数据预览接口
 */
public interface DataPreviewProviderService {

    /**
     * 数据预览
     * @param dataSourceWrap 数据源包装对象
     * @param previewDataVO 数据预览对象
     * @return
     */
    List<Map<String, Object>> previewData(DataSourceWrap dataSourceWrap, PreviewDataVO previewDataVO);

    /**
     * 下载预览数据
     * @param dataSourceWrap 数据源包装对象
     * @param previewDownloadVO 预览数据下载
     * @param response 响应
     * @throws IOException
     */
    void excelDownload(DataSourceWrap dataSourceWrap, PreviewDownloadVO previewDownloadVO, HttpServletResponse response);

    /**
     * 下载预览数据
     * @param dataSourceWrap 数据源包装对象
     * @param previewDownloadVO 预览数据下载
     * @param response 响应
     * @throws IOException
     */
    void excelDownloadByNativeSql(DataSourceWrap dataSourceWrap, PreviewDownloadVO previewDownloadVO, HttpServletResponse response);
}
