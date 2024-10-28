package com.egrand.sweetdata.kettle.server.database.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import java.util.List;

/**
 * 连接信息.
 */
public class ConnectionDetailVO {

    /**
     * 连接信息.
     */
    private ConnectionBean connection;

    /**
     * 获取连接对象.
     *
     * @return 连接对象
     */
    public ConnectionBean getConnection() {
        return connection;
    }

    /**
     * 设置连接对象.
     *
     * @param connection 连接信息.
     */
    public void setConnection(ConnectionBean connection) {
        this.connection = connection;
    }

    @Override
    public String toString() {
        return "ConnectionDetailVO{" + "connection=" + connection + '}';
    }

    /**
     * 内部类连接对象.
     */
    @Data
    @ToString
    public static class ConnectionBean {

        /**
         * 连接名称.
         */
        private String name;

        /**
         * Host地址.
         */
        private String server;

        /**
         * 数据库类型.
         */
        private String type;

        /**
         * 连接方式.
         */
        private String access;

        /**
         * 数据库.
         */
        private String database;

        /**
         * 端口.
         */
        private String port;

        /**
         * 用户名.
         */
        private String username;

        /**
         * 密码.
         */
        private String password;

        /**
         * 服务器类型.
         */
        @SuppressWarnings("checkstyle:MemberName")
        private String server_type;

        /**
         * 高级参数.
         */
        private AttributesBean attributes;

        /**
         * 内部属性信息.
         */
        @Data
        public static class AttributesBean {

            /**
             * 属性信息集合.
             */
            private List<AttributeBean> attribute;


            /**
             * 单个属性信息内部类.
             */
            @Data
            @AllArgsConstructor
            @NoArgsConstructor
            public static class AttributeBean {

                /**
                 * 属性key.
                 */
                private String code;

                /**
                 * 属性value.
                 */
                private String attribute;

                /**
                 * 中文.
                 */
                private String label;
            }
        }
    }

}
