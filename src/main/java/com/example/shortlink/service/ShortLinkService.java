package com.example.shortlink.service;

import com.example.shortlink.entity.ShortLink;
import com.example.shortlink.mapper.ShortLinkMapper;
import com.example.shortlink.utils.SnowflakeIdGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
public class ShortLinkService {

    @Autowired
    private ShortLinkMapper shortLinkMapper;

    @Autowired
    private SnowflakeIdGenerator snowflakeIdGenerator;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final String CACHE_PREFIX = "shortlink:";
    private static final long CACHE_EXPIRE = 24L;

    public String createShortLink(String originalUrl) {
        if (originalUrl == null || originalUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("链接不能为空");
        }
        if (originalUrl.length() > 2048) {
            throw new IllegalArgumentException("链接长度不能超过2048个字符");
        }
        if (!originalUrl.startsWith("http://") && !originalUrl.startsWith("https://")) {
            originalUrl = "https://" + originalUrl;
        }

        long id = snowflakeIdGenerator.nextId();
        String shortCode = toBase62(id);

        ShortLink shortLink = new ShortLink();
        shortLink.setOriginalUrl(originalUrl);
        shortLink.setShortCode(shortCode);
        shortLinkMapper.insert(shortLink);

        // 存入 Redis 缓存，24小时过期
        redisTemplate.opsForValue().set(CACHE_PREFIX + shortCode, originalUrl, CACHE_EXPIRE, TimeUnit.HOURS);

        return shortCode;
    }

    public ShortLink getByShortCode(String shortCode) {
        // 先查 Redis
        String cachedUrl = redisTemplate.opsForValue().get(CACHE_PREFIX + shortCode);
        if (cachedUrl != null) {
            // 缓存命中，异步更新访问次数
            ShortLink cached = new ShortLink();
            cached.setShortCode(shortCode);
            cached.setOriginalUrl(cachedUrl);
            updateVisitCountAsync(shortCode);
            return cached;
        }

        // 缓存未命中，查数据库
        ShortLink shortLink = shortLinkMapper.selectByShortCode(shortCode);
        if (shortLink != null) {
            Long count = shortLink.getVisitCount();
            shortLink.setVisitCount(count == null ? 1L : count + 1);
            shortLinkMapper.updateVisitCount(shortLink);
            // 写入缓存
            redisTemplate.opsForValue().set(CACHE_PREFIX + shortCode, shortLink.getOriginalUrl(), CACHE_EXPIRE, TimeUnit.HOURS);
        }
        return shortLink;
    }

    private void updateVisitCountAsync(String shortCode) {
        ShortLink shortLink = shortLinkMapper.selectByShortCode(shortCode);
        if (shortLink != null) {
            Long count = shortLink.getVisitCount();
            shortLink.setVisitCount(count == null ? 1L : count + 1);
            shortLinkMapper.updateVisitCount(shortLink);
        }
    }

    private String toBase62(long num) {
        StringBuilder sb = new StringBuilder();
        while (num > 0) {
            sb.append(CHARS.charAt((int)(num % 62)));
            num /= 62;
        }
        return sb.reverse().toString();
    }
}