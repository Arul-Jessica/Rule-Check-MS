package com.tcmq.rulemicroservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class MqSender {

    private final JmsTemplate jms;
    private final ObjectMapper mapper = new ObjectMapper();

    public MqSender(JmsTemplate jms) {
        this.jms = jms;
    }

    public void send(TradeMessage msg) {
        try {
            String json = mapper.writeValueAsString(msg);
            jms.convertAndSend("rule_results", json);
            System.out.println("Sent rule result → " + json);
        } catch (Exception e) {
            throw new RuntimeException("JSON conversion failed", e);
        }
    }
}
