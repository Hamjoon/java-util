package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#put(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_put_10_STest {

    /** Simple concrete implementation that delegates to a real ConcurrentHashMap. */
    private static class ConcreteMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        private final ConcurrentMap<String, Integer> delegate = new ConcurrentHashMap<>();

        @Override
        protected ConcurrentMap<String, Integer> getMap() {
            return delegate;
        }
    }

    @Test
    public void testPut() {
        ConcreteMap map = new ConcreteMap();

        // 1. Normal put – key not present, should return null and store the entry.
        Integer previous = map.put("one", 1);
        assertNull("First insertion should return null", previous);
        assertThat(map.get("one"), is(1));
        assertThat(map.size(), is(1));

        // 2. Replace existing value – should return the old value and update the entry.
        previous = map.put("one", 10);
        assertThat("Replacing existing key should return previous value", previous, is(1));
        assertThat(map.get("one"), is(10));
        assertThat(map.size(), is(1)); // size unchanged

        // 3. Insert a second distinct key.
        previous = map.put("two", 2);
        assertNull("New key should return null", previous);
        assertThat(map.get("two"), is(2));
        assertThat(map.size(), is(2));

        // 4. Null key – should throw NullPointerException.
        try {
            map.put(null, 3);
            fail("Putting a null key must throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        // 5. Null value – should also throw NullPointerException.
        try {
            map.put("three", null);
            fail("Putting a null value must throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        // Ensure map state is unchanged after the illegal attempts.
        assertThat(map.containsKey(null), is(false));
        assertThat(map.containsKey("three"), is(false));
        assertThat(map.size(), is(2));
    }
}
