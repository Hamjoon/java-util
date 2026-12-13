package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#containsValue(Object)}.
 */
public class AbstractConcurrentNullSafeMap_containsValue_8_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@link ConcurrentHashMap} as the backing store.
     * This avoids the need for the library‑provided {@code ConcurrentNullSafeHashMap}
     * class, which is not available in the compilation classpath for the test harness.
     *
     * @param <K> key type
     * @param <V> value type
     */
    private static class TestConcurrentNullSafeHashMap<K, V>
            extends AbstractConcurrentNullSafeMap<K, V>
    {
        /**
         * Creates a new map backed by a {@link ConcurrentHashMap}.
         */
        public TestConcurrentNullSafeHashMap()
        {
            // The protected constructor of AbstractConcurrentNullSafeMap accepts
            // the backing ConcurrentMap implementation.
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testContainsValue() {
        // Use the concrete implementation defined above.
        TestConcurrentNullSafeHashMap<String, String> map = new TestConcurrentNullSafeHashMap<>();

        // Populate the map with distinct values.
        map.put("key1", "alpha");
        map.put("key2", "beta");
        map.put("key3", "gamma");

        // Positive checks – the values we inserted must be reported as present.
        assertTrue("Map should contain value \"alpha\"", map.containsValue("alpha"));
        // Use a different String instance that is equal to the stored value.
        assertTrue("Map should contain an equal value \"beta\" (different instance)",
                map.containsValue(new String("beta")));

        // Negative check – a value that was never added must not be reported.
        assertFalse("Map should not contain value \"delta\"", map.containsValue("delta"));

        // Verify that removal updates the result of containsValue().
        map.remove("key1"); // removes the entry with value "alpha"
        assertFalse("After removal, map should no longer contain value \"alpha\"",
                map.containsValue("alpha"));

        // Null handling – the null‑safe map should never report a null value as present.
        // (Putting a null value is ignored by the implementation, but we still verify the contract.)
        assertFalse("Map should not contain null as a value", map.containsValue(null));
    }
}
