package com.jpml.urlshortener.analytics;

import com.jpml.urlshortener.analytics.dto.LinkStatsResponse;
import com.jpml.urlshortener.link.Link;
import com.jpml.urlshortener.link.LinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {
    private final LinkService linkService;
    private final ClickEventRepository clickEventRepository;
    private final LinkDailyStatsRepository linkDailyStatsRepository;

    @GetMapping("/links/{code}")
    public LinkStatsResponse stats(@PathVariable String code) {
        Link link = linkService.resolveActiveOrThrow(code);
        long total = clickEventRepository.countByLinkId(link.getId());
        List<LinkDailyStats> last = linkDailyStatsRepository.findTop30ByIdLinkIdOrderByIdDayDesc(link.getId());

        List<LinkStatsResponse.DailyClicks> series = last.stream()
                .map(s -> new LinkStatsResponse.DailyClicks(s.getId().getDay(), s.getClicks()))
                .toList();

        return new LinkStatsResponse(link.getId(), link.getCode(), total, series);
    }
}


