package com.jpml.urlshortener.analytics;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface ClickEventRepository extends JpaRepository<ClickEvent, Long> {
    @Query("select count(ce) from ClickEvent ce where ce.link.id = :linkId")
    long countByLinkId(@Param("linkId") long linkId);

    @Query("select count(ce) from ClickEvent ce where ce.link.id = :linkId and ce.clickedAt >= :since")
    long countByLinkIdSince(@Param("linkId") long linkId, @Param("since") Instant since);
}


