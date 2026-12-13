package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#replace(Object, Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_replace_17_STest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that simply delegates to a {@link ConcurrentHashMap}.  The abstract class
     * in the library requires subclasses to provide the backing map via
     * {@code createMap()}.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        @Override
        protected ConcurrentMap<K, V> createMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testReplace() {
        // --------------------------------------------------------------------
        // Normal replace behaviour – key present and old value matches
        // --------------------------------------------------------------------
        TestMap<String, String> map = new TestMap<>();
        map.put("key1", "old");
        assertTrue("replace should succeed when old value matches", map.replace("key1", "old", "new"));
        assertThat("value should be updated after successful replace", map.get("key1"), Matchers.is("new"));

        // --------------------------------------------------------------------
        // Replace should fail when the current value does not equal oldValue
        // --------------------------------------------------------------------
        boolean result = map.replace("key1", "old", "another");
        assertFalse("replace must return false when old value does not match current value", result);
        assertThat("value must remain unchanged after failed replace", map.get("key1"), Matchers.is("new"));

        // --------------------------------------------------------------------
        // Replace should fail when the key is absent
        // --------------------------------------------------------------------
        assertFalse("replace must return false for a missing key", map.replace("missing", "x", "y"));

        // --------------------------------------------------------------------
        // Null handling – the map is null‑safe and must reject null arguments
        // --------------------------------------------------------------------
        try {
            map.replace(null, "old", "new");
            fail("replace should throw NullPointerException for null key");
        } catch (NullPointerException ignored) { }

        try {
            map.replace("key1", null, "new");
            fail("replace should throw NullPointerException for null oldValue");
        } catch (NullPointerException ignored) { }

        try {
            map.replace("key1", "new", null);
            fail("replace should throw NullPointerException for null newValue");
        } catch (NullPointerException ignored) { }
    }
}
