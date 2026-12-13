package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#put(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_put_10_STest {

    @Test
    public void testPut() {
        // Create a minimal concrete implementation of the abstract class.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {
            private final ConcurrentMap<String, Integer> delegate = new ConcurrentHashMap<>();

            @Override
            protected ConcurrentMap<String, Integer> getMap() {
                return delegate;
            }
        };

        // 1. Normal put – key not present, should return null and store the value.
        Integer previous = map.put("one", 1);
        assertThat("First insertion should return null", previous, Matchers.nullValue());
        assertThat("Map should contain the new entry", map.get("one"), Matchers.equalTo(1));

        // 2. Overwrite existing key – should return the old value and update the entry.
        previous = map.put("one", 10);
        assertThat("Overwriting should return the previous value", previous, Matchers.equalTo(1));
        assertThat("Map should contain the updated value", map.get("one"), Matchers.equalTo(10));

        // 3. Null key – should throw NullPointerException.
        try {
            map.put(null, 5);
            fail("Putting a null key must throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        // 4. Null value – should also throw NullPointerException.
        try {
            map.put("two", null);
            fail("Putting a null value must throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        // Verify that the map still only contains the original valid entry.
        assertThat("Map size should be 1 after failed puts", map.size(), Matchers.equalTo(1));
        assertThat("Existing entry should remain unchanged", map.get("one"), Matchers.equalTo(10));
    }
}
