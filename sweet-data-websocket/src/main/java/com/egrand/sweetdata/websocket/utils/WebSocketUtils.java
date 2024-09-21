package com.egrand.sweetdata.websocket.utils;

public class WebSocketUtils {

    /**
     * 序列化
     * @param payload 消息内容
     * @param pTypes 获取参数类型集合
     * @return
     */
    public static Object[] serializeMessage(String payload, Class<?>[] pTypes) {
        int pCount = pTypes.length;
        int index = payload.indexOf(",");
        String msgType = index == -1 ? payload : payload.substring(0, index);
        if (pCount == 0) {
            return new Object[0];
        } else {
            Object[] pValues = new Object[pCount];
            for (int i = 0; i < pCount; i++) {
                Class<?> pType = pTypes[i];
                if (pType == String.class) {
                    int subIndex = payload.indexOf(",", index + 1);
                    if (subIndex > -1) {
                        pValues[i] = payload.substring(index + 1, index = subIndex);
                    } else if (index > -1) {
                        pValues[i] = payload.substring(index + 1);
                    }
                } else {
                    pValues[i] = JsonUtils.readValue(payload, pType);
                }
            }
            return pValues;
        }
    }
}
