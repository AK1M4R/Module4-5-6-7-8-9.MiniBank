package com.minibank.kafka;

public class TransactionEvent {
    public String eventId;
    public Long fromAccountId;
    public Long toAccountId;
    public String amount;
    public String status;

    public TransactionEvent() {}

    public TransactionEvent(String eventId, Long fromAccountId, Long toAccountId, String amount, String status) {
        this.eventId = eventId;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.status = status;
    }
}
