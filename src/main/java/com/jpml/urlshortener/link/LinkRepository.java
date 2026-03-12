package com.jpml.urlshortener.link;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface LinkRepository extends JpaRepository<Link, Long> {
    Optional<Link> findByCode(String code);

    @Query("""
            select l from Link l
            where l.code = :code
              and l.enabled = true
              and (l.expiresAt is null or l.expiresAt > :now)
            """)
    Optional<Link> findActiveByCode(@Param("code") String code, @Param("now") Instant now);
}


