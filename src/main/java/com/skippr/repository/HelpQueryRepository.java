package com.skippr.repository;

import com.skippr.entity.HelpQuery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HelpQueryRepository extends JpaRepository<HelpQuery, Long> {
}
