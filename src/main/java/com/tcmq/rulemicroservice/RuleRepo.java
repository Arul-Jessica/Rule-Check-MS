package com.tcmq.rulemicroservice;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RuleRepo extends JpaRepository<RuleRecord, String> {
}
