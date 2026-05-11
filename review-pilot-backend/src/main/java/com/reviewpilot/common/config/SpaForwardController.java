package com.reviewpilot.common.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class SpaForwardController {

    @RequestMapping(value = {
            "/",
            "/dashboard",
            "/review/analyze",
            "/reply/generate",
            "/history",
            "/analytics",
            "/templates",
            "/admin/overview",
            "/admin/users",
            "/admin/reviews"
    })
    public String forward() {
        return "forward:/index.html";
    }
}
