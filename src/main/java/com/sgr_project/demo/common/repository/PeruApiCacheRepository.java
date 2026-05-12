package com.sgr_project.demo.common.repository;

import com.sgr_project.demo.common.entity.PeruApiCache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PeruApiCacheRepository extends JpaRepository<PeruApiCache, String> {
}
