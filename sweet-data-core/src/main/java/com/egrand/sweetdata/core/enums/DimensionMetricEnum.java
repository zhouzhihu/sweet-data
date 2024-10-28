package com.egrand.sweetdata.core.enums;

public enum DimensionMetricEnum {

    DIMENSION("D", "维度"),
    NULL("N", "无"),

    METRIC("M", "度量");
    private final String code;
    private final String desc;

    DimensionMetricEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String code() {
        return this.code;
    }

    public String getDesc() {
        return this.desc;
    }
}
