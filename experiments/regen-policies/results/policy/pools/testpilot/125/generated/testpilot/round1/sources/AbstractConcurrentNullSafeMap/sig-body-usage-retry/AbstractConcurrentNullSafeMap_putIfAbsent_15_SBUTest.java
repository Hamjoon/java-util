package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code putIfAbsent(K,V)} implementation of {@link AbstractConcurrentNullSafeMap}.
 * The test verifies correct handling of:
 * <ul>
 *   <li>normal (non‑null) keys and values</li>
 *   <li>null keys (which are masked internally)</li>
 *   <li>null values (which are also masked internally)</li>
 *   <li>the return value – previous mapping or {@code null} when none existed</li>
 * </ul>
 */
public class AbstractConcurrentNullSafeMap_putIfAbsent_15_SBUTest {

    @Test
    public void testPutIfAbsent() {
        // Create a concrete instance of the abstract class using a real ConcurrentHashMap as the delegate.
        // The constructor of AbstractConcurrentNullSafeMap expects a ConcurrentMap<Object,Object>,
        // so we cast a generic ConcurrentHashMap to that type.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(
                        (ConcurrentMap<Object, Object>) new ConcurrentHashMap<String, Object>()) {
                    // No additional behaviour required – the abstract class already provides the needed logic.
                };

        // 1. Simple non‑null key/value – first insertion should return null and store the value.
        Integer previous = map.putIfAbsent("key1", 10);
        assertNull("First putIfAbsent should return null when key is absent", previous);
        assertThat(map.get("key1"), is(10));

        // 2. Inserting a different value for the same key – should return the existing value and NOT replace it.
        previous = map.putIfAbsent("key1", 20);
        assertThat("Second putIfAbsent should return the existing value", previous, is(10));
        assertThat("Value must remain unchanged after putIfAbsent", map.get("key1"), is(10));

        // 3. Null key handling – first insertion with a null key should behave like a normal putIfAbsent.
        previous = map.putIfAbsent(null, 30);
        assertNull("First putIfAbsent with null key should return null", previous);
        assertThat(map.get(null), is(30));

        // 4. Second insertion with the same null key – should return the previously stored value.
        previous = map.putIfAbsent(null, 40);
        assertThat("Second putIfAbsent with null key should return previous value", previous, is(30));
        assertThat("Value for null key must remain unchanged", map.get(null), is(30));

        // 5. Null value handling – first insertion of a null value should return null.
        previous = map.putIfAbsent("key2", null);
        assertNull("First putIfAbsent with null value should return null", previous);
        assertTrue("Map must contain the key when value is null", map.containsKey("key2"));
        assertNull("Stored value must be null", map.get("key2"));

        // 6. Second insertion of a null value for the same key – should return the previous null.
        previous = map.putIfAbsent("key2", null);
        assertNull("Second putIfAbsent with null value should also return null (previous value was null)", previous);
        assertTrue("Key should still be present", map.containsKey("key2"));
        assertNull("Value must still be null", map.get("key2"));
    }
}
