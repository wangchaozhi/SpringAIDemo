package cn.wangchaozhi.springaidemo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    /**
     * 如果使用 Vue 构建的前端，这个路由可以删除
     * Vue 构建后的文件会放在 static 目录，Spring Boot 会自动提供静态文件服务
     */
    @GetMapping("/")
    public String index() {
        // 如果使用 Vue 构建，返回 forward:/index.html
        // 如果使用 Thymeleaf 模板，返回 "chat"
        return "forward:/index.html";
    }
}
