package com.egrand.sweetdata.websocket.controller;

import com.egrand.sweetdata.websocket.WebSocketSessionManager;
import com.egrand.sweetdata.websocket.interceptor.ResultBody;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

@Api(value = "Websocket控制器", tags = "Websocket控制器")
@RestController
@RequestMapping("/websocket")
public class WebSocketController {

    @ApiOperation(value = "指定人员发送websocket消息", notes = "指定人员发送websocket消息")
    @PostMapping("/send")
    public ResultBody<Boolean> send(@RequestParam(value = "key") String key, @RequestBody String message) {
        WebSocketSessionManager.send(key, message);
        return ResultBody.ok();
    }
}
