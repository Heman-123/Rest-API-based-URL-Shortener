package com.jpml.urlshortener.analytics;

import com.jpml.urlshortener.link.Link;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private final ClickEventRepository clickEventRepository;
    private final LinkDailyStatsRepository linkDailyStatsRepository;

    @Async
    @Transactional
    public void trackClickAsync(Link link, HttpServletRequest request) {
        // Persist raw event (useful for debugging/forensics); keep it lightweight.
        ClickEvent ev = new ClickEvent();
        ev.setLink(link);
        ev.setUserAgent(trim(request.getHeader("User-Agent"), 512));
        ev.setReferer(trim(request.getHeader("Referer"), 512));
        ev.setIpHash(IpHash.sha256(extractClientIp(request)));
        clickEventRepository.save(ev);

        // Update daily aggregate for fast analytics queries.
        LocalDate day = LocalDate.now(ZoneOffset.UTC);
        LinkDailyStatsId id = new LinkDailyStatsId(link.getId(), day);
        LinkDailyStats stats = linkDailyStatsRepository.findById(id).orElseGet(() -> {
            LinkDailyStats s = new LinkDailyStats();
            s.setId(id);
            s.setClicks(0);
            return s;
        });
        stats.setClicks(stats.getClicks() + 1);
        linkDailyStatsRepository.save(stats);
    }

    private static String trim(String v, int max) {
        if (v == null) return null;
        if (v.length() <= max) return v;
        return v.substring(0, max);
    }

    /**
     * Simple client IP extraction for demos (real prod would consider trusted proxies).
     */
    private static String extractClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            int comma = xff.indexOf(',');
            return (comma >= 0 ? xff.substring(0, comma) : xff).trim();
        }
        return request.getRemoteAddr();
    }
}


