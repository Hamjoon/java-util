package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#values()}.
 */
public class AbstractConcurrentNullSafeMap_values_22_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}.
     */
    private static class SimpleMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        private final ConcurrentMap<String, Integer> delegate = new ConcurrentHashMap<>();

        @Override
        protected ConcurrentMap<String, Integer> getDelegate() {
            return delegate;
        }
    }

    @Test
    public void testValues() {
        SimpleMap map = new SimpleMap();

        // Initially empty
        Collection<Integer> emptyVals = map.values();
        assertTrue("Values collection should be empty for a new map", emptyVals.isEmpty());

        // Populate the map
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Verify that values() reflects the current entries
        Collection<Integer> vals = map.values();
        assertThat("Values collection should contain all inserted values",
                vals, Matchers.containsInAnyOrder(1, 2, 3));

        // Remove an element via the collection's iterator and verify map updates
        Iterator<Integer> it = vals.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(2)) {
                it.remove(); // should remove the entry with key "b"
            }
        }

        assertFalse("Map should no longer contain key 'b' after removal via values()", map.containsKey("b"));
        assertThat("Values collection should reflect removal",
                map.values(), Matchers.containsInAnyOrder(1, 3));
    }
}
