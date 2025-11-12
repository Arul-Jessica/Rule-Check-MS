package com.tcmq.rulemicroservice;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class RuleRecord {
    @Id
    public String tradeId;

    public String result;
}
