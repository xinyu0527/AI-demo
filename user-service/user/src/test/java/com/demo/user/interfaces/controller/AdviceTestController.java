package com.demo.user.interfaces.controller;

import com.demo.common.auth.annotation.Anonymous;
import com.demo.common.web.annotation.RawResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

/**
 * 仅用于测试 ResultResponseAdvice 的接口。
 */
@Anonymous
@RestController
@RequestMapping("/test/advice")
public class AdviceTestController {

    @GetMapping("/map")
    public Map<String, Object> map() {
        return Collections.singletonMap("value", "ok");
    }

    @GetMapping("/string")
    public String string() {
        return "plain";
    }

    @RawResult
    @GetMapping("/raw")
    public Map<String, Object> raw() {
        return Collections.singletonMap("value", "raw");
    }
}
