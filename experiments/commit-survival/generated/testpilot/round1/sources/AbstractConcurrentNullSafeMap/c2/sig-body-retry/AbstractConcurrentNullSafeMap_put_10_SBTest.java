package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractConcurrentNullSafeMap_put_10_SBTest {

    /**
     * Simple concrete implementation of the abstract map that supplies a
     * {@link ConcurrentMap} to the {@link AbstractConcurrentNullSafeMap}
     * constructor.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        TestMap() {
            // AbstractConcurrentNullSafeMap expects a ConcurrentMap<Object,Object>
            // The raw map is safe because the abstract class handles the generic
            // casting internally.
            super((ConcurrentMap<Object, Object>) new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testPut() {
        TestMap map = new TestMap();

        // 1. Normal (non‑null) key/value – first insertion returns null.
        assertNull("First put of a new key should return null", map.put("a", "1"));
        assertThat(map.get("a"), is("1"));

        // 2. Overwrite existing key – should return previous value.
        assertThat("Second put of same key should return previous value", map.put("a", "2"), is("1"));
        assertThat(map.get("a"), is("2"));

        // 3. Null key with non‑null value – should be accepted and return null.
        assertNull("Putting a null key for the first time should return null", map.put(null, "nullKey"));
        assertThat(map.get(null), is("nullKey"));

        // 4. Overwrite null key – should return previous value.
        assertThat("Overwriting a null key should return previous value", map.put(null, "newNullKey"), is("nullKey"));
        assertThat(map.get(null), is("newNullKey"));

        // 5. Non‑null key with null value – should be accepted and return null.
        assertNull("Putting a null value for a new key should return null", map.put("b", null));
        assertNull("Retrieving the key should yield null value", map.get("b"));

        // 6. Overwrite null value – should return previous (null) value.
        assertNull("Overwriting a key that previously held null should return null", map.put("b", "notNull"));
        assertThat(map.get("b"), is("notNull"));

        // 7. Verify map size reflects all distinct keys (including the null key).
        assertThat("Map should contain exactly three distinct keys (\"a\", \"b\", null)", map.size(), is(3));
    }
}
