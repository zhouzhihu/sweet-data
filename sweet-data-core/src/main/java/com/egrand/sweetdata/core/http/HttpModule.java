package com.egrand.sweetdata.core.http;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.*;
import org.springframework.http.client.OkHttp3ClientHttpRequestFactory;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * http 模块
 *
 */
public class HttpModule {

    /**
     * RestTemplate
     */
    private RestTemplate template;

    /**
     * Http请求方法，默认为GET
     */
    private HttpMethod method = HttpMethod.GET;

    /**
     * 请求实体
     */
    private HttpEntity<Object> entity = null;

    /**
     * 请求Body
     */
    private Object requestBody;

    /**
     * Http请求头
     */
    private final HttpHeaders httpHeaders = new HttpHeaders();

    /**
     * URL参数
     */
    private final MultiValueMap<String, Object> params = new LinkedMultiValueMap<>();

    /**
     * Form参数
     */
    private final MultiValueMap<String, Object> data = new LinkedMultiValueMap<>();

    private final Map<String, ?> variables = new HashMap<>();

    /**
     * 响应类型
     */
    private Class<?> responseType = String.class;

    /**
     * 连接url
     */
    private String url;

    public HttpModule() {
        this.template = createRestTemplate();
    }

    public HttpModule(RestTemplate template, String url) {
        this.template = template;
        this.url = url;
    }

    /**
     * 创建连接
     * @param url 目标URL
     * @return
     */
    public HttpModule connect(String url) {
        return new HttpModule(this.template, url);
    }

    /**
     * 本地服务调用
     * @param serviceName 服务名
     * @param path 路径
     * @return
     */
    public HttpModule connectService(String serviceName, String path) {
        return new HttpModule(this.template, "http://" + serviceName + path);
    }

    /**
     * 设置请求方法，默认GET
     * @param method 请求方法
     * @return
     */
    public HttpModule method(HttpMethod method) {
        this.method = method;
        return this;
    }

    /**
     * 设置`ContentType`
     * @param contentType Content-Type值
     * @return
     */
    public HttpModule contentType(String contentType) {
        return contentType(MediaType.parseMediaType(contentType));
    }

    /**
     * 设置`ContentType`
     * @param mediaType Content-Type值
     * @return
     */
    public HttpModule contentType(MediaType mediaType) {
        this.httpHeaders.setContentType(mediaType);
        return this;
    }

    /**
     * 设置`RequestBody`
     * @param requestBody RequestBody
     * @return
     */
    public HttpModule body(Object requestBody) {
        this.requestBody = requestBody;
        return this;
    }

    /**
     * 设置header
     * @param key header名
     * @param value header值
     * @return
     */
    public HttpModule header(String key, String value) {
        httpHeaders.add(key, value);
        return this;
    }

    /**
     * 批量设置header
     * @param values
     * @return
     */
    public HttpModule header(Map<String, Object> values) {
        values.entrySet()
                .stream()
                .filter(it -> it.getValue() != null)
                .forEach(entry -> header(entry.getKey(), entry.getValue().toString()));
        return this;
    }

    /**
     * 设置URL参数
     * @param key 参数名
     * @param values 参数值
     * @return
     */
    public HttpModule param(String key, Object... values) {
        if (values != null) {
            for (Object value : values) {
                this.params.add(key, value);
            }
        }
        return this;
    }

    /**
     *批量设置URL参数
     * @param values 参数值
     * @return
     */
    public HttpModule param(Map<String, Object> values) {
        values.forEach((key, value) -> param(key, Objects.toString(value, "")));
        return this;
    }

    /**
     * 设置form参数
     * @param key 参数名
     * @param values 参数值
     * @return
     */
    public HttpModule data(String key, Object... values) {
        if (values != null) {
            for (Object value : values) {
                this.data.add(key, value);
            }
        }
        return this;
    }

    /**
     * 批量设置form参数
     * @param values 参数值
     * @return
     */
    public HttpModule data(Map<String, Object> values) {
        values.forEach((key, value) -> data(key, Objects.toString(value, "")));
        return this;
    }

    /**
     * 设置返回值为`byte[]`
     * @return
     */
    public HttpModule expectBytes() {
        this.responseType = byte[].class;
        return this;
    }

    /**
     * 设置返回值为`JSONObject`
     * @return
     */
    public HttpModule expectJson() {
        this.responseType = JSONObject.class;
        return this;
    }

    /**
     * 发送`POST`请求
     * @return
     */
    public ResponseEntity<?> post() {
        this.method(HttpMethod.POST);
        return this.execute();
    }

    /**
     * 封装通用的JSON Post请求，利用回调函数接收返回响应内容
     * @param url 请求URL
     * @param values 参数值，headers代表请求头，params代表参数，body代表请求体
     * @param functions 回调函数集合，第一个函数代表调用成功回调函数，第二个函数代表调用失败回调函数
     */
    public void post(String url, Map<String, Object> values, Function<Object, Object>... functions) {
        HttpModule httpModule = this.connect(url)
                .method(HttpMethod.POST)
                .expectJson()
                .contentType("application/json")
                .header(HttpHeaders.ACCEPT_CHARSET, StandardCharsets.UTF_8.toString());
        if (null != values && values.size() != 0) {
            // 获取header参数
            if (values.containsKey("headers")) {
                httpModule.header(JSONUtil.toBean(JSONUtil.parseObj(values.get("headers")), Map.class));
            }
            // 获取param参数
            if (values.containsKey("params")) {
                httpModule.param(JSONUtil.toBean(JSONUtil.parseObj(values.get("params")), Map.class));
            }
            // 获取body参数
            if (values.containsKey("body")) {
                httpModule.body(values.get("body"));
            }
        }
        httpModule.executeWithCallBack(functions);
    }

    /**
     * "发送`GET`请求"
     * @return
     */
    public ResponseEntity<?> get() {
        this.method(HttpMethod.GET);
        return this.execute();
    }

    /**
     * 封装通用的JSON Get请求，利用回调函数接收返回响应内容
     * @param url 请求URL
     * @param values 参数值，headers代表请求头，params代表参数
     * @param functions 回调函数集合，第一个函数代表调用成功回调函数，第二个函数代表调用失败回调函数
     */
    public void get(String url, Map<String, Object> values, Function<Object, Object>... functions) {
        HttpModule httpModule = this.connect(url)
                .method(HttpMethod.GET)
                .expectJson()
                .contentType("application/json")
                .header(HttpHeaders.ACCEPT_CHARSET, StandardCharsets.UTF_8.toString());
        if (null != values && values.size() != 0) {
            // 获取header参数
            if (values.containsKey("headers")) {
                httpModule.header(JSONUtil.toBean(JSONUtil.parseObj(values.get("headers")), Map.class));
            }
            // 获取param参数
            if (values.containsKey("params")) {
                httpModule.param(JSONUtil.toBean(JSONUtil.parseObj(values.get("params")), Map.class));
            }
        }
        httpModule.executeWithCallBack(functions);
    }

    /**
     * "发送`PUT`请求"
     * @return
     */
    public ResponseEntity<?> put() {
        this.method(HttpMethod.PUT);
        return this.execute();
    }

    /**
     * "发送`DELETE`请求"
     * @return
     */
    public ResponseEntity<?> delete() {
        this.method(HttpMethod.DELETE);
        return this.execute();
    }

    /**
     * 发送`HEAD`请求
     * @return
     */
    public ResponseEntity<?> head() {
        this.method(HttpMethod.HEAD);
        return this.execute();
    }

    /**
     * 发送`OPTIONS`请求
     * @return
     */
    public ResponseEntity<?> options() {
        this.method(HttpMethod.OPTIONS);
        return this.execute();
    }

    /**
     * "发送`TRACE`请求"
     * @return
     */
    public ResponseEntity<?> trace() {
        this.method(HttpMethod.TRACE);
        return this.execute();
    }

    /**
     * 发送`PATCH`请求
     * @return
     */
    public ResponseEntity<?> patch() {
        this.method(HttpMethod.PATCH);
        return this.execute();
    }

    /**
     * 执行请求
     * @return
     */
    public ResponseEntity<?> execute() {
        // 拼装URL参数
        if (!this.params.isEmpty()) {
            String queryString = this.params.entrySet().stream()
                    .map(it -> it.getValue().stream()
                            .map(value -> it.getKey() + "=" + value)
                            .collect(Collectors.joining("&"))
                    ).collect(Collectors.joining("&"));
            if (StringUtils.isNotBlank(queryString)) {
                this.url += (this.url.contains("?") ? "&" : "?") + queryString;
            }
        }
        // 发送请求
        if (!this.data.isEmpty()) {
            // FormData 请求
            this.entity = new HttpEntity<>(this.data, this.httpHeaders);
        } else if (this.entity == null && this.requestBody != null) {
            // requestBody 请求
            this.entity = new HttpEntity<>(this.requestBody, this.httpHeaders);
        } else {
            // 无body 请求
            this.entity = new HttpEntity<>(null, this.httpHeaders);
        }
        return template.exchange(url, this.method, this.entity, responseType, variables);
    }

    /**
     * 执行请求，并根据请求的响应情况调用回调函数
     * @param functions
     */
    private void executeWithCallBack(Function<Object, Object>... functions) {
        try {
            ResponseEntity<?> responseEntity = this.execute();
            if(responseEntity.getStatusCode() == HttpStatus.OK) {
                if (null != functions && functions.length >= 1)
                    functions[0].apply(responseEntity.getBody());
            } else {
                functions[1].apply(responseEntity);
            }
        } catch (Exception e) {
            if (null != functions && functions.length >= 2)
                functions[1].apply(e.getMessage());
        }
    }

    private RestTemplate createRestTemplate() {
        RestTemplate restTemplate = new RestTemplate(httpRequestFactory());
        restTemplate.getMessageConverters().add(new StringHttpMessageConverter(StandardCharsets.UTF_8) {
            {
                setSupportedMediaTypes(Collections.singletonList(MediaType.ALL));
            }

            @Override
            public boolean supports(Class<?> clazz) {
                return true;
            }
        });
        return restTemplate;
    }

    private OkHttp3ClientHttpRequestFactory httpRequestFactory() {
        OkHttp3ClientHttpRequestFactory requestFactory = new OkHttp3ClientHttpRequestFactory();
        requestFactory.setConnectTimeout(5000);
        requestFactory.setReadTimeout(8000);
        requestFactory.setWriteTimeout(8000);
        return requestFactory;
    }
}
