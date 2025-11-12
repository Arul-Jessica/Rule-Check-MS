package com.tcmq.rulemicroservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class RuleListener {

    private final ObjectMapper mapper = new ObjectMapper();
    private final RuleRepo repo;
    private final JmsTemplate jms;

    public RuleListener(RuleRepo repo, JmsTemplate jms) {
        this.repo = repo;
        this.jms = jms;
    }

    @JmsListener(destination = "rules_requests")
    public void handle(String json) throws Exception {
        TradeMessage msg = mapper.readValue(json, TradeMessage.class);
        System.out.println("RULE CHECK: " + msg.tradeId);

        String result = msg.price < 100 ? "FAIL" : "PASS";

        RuleRecord rec = new RuleRecord();
        rec.tradeId = msg.tradeId;
        rec.result = result;
        repo.save(rec);

        System.out.println("Rule decision: " + result);

        TradeMessage resultMsg = new TradeMessage();
        resultMsg.tradeId = msg.tradeId;
        resultMsg.source = "RULE";
        resultMsg.decision = result;
        resultMsg.price = msg.price;
        resultMsg.timestamp = java.time.Instant.now().toString();

        String resultJson = mapper.writeValueAsString(resultMsg);
        jms.convertAndSend("rule_results", resultJson);

        System.out.println("Published to rule_results → " + resultJson);
    }
}
