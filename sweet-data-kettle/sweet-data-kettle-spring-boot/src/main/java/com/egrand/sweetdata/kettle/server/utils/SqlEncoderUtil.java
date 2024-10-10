package com.egrand.sweetdata.kettle.server.utils;

import org.pentaho.di.core.encryption.KettleTwoWayPasswordEncoder;

/**
 * sql编码处理
 */
public class SqlEncoderUtil {
    public static final KettleTwoWayPasswordEncoder PASSWORD_ENCODER = new KettleTwoWayPasswordEncoder();

    /**
     * 加密
     *
     * @param sql
     * @return
     */
    public static String encode(String sql) {
        return PASSWORD_ENCODER.encode(sql, false);
    }

    /**
     * 解密
     *
     * @param sql
     * @return
     */
    public static String decode(String sql) {
        return PASSWORD_ENCODER.decode(sql, false);
    }
}
