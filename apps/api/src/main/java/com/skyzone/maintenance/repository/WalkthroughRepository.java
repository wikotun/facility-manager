package com.skyzone.maintenance.repository;

import com.skyzone.maintenance.domain.Walkthrough;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WalkthroughRepository extends JpaRepository<Walkthrough, UUID> {
    List<Walkthrough> findByLocationIdOrderByCheckedAtDesc(UUID locationId);
}
