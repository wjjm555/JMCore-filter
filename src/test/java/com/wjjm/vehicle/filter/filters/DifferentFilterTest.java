package com.wjjm.vehicle.filter.filters;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class DifferentFilterTest {

    @Test
    public void testFirstFillFires() {
        DifferentFilter<String> filter = new DifferentFilter<>();
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.fill("a");
        assertEquals(1, out.size());
        assertEquals("a", out.get(0));
    }

    @Test
    public void testSameValueIgnored() {
        DifferentFilter<String> filter = new DifferentFilter<>();
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.fill("a");
        filter.fill("a");
        assertEquals(1, out.size());
    }

    @Test
    public void testComparisonIsEqualsBased() {
        DifferentFilter<String> filter = new DifferentFilter<>();
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.fill(new String("a"));
        filter.fill(new String("a"));
        assertEquals(1, out.size());
    }

    @Test
    public void testDifferentValueFires() {
        DifferentFilter<String> filter = new DifferentFilter<>();
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.fill("a");
        filter.fill("b");
        filter.fill("a");
        assertEquals(3, out.size());
        assertEquals("a", out.get(0));
        assertEquals("b", out.get(1));
        assertEquals("a", out.get(2));
    }

    @Test
    public void testNullHandling() {
        DifferentFilter<String> filter = new DifferentFilter<>();
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.fill(null);
        assertTrue(out.isEmpty());

        filter.fill("a");
        assertEquals(1, out.size());
        assertEquals("a", out.get(0));

        filter.fill(null);
        assertEquals(2, out.size());
        assertNull(out.get(1));

        filter.fill(null);
        assertEquals(2, out.size());
    }

    @Test
    public void testCancelClearsListener() {
        DifferentFilter<String> filter = new DifferentFilter<>();
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.cancel();
        filter.fill("a");
        assertTrue(out.isEmpty());
    }

    @Test
    public void testConcurrentSameValueFiresOnce() throws InterruptedException {
        DifferentFilter<Integer> filter = new DifferentFilter<>();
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
                    filter.fill(7);
                }
                done.countDown();
            }).start();
        }

        start.countDown();
        assertTrue(done.await(10, TimeUnit.SECONDS));
        assertEquals(1, out.size());
        assertEquals(Integer.valueOf(7), out.get(0));
    }
}
