package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#replace(Object, Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_replace_17_SUTest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a real {@link ConcurrentHashMap}.  This allows us to
     * exercise the default {@code replace} implementation without depending on
     * any library‑specific concrete class.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        private final ConcurrentMap<K, V> delegate = new ConcurrentHashMap<>();

        @Override
        protected ConcurrentMap<K, V> getDelegate() {
            return delegate;
        }
    }

    @Test
    public void testReplace() {
        TestMap<String, Integer> map = new TestMap<>();

        // 1. replace on a missing key must return false and leave map unchanged
        assertFalse("replace should return false when key is absent", map.replace("missing", 1, 2));
        assertNull("map must still be empty", map.get("missing"));

        // 2. put a value and replace it with a matching old value
        map.put("key", 10);
        assertTrue("replace should succeed when old value matches", map.replace("key", 10, 20));
        assertEquals("value must be updated to new value", Integer.valueOf(20), map.get("key"));

        // 3. attempt to replace with a non‑matching old value
        assertFalse("replace must fail when old value does not match", map.replace("key", 10, 30));
        assertEquals("value must remain unchanged after failed replace", Integer.valueOf(20), map.get("key"));

        // 4. null‑value support: putIfAbsent with null then replace null -> non‑null
        assertNull("putIfAbsent should store null", map.putIfAbsent("nullKey", null));
        assertTrue("replace should succeed when old value is null", map.replace("nullKey", null, 100));
        assertEquals("nullKey must now map to 100", Integer.valueOf(100), map.get("nullKey"));

        // 5. replace null with null should be a no‑op but return true if key exists
        assertTrue("replace(null, null) should succeed when key exists", map.replace("nullKey", 100, null));
        assertNull("value must be null after replace with null", map.get("nullKey"));
    }
}
