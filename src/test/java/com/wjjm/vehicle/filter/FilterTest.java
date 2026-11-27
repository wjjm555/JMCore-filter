package com.wjjm.vehicle.filter;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class FilterTest {

    private static class TestFilter<T> extends Filter<T> {
        @Override
        public void fill(T t) {
        }

        @Override
        public void cancel() {
        }

        void emit(T t) {
            eligible(t);
        }
    }

    private TestFilter<String> filter;

    @Before
    public void setUp() {
        filter = new TestFilter<>();
    }

    @Test
    public void testEligibleWithNoListener() {
        filter.emit("a");
    }

    @Test
    public void testSetFilterListener() {
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);
        filter.emit("a");
        assertEquals(1, out.size());
        assertEquals("a", out.get(0));
    }

    @Test
    public void testSetFilterListenerReplace() {
        List<String> out1 = new ArrayList<>();
        List<String> out2 = new ArrayList<>();
        filter.setFilterListener(out1::add);
        filter.setFilterListener(out2::add);
        filter.emit("a");
        assertTrue(out1.isEmpty());
        assertEquals(1, out2.size());
    }

    @Test
    public void testAddFilterListener() {
        List<String> out1 = new ArrayList<>();
        List<String> out2 = new ArrayList<>();
        filter.addFilterListener(out1::add);
        filter.addFilterListener(out2::add);
        filter.emit("a");
        assertEquals(1, out1.size());
        assertEquals(1, out2.size());
    }

    @Test
    public void testAddDuplicateListenerCalledTwice() {
        List<String> out = new ArrayList<>();
        Filter.FilterListener<String> listener = out::add;
        filter.addFilterListener(listener);
        filter.addFilterListener(listener);
        filter.emit("a");
        assertEquals(2, out.size());
    }

    @Test
    public void testRemoveFilterListenerFromList() {
        List<String> out1 = new ArrayList<>();
        List<String> out2 = new ArrayList<>();
        Filter.FilterListener<String> l1 = out1::add;
        Filter.FilterListener<String> l2 = out2::add;
        filter.addFilterListener(l1);
        filter.addFilterListener(l2);
        filter.removeFilterListener(l1);
        filter.emit("a");
        assertTrue(out1.isEmpty());
        assertEquals(1, out2.size());
    }

    @Test
    public void testRemoveFilterListenerFromSingleSlot() {
        List<String> out = new ArrayList<>();
        Filter.FilterListener<String> listener = out::add;
        filter.setFilterListener(listener);
        filter.removeFilterListener(listener);
        filter.emit("a");
        assertTrue(out.isEmpty());
    }

    @Test
    public void testClearFilterListener() {
        List<String> out1 = new ArrayList<>();
        List<String> out2 = new ArrayList<>();
        filter.setFilterListener(out1::add);
        filter.addFilterListener(out2::add);
        filter.clearFilterListener();
        filter.emit("a");
        assertTrue(out1.isEmpty());
        assertTrue(out2.isEmpty());
    }

    @Test
    public void testEligibleNullValue() {
        List<String> out = new ArrayList<>();
        filter.setFilterListener(out::add);
        filter.emit(null);
        assertEquals(1, out.size());
        assertNull(out.get(0));
    }
}
