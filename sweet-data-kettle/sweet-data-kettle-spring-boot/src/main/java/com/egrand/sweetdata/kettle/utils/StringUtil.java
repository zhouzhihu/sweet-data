package com.egrand.sweetdata.kettle.utils;

import org.springframework.util.StringUtils;

import java.util.UUID;

/**
 * 字符串工具
 * <pre>
 *     继承spring的StringUtils工具,并实现自己的一些逻辑处理
 * </pre>
 */
public class StringUtil extends StringUtils {

    /**
     * 生成一个全局唯一的标识符（UUID）并移除其中的连字符。
     *
     * @return 无连字符的UUID字符串。
     */
    public static String generateUniqueId() {
        UUID uuid = UUID.randomUUID();
        return new StringBuilder()
                .append(uuid.toString().replace("-", ""))
                .toString();
    }

}

