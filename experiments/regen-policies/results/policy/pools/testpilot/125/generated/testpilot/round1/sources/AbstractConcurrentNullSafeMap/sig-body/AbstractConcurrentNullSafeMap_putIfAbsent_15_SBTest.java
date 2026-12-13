package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.lang.reflect.Field;

/**
 * Tests the {@code putIfAbsent(K,V)} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_putIfAbsent_15_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code internalMap} field of
     * {@link AbstractConcurrentNullSafeMap} using reflection.  This allows us to test the
     * abstract class without depending on any library‑specific concrete implementation.
     */
    private static final class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        TestMap() {
            super();
            try {
                Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                ConcurrentMap<Object, Object> map = new ConcurrentHashMap<>();
                f.set(this, map);
            } catch (Exception e) {
                throw new RuntimeException("Failed to initialise internalMap", e);
            }
        }
    }

    @Test
    public void testPutIfAbsent() {
        TestMap<String, String> map = new TestMap<>();

        // 1. First insertion – should return null and store the value.
        assertNull("First putIfAbsent should return null", map.putIfAbsent("key1", "value1"));
        assertEquals("value1", map.get("key1"));

        // 2. Second insertion with same key – should return existing value and NOT replace it.
        assertEquals("Second putIfAbsent should return existing value", "value1", map.putIfAbsent("key1", "value2"));
        assertEquals("Value must remain unchanged after second putIfAbsent", "value1", map.get("key1"));

        // 3. Null key handling – first insertion returns null, second returns the first value.
        assertNull("putIfAbsent with null key should return null on first insert", map.putIfAbsent(null, "nullKeyValue"));
        assertEquals("nullKeyValue", map.get(null));
        assertEquals("Second putIfAbsent with null key should return existing value",
                "nullKeyValue", map.putIfAbsent(null, "anotherValue"));
        assertEquals("Value for null key must stay unchanged", "nullKeyValue", map.get(null));

        // 4. Null value handling – first insertion returns null, second returns null (value already null).
        assertNull("putIfAbsent with null value should return null on first insert", map.putIfAbsent("key2", null));
        assertNull("Value for key2 must be null after insertion", map.get("key2"));
        assertNull("Second putIfAbsent with null value should still return null (previous value was null)",
                map.putIfAbsent("key2", null));
        assertNull("Value for key2 must remain null", map.get("key2"));
    }
}
