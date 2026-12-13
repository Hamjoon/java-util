package com.cedarsoftware.util;

import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_containsKey_7_STest {

    /**
     * Simple concrete implementation of the abstract map for testing purposes.
     * It delegates to a standard {@link ConcurrentHashMap}.
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        @Override
        protected Map<K, V> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testContainsKey() {
        // Create a concrete instance of the abstract map.
        TestConcurrentNullSafeMap<String, Integer> map = new TestConcurrentNullSafeMap<>();

        // 1. Normal key/value pair
        map.put("alpha", 10);
        assertTrue("Map should contain key \"alpha\" after put", map.containsKey("alpha"));
        assertFalse("Map should not contain key \"beta\" which was never added", map.containsKey("beta"));

        // 2. Null key handling – the map is null‑safe, so null keys are allowed.
        map.put(null, 99);
        assertTrue("Map should contain the null key after it is put", map.containsKey(null));

        // 3. Removing the null key should make containsKey(null) return false again.
        map.remove(null);
        assertFalse("Map should no longer contain the null key after removal", map.containsKey(null));

        // 4. Key with a null value – containsKey should still be true.
        map.put("gamma", null);
        assertTrue("Map should contain key \"gamma\" even though its value is null", map.containsKey("gamma"));
    }
}
