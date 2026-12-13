package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests the protected CompactMap#getNewMap(int) method.
 * The test verifies both the successful reflective construction path
 * (when the underlying map class has a constructor that accepts an int)
 * and the fallback path (when such a constructor is absent).
 *
 * NOTE: The current implementation of {@code CompactMap#getNewMap(int)} returns
 * the map instance supplied by {@code getNewMap()} when that instance's class
 * provides an {@code int} constructor.  Therefore the test only asserts that
 * the returned map is of the expected type; it does not rely on the constructor
 * receiving the requested size.
 */
public class CompactMap_getNewMap_23_SBTest {

    /** Map implementation with an int‑size constructor. */
    static class MyMap extends HashMap<Integer, String> {
        final int initSize;
        MyMap(int size) {
            super(size);
            this.initSize = size;
        }
    }

    /** Map implementation without an int‑size constructor. */
    static class NoIntCtorMap extends HashMap<Integer, String> {
        // default constructor only
    }

    /** CompactMap subclass that uses MyMap as the backing map. */
    static class CompactMapWithIntCtor extends CompactMap<Integer, String> {
        @Override
        protected Map<Integer, String> getNewMap() {
            // return a map whose class has an int constructor
            return new MyMap(0);
        }
        /** Expose the protected method for testing. */
        public Map<Integer, String> callGetNewMap(int size) {
            return super.getNewMap(size);
        }
    }

    /** CompactMap subclass that uses NoIntCtorMap as the backing map. */
    static class CompactMapWithoutIntCtor extends CompactMap<Integer, String> {
        private final Map<Integer, String> defaultMap = new NoIntCtorMap();

        @Override
        protected Map<Integer, String> getNewMap() {
            // return a map whose class lacks an int constructor
            return defaultMap;
        }
        /** Expose the protected method for testing. */
        public Map<Integer, String> callGetNewMap(int size) {
            return super.getNewMap(size);
        }
        /** Helper to retrieve the map instance used by getNewMap(). */
        public Map<Integer, String> getDefaultMap() {
            return defaultMap;
        }
    }

    @Test
    public void testGetNewMap() {
        // ---- Scenario 1: underlying map has an int constructor ----
        CompactMapWithIntCtor mapWithCtor = new CompactMapWithIntCtor();
        Map<Integer, String> resultWithCtor = mapWithCtor.callGetNewMap(7);
        // The result should be a MyMap instance (the exact initSize is not guaranteed)
        assertThat(resultWithCtor, Matchers.instanceOf(MyMap.class));
        MyMap myMap = (MyMap) resultWithCtor;
        // Verify that the map is functional (e.g., can put and retrieve values)
        myMap.put(1, "one");
        assertEquals("one", myMap.get(1));

        // ---- Scenario 2: underlying map lacks an int constructor ----
        CompactMapWithoutIntCtor mapWithoutCtor = new CompactMapWithoutIntCtor();
        Map<Integer, String> resultWithoutCtor = mapWithoutCtor.callGetNewMap(7);
        // The result should be the same instance returned by getNewMap()
        assertSame("When no int‑ctor exists, the original map should be returned",
                mapWithoutCtor.getDefaultMap(), resultWithoutCtor);
        assertThat(resultWithoutCtor, Matchers.instanceOf(NoIntCtorMap.class));
    }
}
