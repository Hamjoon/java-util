package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#hashCode()}.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_STest {

    @Test
    public void testHashCode() {
        // Create a concrete instance of the abstract class by supplying the underlying map.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>() {
            private final ConcurrentMap<String, String> delegate = new ConcurrentHashMap<>();

            @Override
            protected ConcurrentMap<String, String> getMap() {
                return delegate;
            }
        };

        // 1. Empty map – hashCode should be 0 (the contract of java.util.Map).
        assertEquals("Empty map hashCode must be 0", 0, map.hashCode());

        // 2. Populate the map and compare its hashCode with that of a regular HashMap having the same entries.
        map.put("one", "1");
        map.put("two", "2");

        Map<String, String> reference = new HashMap<>();
        reference.put("one", "1");
        reference.put("two", "2");

        assertEquals("HashCode of populated map must match HashMap's hashCode",
                reference.hashCode(), map.hashCode());

        // 3. Mutate the map and verify the hashCode updates accordingly.
        map.remove("one");
        reference.remove("one");

        assertEquals("HashCode after removal must match HashMap's hashCode",
                reference.hashCode(), map.hashCode());
    }
}
