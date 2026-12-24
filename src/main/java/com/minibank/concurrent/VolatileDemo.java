package com.minibank.concurrent;

import java.util.concurrent.TimeUnit;

public class VolatileDemo {

    //private static boolean running = true; // БЕЗ volatile
	private static volatile boolean running = true; // С volatile

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            System.out.println("Worker started");
            while (running) {
                // busy loop — ничего не делаем, просто проверяем флаг
            }
            System.out.println("Worker stopped");
        }, "worker");

        worker.start();

        Thread.sleep(1000); // даём worker'у покрутиться

        System.out.println("Main: setting running = false");
        running = false;

        // Ждём максимум 3 секунды
        worker.join(3000);

        /*if (worker.isAlive()) {
            System.out.println("!!! Worker НЕ увидел изменение флага (без volatile) — бесконечный цикл !!!");
            worker.interrupt();
        } else {
            System.out.println("Worker завершился случайно (JIT не закэшировал)");
        }*/
        
        if (worker.isAlive()) {
            System.out.println("!!! Worker НЕ увидел изменение флага — не должно быть с volatile !!!");
            worker.interrupt();
        } else {
            System.out.println("Worker завершился корректно (volatile сработал)");
        }
    }
}
