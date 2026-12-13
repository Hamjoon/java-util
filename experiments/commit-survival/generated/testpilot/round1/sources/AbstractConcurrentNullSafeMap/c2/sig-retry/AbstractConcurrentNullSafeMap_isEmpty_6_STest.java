package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#isEmpty()}.
 *
 * The original test failed with a {@code NullPointerException} because the
 * {@code internalMap} field of the abstract class was never initialised.
 * This version uses reflection to inject a real {@link ConcurrentHashMap}
 * instance into the mock, allowing the real {@code isEmpty()} implementation
 * to operate correctly.
 */
public class AbstractConcurrentNullSafeMap_isEmpty_6_STest {

    /**
     * Helper that creates a mock of {@link AbstractConcurrentNullSafeMap}
     * with a real {@link ConcurrentHashMap} injected into the private
     * {@code internalMap} field.
     */
    @SuppressWarnings("unchecked")
    private static <K, V> AbstractConcurrentNullSafeMap<K, V> createMapWithInternal()
            throws Exception {
        // Create a mock that calls real methods (so isEmpty() will execute its real code)
        AbstractConcurrentNullSafeMap<K, V> map = (AbstractConcurrentNullSafeMap<K, V>) Mockito.mock(
                AbstractConcurrentNullSafeMap.class,
                Mockito.CALLS_REAL_METHODS);

        // Inject a real ConcurrentHashMap into the private field "internalMap"
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, new ConcurrentHashMap<K, V>());

        return map;
    }

    @Test
    public void testIsEmpty() throws Exception {
        // Create a map whose internal storage is an empty ConcurrentHashMap
        AbstractConcurrentNullSafeMap<String, Integer> emptyMap = createMapWithInternal();
        assertTrue("Map with no entries should be empty", emptyMap.isEmpty());

        // Add an entry to the internal map and verify that isEmpty() now returns false
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<String, Integer> internal = (ConcurrentHashMap<String, Integer>)
                internalMapField.get(emptyMap);
        internal.put("key", 42);

        assertFalse("Map with at least one entry should not be empty", emptyMap.isEmpty());

        // Verify that the real isEmpty() method was indeed invoked
        Mockito.verify(emptyMap, Mockito.atLeastOnce()).isEmpty();
    }
}
