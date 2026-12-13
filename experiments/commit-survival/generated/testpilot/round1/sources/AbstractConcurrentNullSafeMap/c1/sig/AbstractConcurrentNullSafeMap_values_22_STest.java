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
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        private final ConcurrentMap<String, Integer> delegate = new ConcurrentHashMap<>();

        @Override
        protected ConcurrentMap<String, Integer> getDelegate() {
            return delegate;
        }
    }

    @Test
    public void testValues() {
        // create map and populate it
        TestMap map = new TestMap();
        map.put("a", 1);
        map.put("b", 2);

        // obtain the values collection
        Collection<Integer> values = map.values();

        // basic assertions about the collection contents
        assertEquals(2, values.size());
        assertThat(values, Matchers.containsInAnyOrder(1, 2));

        // modifications to the map must be reflected in the collection
        map.put("c", 3);
        assertEquals(3, values.size());
        assertTrue(values.contains(3));

        // removal via the collection's iterator must affect the underlying map
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(1)) {
                it.remove(); // should remove the entry with key "a"
                break;
            }
        }

        // verify that the entry was removed from the map
        assertFalse(map.containsKey("a"));
        assertEquals(2, map.size());
        assertEquals(2, values.size());
        assertThat(values, Matchers.not(Matchers.hasItem(1)));
    }
}
