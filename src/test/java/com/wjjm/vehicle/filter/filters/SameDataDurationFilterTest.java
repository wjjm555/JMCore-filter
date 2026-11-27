package com.wjjm.vehicle.filter.filters;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SameDataDurationFilterTest {

    @Test(expected = IllegalArgumentException.class)
    public void testZeroDurationRejected() {
        new SameDataDurationFilter<>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeDurationRejected() {
        new SameDataDurationFilter<>(-1);
    }

    @Test
    public void testChangingDataNeverFires() throws InterruptedException {
        SameDataDurationFilter<String> filter = new SameDataDurationFilter<>(30);
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        long deadline = System.currentTimeMillis() + 200;
        int i = 0;
        while (System.currentTimeMillis() < deadline) {
            filter.fill("v" + (i++ % 2));
            Thread.sleep(5);
        }

        assertTrue(out.isEmpty());
    }

    @Test
    public void testSustainedSameDataFiresPeriodically() throws InterruptedException {
        SameDataDurationFilter<String> filter = new SameDataDurationFilter<>(40);
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.fill("a");

        long deadline = System.currentTimeMillis() + 300;
        while (System.currentTimeMillis() < deadline) {
            filter.fill("a");
            Thread.sleep(10);
        }

        assertTrue(out.size() >= 2);
        for (String value : out) {
            assertEquals("a", value);
        }
    }

    @Test
    public void testComparisonIsEqualsBased() {
        SameDataDurationFilter<String> filter = new SameDataDurationFilter<>(100);
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.fill(new String("a"));
        filter.fill(new String("a"));
        assertTrue(out.isEmpty());
    }

    @Test
    public void testChangeResetsTimer() throws InterruptedException {
        SameDataDurationFilter<String> filter = new SameDataDurationFilter<>(50);
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.fill("a");
        Thread.sleep(30);
        filter.fill("b");
        Thread.sleep(30);

        assertTrue(out.isEmpty());
    }

    @Test
    public void testNullDataSustainedFires() throws InterruptedException {
        SameDataDurationFilter<String> filter = new SameDataDurationFilter<>(30);
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.fill(null);

        long deadline = System.currentTimeMillis() + 300;
        while (out.isEmpty() && System.currentTimeMillis() < deadline) {
            filter.fill(null);
            Thread.sleep(10);
        }

        assertFalse(out.isEmpty());
        assertNull(out.get(0));
    }

    @Test
    public void testCancelResetsState() throws InterruptedException {
        SameDataDurationFilter<String> filter = new SameDataDurationFilter<>(30);
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.fill("a");
        Thread.sleep(20);
        filter.cancel();
        filter.fill("a");
        filter.setFilterListener(out::add); // cancel 会清空 listener，复用需重新注册
        Thread.sleep(20);
        assertTrue(out.isEmpty());

        long deadline = System.currentTimeMillis() + 500;
        while (out.isEmpty() && System.currentTimeMillis() < deadline) {
            filter.fill("a");
            Thread.sleep(5);
        }
        assertFalse(out.isEmpty());
    }
}
