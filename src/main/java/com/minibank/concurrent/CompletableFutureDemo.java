package com.minibank.concurrent;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class CompletableFutureDemo {

    // Имитация внешних сервисов
    private static String checkClient() {
        sleep(1000);
        return "CLIENT_OK";
    }

    private static String checkAntiFraud() {
        sleep(1000);
        return "ANTIFRAUD_OK";
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Последовательный вызов ===");
        long startSeq = System.currentTimeMillis();
        String clientSeq = checkClient();
        String fraudSeq = checkAntiFraud();
        long seqTime = System.currentTimeMillis() - startSeq;
        System.out.println("Результаты: " + clientSeq + ", " + fraudSeq);
        System.out.println("Время последовательно: " + seqTime + " ms\n");

        System.out.println("=== Параллельный вызов через CompletableFuture ===");
        ExecutorService executor = Executors.newFixedThreadPool(2);

        long startPar = System.currentTimeMillis();

        CompletableFuture<String> clientFuture =
                CompletableFuture.supplyAsync(CompletableFutureDemo::checkClient, executor);
        CompletableFuture<String> fraudFuture =
                CompletableFuture.supplyAsync(CompletableFutureDemo::checkAntiFraud, executor);

        // Объединяем результаты, когда обе проверки завершатся
        CompletableFuture<String> combined = clientFuture.thenCombine(
                fraudFuture,
                (client, fraud) -> client + " + " + fraud
        );

        // Ждём результат
        String result = combined.join();

        long parTime = System.currentTimeMillis() - startPar;
        System.out.println("Результат: " + result);
        System.out.println("Время параллельно: " + parTime + " ms");

        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}