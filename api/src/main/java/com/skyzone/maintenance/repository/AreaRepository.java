package com.skyzone.maintenance.repository;

import com.skyzone.maintenance.domain.Area;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AreaRepository extends JpaRepository<Area, UUID> {
    List<Area> findByLocationIdOrderByNameAsc(UUID locationId);
    boolean existsByLocationIdAndNameIgnoreCase(UUID locationId, String name);
}
