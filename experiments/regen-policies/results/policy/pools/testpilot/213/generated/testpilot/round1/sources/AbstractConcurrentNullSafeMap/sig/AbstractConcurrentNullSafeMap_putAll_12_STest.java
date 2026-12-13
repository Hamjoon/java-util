package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#putAll(Map)}.
 */
public class AbstractConcurrentNullSafeMap_putAll_12_STest {

    /** Simple concrete implementation of the abstract class for testing purposes. */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        @Override
        protected ConcurrentMap<String, Integer> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testPutAll() {
        // ----- normal operation -------------------------------------------------
        AbstractConcurrentNullSafeMap<String, Integer> map = new TestMap();

        Map<String, Integer> source = new HashMap<>();
        source.put("alpha", 1);
        source.put("beta", 2);

        map.putAll(source);

        assertEquals("Map should contain two entries after putAll", 2, map.size());
        assertEquals(Integer.valueOf(1), map.get("alpha"));
        assertEquals(Integer.valueOf(2), map.get("beta"));

        // ----- null key should cause NPE ----------------------------------------
        Map<String, Integer> nullKeyMap = new HashMap<>();
        nullKeyMap.put(null, 99);
        try {
            map.putAll(nullKeyMap);
            fail("Expected NullPointerException when source map contains a null key");
        } catch (NullPointerException ignored) {
            // expected behaviour
        }

        // ----- null value should cause NPE ---------------------------------------
        Map<String, Integer> nullValueMap = new HashMap<>();
        nullValueMap.put("gamma", null);
        try {
            map.putAll(nullValueMap);
            fail("Expected NullPointerException when source map contains a null value");
        } catch (NullPointerException ignored) {
            // expected behaviour
        }
    }
}
