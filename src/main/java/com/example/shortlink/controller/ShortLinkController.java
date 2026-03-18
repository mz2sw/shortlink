package com.example.shortlink.controller;

import com.example.shortlink.common.Result;
import com.example.shortlink.entity.ShortLink;
import com.example.shortlink.service.ShortLinkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@RestController
public class ShortLinkController {

    @Autowired
    private ShortLinkService shortLinkService;

    @GetMapping("/shorten")
    public Result<String> shorten(@RequestParam String url) {
        if (url == null || url.trim().isEmpty()) {
            return Result.error(400, "链接不能为空");
        }
        String shortCode = shortLinkService.createShortLink(url);
        return Result.success("http://localhost:8080/" + shortCode);
    }

    @GetMapping("/{shortCode}")
    public void redirect(@PathVariable String shortCode, HttpServletResponse response) throws IOException {
        ShortLink shortLink = shortLinkService.getByShortCode(shortCode);
        if (shortLink != null) {
            response.sendRedirect(shortLink.getOriginalUrl());
        } else {
            response.sendError(404, "短链接不存在");
        }
    }
}