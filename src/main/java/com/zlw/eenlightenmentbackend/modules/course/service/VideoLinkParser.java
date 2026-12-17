package com.zlw.eenlightenmentbackend.modules.course.service;

import com.zlw.eenlightenmentbackend.modules.course.model.enums.VideoProvider;

import java.net.URI;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class VideoLinkParser {
    private static final Pattern BVID = Pattern.compile("(?i)(BV[0-9A-Za-z]{10})");
    private static final Pattern URL_IN_SHARE_TEXT = Pattern.compile("https?://\\S+", Pattern.CASE_INSENSITIVE);

    public ParsedVideoLink parse(String value, String title, int order) {
        String input = value == null ? "" : value.trim();
        if (input.isEmpty() || input.length() > 2000) {
            throw invalid("视频链接不能为空，且不能超过 2000 个字符");
        }

        String normalized;
        if (input.matches("(?i)^BV[0-9A-Za-z]{10}$")) {
            normalized = "https://www.bilibili.com/video/" + input;
        } else {
            Matcher sharedUrl = URL_IN_SHARE_TEXT.matcher(input);
            if (!sharedUrl.find()) {
                throw invalid("请粘贴完整的视频网址或 B 站 BV 号");
            }
            normalized = trimTrailingPunctuation(sharedUrl.group());
        }
        URI uri;
        try {
            uri = URI.create(normalized);
        } catch (IllegalArgumentException exception) {
            throw invalid("视频链接格式不正确");
        }
        String host = uri.getHost();
        if (host == null || !"https".equalsIgnoreCase(uri.getScheme()) || uri.getUserInfo() != null) {
            throw invalid("请填写 https 视频链接或 B 站 BV 号");
        }
        host = host.toLowerCase(Locale.ROOT);

        Matcher bvid = BVID.matcher(normalized);
        if (isBilibiliHost(host) && bvid.find()) {
            String id = bvid.group(1);
            return new ParsedVideoLink(title, VideoProvider.BILIBILI, normalized,
                    "https://player.bilibili.com/player.html?bvid=" + id + "&page=1&autoplay=0&danmaku=0&high_quality=1", order);
        }
        if (isDouyinHost(host)) {
            Matcher douyinVideo = Pattern.compile("/video/(\\d+)").matcher(uri.getPath());
            String embedUrl = douyinVideo.find()
                    ? "https://www.douyin.com/video/" + douyinVideo.group(1)
                    : null;
            return new ParsedVideoLink(title, VideoProvider.DOUYIN, normalized, embedUrl, order);
        }
        throw invalid("目前支持哔哩哔哩视频链接、BV 号和抖音分享链接");
    }

    private boolean isBilibiliHost(String host) {
        return host.equals("bilibili.com") || host.endsWith(".bilibili.com") || host.equals("b23.tv");
    }

    private boolean isDouyinHost(String host) {
        return host.equals("douyin.com") || host.endsWith(".douyin.com");
    }

    private String trimTrailingPunctuation(String url) {
        return url.replaceAll("[，。；！？、)）】\\]\\\"'》]+$", "");
    }

    private ResponseStatusException invalid(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    public record ParsedVideoLink(String title, VideoProvider provider, String sourceUrl,
                                  String embedUrl, int sortOrder) {}
}
