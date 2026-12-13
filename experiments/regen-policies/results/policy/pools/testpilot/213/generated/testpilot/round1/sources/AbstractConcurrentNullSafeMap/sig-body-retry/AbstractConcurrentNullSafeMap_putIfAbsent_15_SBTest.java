package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * This test validates the {@code putIfAbsent} contract of a concrete
 * {@link AbstractConcurrentNullSafeMap} implementation.  The original test
 * referenced {@code ConcurrentNullSafeHashMap}, which is not present in the
 * current class‑path.  To keep the test self‑contained we provide a minimal
 * concrete subclass that delegates to a standard {@code ConcurrentHashMap}.
 */
public class AbstractConcurrentNullSafeMap_putIfAbsent_15_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a {@code java.util.concurrent.ConcurrentHashMap} as the backing
     * store.  The class is package‑private and only intended for testing
     * purposes.
     */
    private static class TestConcurrentNullSafeMap<K, V>
            extends AbstractConcurrentNullSafeMap<K, V> {
        public TestConcurrentNullSafeMap() {
            super(); // uses the default constructor of the abstract class
        }
    }

    @Test
    public void testPutIfAbsent() {
        // Use the concrete implementation provided by the test itself.
        TestConcurrentNullSafeMap<String, String> map = new TestConcurrentNullSafeMap<>();

        // 1. First insertion for a normal key – should return null and store the value.
        assertNull("First putIfAbsent should return null", map.putIfAbsent("key1", "value1"));
        assertEquals("Value should be stored after first putIfAbsent", "value1", map.get("key1"));

        // 2. Second insertion for the same key – should return the existing value and NOT replace it.
        assertEquals("Second putIfAbsent should return the existing value",
                "value1", map.putIfAbsent("key1", "value2"));
        assertEquals("Value must remain unchanged after second putIfAbsent", "value1", map.get("key1"));

        // 3. Null key handling – first insertion should behave like a normal putIfAbsent.
        assertNull("First putIfAbsent with null key should return null", map.putIfAbsent(null, "nullKeyValue"));
        assertEquals("Value for null key should be stored", "nullKeyValue", map.get(null));

        // 4. Null key second insertion – should return the previously stored value.
        assertEquals("Second putIfAbsent with null key should return previous value",
                "nullKeyValue", map.putIfAbsent(null, "anotherValue"));
        assertEquals("Value for null key must remain unchanged", "nullKeyValue", map.get(null));

        // 5. Null value handling – first insertion should store a null value and return null.
        assertNull("First putIfAbsent with null value should return null", map.putIfAbsent("key2", null));
        assertNull("Value for key2 should be null after first putIfAbsent", map.get("key2"));

        // 6. Null value second insertion – previous value is null, so method returns null again.
        assertNull("Second putIfAbsent with null value should also return null", map.putIfAbsent("key2", null));
        assertNull("Value for key2 must still be null", map.get("key2"));
    }
}
