package com.minibank.kafka;

import com.google.gson.Gson;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.stereotype.Component;

import java.util.Properties;

@Component
public class TransactionEventProducer {

    private final KafkaProducer<String, String> producer;
    private final Gson gson = new Gson();
    private static final String TOPIC = "transaction-events";

    public TransactionEventProducer() {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        
        // ИСПРАВЛЕНО: надёжная доставка
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, "true");
        props.put(ProducerConfig.RETRIES_CONFIG, "3");
        
        this.producer = new KafkaProducer<>(props);
    }

    public void send(TransactionEvent event) {
        String json = gson.toJson(event);
        ProducerRecord<String, String> record = new ProducerRecord<>(TOPIC, event.eventId, json);
        
        // ИСПРАВЛЕНО: callback с обработкой ошибок
        producer.send(record, (metadata, exception) -> {
            if (exception != null) {
                System.err.println("Ошибка отправки события " + event.eventId + ": " + exception.getMessage());
            } else {
                System.out.println("Событие " + event.eventId + " отправлено в offset " + metadata.offset());
            }
        });
    }
}