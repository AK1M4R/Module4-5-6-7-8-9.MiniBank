package com.minibank.kafka;

import com.google.gson.Gson;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

import java.time.Duration;
import java.util.Collections;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

public class TransactionEventConsumer {

    private final KafkaConsumer<String, String> consumer;
    private final KafkaProducer<String, String> dlqProducer;
    private final Set<String> processedEventIds = new HashSet<>();
    private final Gson gson = new Gson();
    private static final String TOPIC = "transaction-events";
    private static final String DLQ_TOPIC = "transaction-events-dlq";

    public TransactionEventConsumer() {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "transaction-events-group");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        this.consumer = new KafkaConsumer<>(props);
        consumer.subscribe(Collections.singletonList(TOPIC));

        Properties dlqProps = new Properties();
        dlqProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        dlqProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        dlqProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        this.dlqProducer = new KafkaProducer<>(dlqProps);
    }

    public void start() {
        while (true) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));
            for (ConsumerRecord<String, String> record : records) {
                try {
                    TransactionEvent event = gson.fromJson(record.value(), TransactionEvent.class);

                    // ИСПРАВЛЕНО: проверка на дубликат
                    if (processedEventIds.contains(event.eventId)) {
                        System.out.println("Дубликат пропущен: " + event.eventId);
                        continue;
                    }

                    System.out.println("Уведомление отправлено для события: " + event.eventId);
                    processedEventIds.add(event.eventId);

                } catch (Exception e) {
                    // ИСПРАВЛЕНО: битое сообщение в DLQ, consumer продолжает работу
                    System.err.println("Битое сообщение, отправляем в DLQ: " + e.getMessage());
                    dlqProducer.send(new ProducerRecord<>(DLQ_TOPIC, record.key(), record.value()));
                }
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("Consumer started. Listening to transaction-events...");
        new TransactionEventConsumer().start();
    }
}