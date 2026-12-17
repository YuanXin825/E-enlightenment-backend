package com.zlw.eenlightenmentbackend.modules.course.service;

import com.zlw.eenlightenmentbackend.modules.course.model.enums.VideoProvider;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class VideoDurationLookup {
    private static final Pattern BVID = Pattern.compile("(?i)BV[0-9A-Za-z]{10}");
    private static final Pattern DURATION = Pattern.compile("\"duration\"\\s*:\\s*(\\d+)");
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private final ConcurrentMap<String, Integer> durationCache = new ConcurrentHashMap<>();

    public Integer findSeconds(VideoLinkParser.ParsedVideoLink video) {
        if (video.provider() != VideoProvider.BILIBILI) return null;
        Matcher matcher = BVID.matcher(video.sourceUrl());
        if (!matcher.find()) return null;
        String bvid = matcher.group();
        return durationCache.computeIfAbsent(bvid, this::requestSeconds);
    }

    private Integer requestSeconds(String bvid) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.bilibili.com/x/web-interface/view?bvid=" + bvid))
                    .timeout(Duration.ofSeconds(2))
                    .header("User-Agent", "Mozilla/5.0")
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) return null;
            Matcher duration = DURATION.matcher(response.body());
            if (!duration.find()) return null;
            return Integer.parseInt(duration.group(1));
        } catch (Exception ignored) {
            return null;
        }
    }
}
