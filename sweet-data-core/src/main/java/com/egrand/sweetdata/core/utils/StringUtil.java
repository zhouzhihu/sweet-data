package com.egrand.sweetdata.core.utils;

import org.springframework.util.StringUtils;

import java.util.UUID;

/**
 * 字符串工具
 * <pre>
 *     继承spring的StringUtils工具,并实现自己的一些逻辑处理
 * </pre>
 */
public class StringUtil extends StringUtils {

    private static final char SEPARATOR = '_';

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

    /**
     * 驼峰转下划线
     * createTime > create_time
     *
     * @param param
     * @return
     */
    public static String camelToUnderline(String param) {
        if (param == null || "".equals(param.trim())) {
            return "";
        }
        int len = param.length();
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            char c = param.charAt(i);
            if (Character.isUpperCase(c)) {
                sb.append(SEPARATOR);
                sb.append(Character.toLowerCase(c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

}

