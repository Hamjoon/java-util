package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#replace(Object, Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_replace_17_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        private final ConcurrentMap<String, Integer> delegate = new ConcurrentHashMap<>();

        @Override
        protected ConcurrentMap<String, Integer> getMap() {
            return delegate;
        }
    }

    @Test
    public void testReplace() {
        TestMap map = new TestMap();

        // initial put
        map.put("a", 1);

        // successful replace: old value matches
        boolean replaced = map.replace("a", 1, 2);
        assertTrue("replace should return true when old value matches", replaced);
        assertEquals("value should be updated to new value", Integer.valueOf(2), map.get("a"));

        // unsuccessful replace: old value does not match
        boolean notReplaced = map.replace("a", 1, 3);
        assertFalse("replace should return false when old value does not match", notReplaced);
        assertEquals("value should remain unchanged after failed replace", Integer.valueOf(2), map.get("a"));

        // replace on a missing key with null old value – should fail
        boolean missingKey = map.replace("b", null, 5);
        assertFalse("replace should return false when key is absent", missingKey);
        assertNull("no entry should be created for missing key", map.get("b"));

        // put a null value and replace it
        map.put("c", null);
        boolean nullReplaced = map.replace("c", null, 7);
        assertTrue("replace should succeed when old value is null and matches", nullReplaced);
        assertEquals("null value should be replaced with new value", Integer.valueOf(7), map.get("c"));
    }
}
