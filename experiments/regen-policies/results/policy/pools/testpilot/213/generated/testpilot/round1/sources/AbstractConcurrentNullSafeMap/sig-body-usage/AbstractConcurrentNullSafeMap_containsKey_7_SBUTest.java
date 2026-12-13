package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code containsKey(Object)} implementation of
 * {@link AbstractConcurrentNullSafeMap}. The test verifies normal key lookup,
 * lookup of a missing key and the special handling of {@code null} keys
 * (which are masked internally by the map implementation).
 */
public class AbstractConcurrentNullSafeMap_containsKey_7_SBUTest {

    /**
     * A minimal concrete subclass of {@link AbstractConcurrentNullSafeMap}
     * that simply forwards to a {@link ConcurrentHashMap}.  The superclass
     * provides the null‑masking logic that we want to test.
     */
    private static final class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testContainsKey() {
        // Arrange – create a map and populate it with a regular key and a null key
        TestMap<String, String> map = new TestMap<>();
        map.put("alpha", "first");
        map.put(null, "nullValue");

        // Act & Assert – existing non‑null key
        assertTrue("Map should contain the key \"alpha\" after insertion", map.containsKey("alpha"));

        // Act & Assert – missing non‑null key
        assertFalse("Map should not contain a key that was never added", map.containsKey("beta"));

        // Act & Assert – null key handling
        assertTrue("Map should correctly report containment of a null key", map.containsKey(null));

        // Act & Assert – another missing key to ensure normal behaviour is unchanged
        assertFalse("Map should still return false for a different missing key", map.containsKey("gamma"));
    }
}
