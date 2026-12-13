package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SBDTest {

    @Test
    public void testToString() {
        // 1. Empty map should produce "{}"
        TestMap empty = new TestMap();
        assertEquals("{}", empty.toString());

        // 2. Single entry map should produce "{key=value}"
        TestMap single = new TestMap();
        single.put("alpha", 123);
        assertEquals("{alpha=123}", single.toString());

        // 3. Multiple entries – order is not guaranteed, so accept either ordering
        TestMap multi = new TestMap();
        multi.put("first", 1);
        multi.put("second", 2);
        String result = multi.toString();

        boolean ok = result.equals("{first=1, second=2}") ||
                     result.equals("{second=2, first=1}");
        assertTrue("Unexpected toString format: " + result, ok);
    }

    /** Simple concrete subclass of the abstract map for testing purposes. */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        /** Constructs a TestMap backed by a plain {@link ConcurrentHashMap}. */
        public TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }
}
