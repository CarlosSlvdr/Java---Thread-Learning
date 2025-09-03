package org.salvaju.sec01;

import java.lang.Thread.Builder.OfPlatform;
import java.lang.Thread.Builder.OfVirtual;
import java.util.concurrent.CountDownLatch;

public class InboundOutboundTaskDemo {

    /*
     To demo some blocking operations with both platform and virtual thread
    */
    private static final int MAX_PLATFORM = 10;
    private static final int MAX_VIRTUAL = 1_000_000;

    public static void main(String[] args) throws InterruptedException {
        virtualThreadDemo();
    }

    /*
     To create a simple java platform thread
    */
    private static void platformThreadDemo1() {

        for (int i = 0; i < MAX_PLATFORM; i++) {
            int j = i;
            Thread thread = new Thread(() -> Task.ioIntensive(j));
            thread.start();
        }
    }

    /*
     To create a platform thread using Thread.Builder
    */
    private static void platformThreadDemo2() {
        OfPlatform builder = Thread.ofPlatform().name("vins", 1);
        for (int i = 0; i < MAX_PLATFORM; i++) {
            int j = i;
            Thread thread = builder.unstarted(() -> Task.ioIntensive(j));
            thread.start();
        }
    }

    /*
     To create a platform daemon thread using Thread.Builder
    */
    private static void platformThreadDemo3() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(MAX_PLATFORM);

        OfPlatform builder = Thread.ofPlatform().daemon().name("daemon", 1);
        for (int i = 0; i < MAX_PLATFORM; i++) {
            int j = i;
            Thread thread = builder.unstarted(() -> {
                Task.ioIntensive(j);
                latch.countDown();
            });

            thread.start();
        }

        latch.await();
    }

    /*
     To create a virtual thread using Thread.Builder
     - virtual threads are daemon by default
    */
    private static void virtualThreadDemo() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(MAX_VIRTUAL);
        OfVirtual builder = Thread.ofVirtual().name("virtual–", 1);
        for (int i = 0; i < MAX_VIRTUAL; i++) {
            int j = i;
            Thread thread = builder.unstarted(() -> {
                        Task.ioIntensive(j);
                        latch.countDown();
                    }
            );
            thread.start();
        }
        latch.await();
    }

}
