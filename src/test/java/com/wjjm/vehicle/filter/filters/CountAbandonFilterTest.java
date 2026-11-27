package com.wjjm.vehicle.filter.filters;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class CountAbandonFilterTest {

    @Test(expected = IllegalArgumentException.class)
    public void testZeroCountRejected() {
        new CountAbandonFilter<>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeCountRejected() {
        new CountAbandonFilter<>(-1);
    }

    @Test
    public void testFiresOnEveryCountThFill() {
        CountAbandonFilter<Integer> filter = new CountAbandonFilter<>(3);
        List<Integer> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.fill(1);
        filter.fill(2);
        assertTrue(out.isEmpty());

        filter.fill(3);
        assertEquals(1, out.size());
        assertEquals(Integer.valueOf(3), out.get(0));

        filter.fill(4);
        filter.fill(5);
        assertEquals(1, out.size());

        filter.fill(6);
        assertEquals(2, out.size());
        assertEquals(Integer.valueOf(6), out.get(1));
    }

    @Test
    public void testCountOneFiresEveryFill() {
        CountAbandonFilter<String> filter = new CountAbandonFilter<>(1);
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.fill("a");
        filter.fill("b");
        filter.fill("c");
        assertEquals(3, out.size());
    }

    @Test
    public void testCancelClearsListener() {
        CountAbandonFilter<Integer> filter = new CountAbandonFilter<>(1);
        List<Integer> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.cancel();
        filter.fill(1);
        assertTrue(out.isEmpty());
    }

    @Test
    public void testConcurrentFills() throws InterruptedException {
        CountAbandonFilter<Integer> filter = new CountAbandonFilter<>(2);
        List<Integer> out = Collections.synchronizedList(new ArrayList<>());
        filter.setFilterListener(out::add);

        int threads = 4;
        int perThread = 1000;
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        for (int t = 0; t < threads; t++) {
            new Thread(() -> {
                try {
                    start.await();
                } catch (InterruptedException e) {
                    return;
                }
                for (int i = 0; i < perThread; i++) {
                    filter.fill(i);
                }
                done.countDown();
            }).start();
        }

        start.countDown();
        assertTrue(done.await(10, TimeUnit.SECONDS));
        assertEquals(threads * perThread / 2, out.size());
    }
}
