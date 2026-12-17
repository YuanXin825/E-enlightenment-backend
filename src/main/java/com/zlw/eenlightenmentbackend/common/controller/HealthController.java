package com.zlw.eenlightenmentbackend.common.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/api/v1/hello")
    public String hello() {
        return "小小学习站 API 已连接";
    }
}
