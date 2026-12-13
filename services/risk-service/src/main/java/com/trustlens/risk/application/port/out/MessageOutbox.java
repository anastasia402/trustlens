package com.trustlens.risk.application.port.out;

public interface MessageOutbox {

    void enqueue(
        String destination,
        String routingKey,
        Object payload
    );
}
