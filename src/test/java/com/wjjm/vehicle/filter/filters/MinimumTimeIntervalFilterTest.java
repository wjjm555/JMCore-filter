package com.wjjm.vehicle.filter.filters;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class MinimumTimeIntervalFilterTest {

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeIntervalRejected() {
        new MinimumTimeIntervalFilter<>(-1);
    }

    @Test
    public void testFirstFillFires() {
        MinimumTimeIntervalFilter<String> filter = new MinimumTimeIntervalFilter<>(500);
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.fill("a");
        assertEquals(1, out.size());
    }

    @Test
    public void testWithinIntervalIgnored() {
        MinimumTimeIntervalFilter<String> filter = new MinimumTimeIntervalFilter<>(500);
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.fill("a");
        filter.fill("b");
        filter.fill("c");
        assertEquals(1, out.size());
        assertEquals("a", out.get(0));
    }

    @Test
    public void testFiresAfterInterval() throws InterruptedException {
        MinimumTimeIntervalFilter<String> filter = new MinimumTimeIntervalFilter<>(30);
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.fill("a");

        long deadline = System.currentTimeMillis() + 2000;
        while (out.size() < 2 && System.currentTimeMillis() < deadline) {
            filter.fill("b");
            Thread.sleep(5);
        }

        assertTrue("should fire again after interval", out.size() >= 2);
        assertEquals("a", out.get(0));
        assertEquals("b", out.get(1));
    }

    @Test
    public void testZeroIntervalFiresEveryFill() {
        MinimumTimeIntervalFilter<String> filter = new MinimumTimeIntervalFilter<>(0);
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);

        filter.fill("a");
        filter.fill("b");
        assertEquals(2, out.size());
    }

    @Test
    public void testCancelClearsListenerButKeepsState() {
        MinimumTimeIntervalFilter<String> filter = new MinimumTimeIntervalFilter<>(500);
        List<String> out1 = new ArrayList<>();
        filter.setFilterListener(out1::add);
        filter.fill("a");
        assertEquals(1, out1.size());

        filter.cancel();
        filter.fill("b");

        List<String> out2 = new ArrayList<>();
        filter.setFilterListener(out2::add);
        filter.fill("c");
        assertTrue(out2.isEmpty());
    }
}
