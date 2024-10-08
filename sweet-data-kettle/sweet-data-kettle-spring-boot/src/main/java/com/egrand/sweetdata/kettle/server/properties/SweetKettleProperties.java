package com.egrand.sweetdata.kettle.server.properties;

import com.egrand.sweetdata.core.utils.FileUtil;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import java.nio.charset.Charset;

/**
 * 配置在yml文件中的常量数据
 */
@ConfigurationProperties(prefix = "sweet.kettle")
@Data
public class SweetKettleProperties {

    /**
     * 日志文件输出路径
     */
    public static String logFilePath;

    /**
     * kettle编码设置
     */
    public static Charset encoding;

	/**
	 * ktr或kjb文件保存路径，单个文件执行的时候需要保存ktr、kjb文件
	 */
	public static String uploadPath;

	/**
	 * kettle所在路径，初始化会自动生成.kettle文件在该目录,kettle.properties,repositories.xml,shared.xml都在里面
	 */
	public static String kettleHome;

	/**
	 * kettle插件包所在路径 eg: D:\Development\kettle\8.3\data-integration\plugins
	 */
	public static String kettlePluginPackages;

	/**
	 * 刷新视图接口路径
	 */
	public static String vmUrl;

	/**
	 * 物化视图获取方式，0，通过DBlink查询源库所有物化视图，1查询维护视图
	 */
	public static String refreshType;

	/**
	 * Spoon界面URL
	 */
	private String spoonUrl;

	/**
	 * 驱动路径
	 */
	private String drivesDir;

	public void setLogFilePath(String logFilePath) {
        SweetKettleProperties.logFilePath = FileUtil.replaceSeparator(logFilePath);
    }

    public void setEncoding(Charset encoding) {
        SweetKettleProperties.encoding = encoding;
    }

	public void setUploadPath(String uploadPath) {
		SweetKettleProperties.uploadPath = uploadPath;
	}

	public void setKettleHome(String kettleHome) {
		SweetKettleProperties.kettleHome = kettleHome;
	}

	public void setKettlePluginPackages(String kettlePluginPackages) {
		SweetKettleProperties.kettlePluginPackages = kettlePluginPackages;
	}

	public void setVmUrl(String vmUrl) { SweetKettleProperties.vmUrl = vmUrl;
	}
}
