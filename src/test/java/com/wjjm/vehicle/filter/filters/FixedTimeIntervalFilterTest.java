package com.wjjm.vehicle.filter.filters;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class FixedTimeIntervalFilterTest {

    @Test(expected = IllegalArgumentException.class)
    public void testZeroIntervalRejected() {
        new FixedTimeIntervalFilter<>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeIntervalRejected() {
        new FixedTimeIntervalFilter<>(-1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeDelayRejected() {
        new FixedTimeIntervalFilter<>(-1, 100);
    }

    @Test
    public void testFiresAtIntervalWithLatestValue() throws InterruptedException {
        FixedTimeIntervalFilter<String> filter = new FixedTimeIntervalFilter<>(30, 20);
        List<String> out = Collections.synchronizedList(new ArrayList<>());
        filter.setFilterListener(out::add);

        filter.fill("a");
        filter.fill("b");

        long deadline = System.currentTimeMillis() + 2000;
        while (new ArrayList<>(out).isEmpty() && System.currentTimeMillis() < deadline) {
            Thread.sleep(5);
        }

        assertFalse(out.isEmpty());
        for (String value : new ArrayList<>(out)) {
            assertEquals("b", value);
        }
    }

    @Test
    public void testCancelStopsFiring() throws InterruptedException {
        FixedTimeIntervalFilter<String> filter = new FixedTimeIntervalFilter<>(30, 20);
        List<String> out = Collections.synchronizedList(new ArrayList<>());
        filter.setFilterListener(out::add);

        filter.fill("a");

        long deadline = System.currentTimeMillis() + 2000;
        while (out.isEmpty() && System.currentTimeMillis() < deadline) {
            Thread.sleep(5);
        }
        assertFalse(out.isEmpty());

        filter.cancel();
        int countAfterCancel = out.size();
        Thread.sleep(120);

        assertEquals(countAfterCancel, out.size());
    }

    @Test
    public void testFillAfterCancelIgnored() throws InterruptedException {
        FixedTimeIntervalFilter<String> filter = new FixedTimeIntervalFilter<>(30, 20);
        List<String> out = Collections.synchronizedList(new ArrayList<>());
        filter.setFilterListener(out::add);

        filter.cancel();
        filter.fill("a");
        Thread.sleep(120);

        assertTrue(out.isEmpty());
    }

    @Test
    public void testCancelBeforeFirstFill() {
        FixedTimeIntervalFilter<String> filter = new FixedTimeIntervalFilter<>(20);
        filter.cancel();
        filter.fill("a");
    }

    @Test
    public void testDoubleCancel() throws InterruptedException {
        FixedTimeIntervalFilter<String> filter = new FixedTimeIntervalFilter<>(30, 20);
        List<String> out = Collections.synchronizedList(new ArrayList<>());
        filter.setFilterListener(out::add);

        filter.fill("a");
        filter.cancel();
        filter.cancel();
        Thread.sleep(120);

        assertTrue(out.isEmpty());
    }
}
