package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for the protected {@code unmaskNullKey(Object)} method of
 * {@link AbstractConcurrentNullSafeMap}. The test creates a concrete subclass that
 * exposes the method publicly and verifies that the internal null‑key sentinel is
 * correctly unmapped to {@code null}, while ordinary keys are returned unchanged.
 */
public class AbstractConcurrentNullSafeMap_unmaskNullKey_2_STest {

    /**
     * Concrete subclass that supplies the required {@code ConcurrentMap} to the
     * superclass constructor and makes {@code unmaskNullKey} publicly accessible
     * for testing.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<Object, Object> {
        /** Construct the map with a backing {@link ConcurrentHashMap}. */
        public TestMap() {
            super(new ConcurrentHashMap<>());
        }

        /** Exposes the protected method for the test. */
        public Object publicUnmaskNullKey(Object key) {
            return super.unmaskNullKey(key);
        }
    }

    @Test
    public void testUnmaskNullKey() throws Exception {
        // Arrange: create the test map and obtain the internal sentinel used for null keys.
        TestMap map = new TestMap();

        Field nullKeyField = AbstractConcurrentNullSafeMap.class.getDeclaredField("NULL_KEY");
        nullKeyField.setAccessible(true);
        Object nullKeySentinel = nullKeyField.get(null); // static field, instance is null

        // Act & Assert: the sentinel should be unmapped to null.
        assertNull("Sentinel should be unmapped to null",
                map.publicUnmaskNullKey(nullKeySentinel));

        // Act & Assert: a regular key should be returned unchanged.
        String regularKey = "regularKey";
        assertEquals("Regular key should be returned unchanged",
                regularKey,
                map.publicUnmaskNullKey(regularKey));
    }
}
