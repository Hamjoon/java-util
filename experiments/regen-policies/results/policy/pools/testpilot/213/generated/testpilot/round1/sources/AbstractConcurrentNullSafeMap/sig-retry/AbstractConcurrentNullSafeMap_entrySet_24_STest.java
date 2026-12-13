package com.cedarsoftware.util;

// Use the abstract class that is guaranteed to exist.
import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#entrySet()}.
 */
public class AbstractConcurrentNullSafeMap_entrySet_24_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates all operations to a {@link ConcurrentHashMap}.  This is
     * sufficient for exercising the {@code entrySet()} implementation in the
     * abstract base class.
     */
    private static final class TestConcurrentNullSafeMap<K, V>
            extends AbstractConcurrentNullSafeMap<K, V>
    {
        private final ConcurrentHashMap<K, V> delegate = new ConcurrentHashMap<>();

        @Override
        protected Map<K, V> getDelegate()
        {
            return delegate;
        }
    }

    @Test
    public void testEntrySet()
    {
        // --------------------------------------------------------------------
        // 1. Create a concrete map and populate it with a few entries.
        // --------------------------------------------------------------------
        Map<String, Integer> map = new TestConcurrentNullSafeMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // --------------------------------------------------------------------
        // 2. Retrieve the entry set and verify its basic contract.
        // --------------------------------------------------------------------
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // The entry set must not be null and must contain exactly the same number
        // of elements that were put into the map.
        assertNotNull("entrySet() returned null", entrySet);
        assertEquals("entrySet size does not match map size", map.size(), entrySet.size());

        // The entry set should contain the expected keys.
        assertThat("entrySet does not contain expected keys",
                entrySet, Matchers.<Map.Entry<String, Integer>>hasItems(
                        Matchers.hasProperty("key", Matchers.is("alpha")),
                        Matchers.hasProperty("key", Matchers.is("beta")),
                        Matchers.hasProperty("key", Matchers.is("gamma"))
                ));

        // --------------------------------------------------------------------
        // 3. Verify that the entry set is backed by the map – changes in the map
        //    are reflected in the entry set and vice‑versa.
        // --------------------------------------------------------------------
        // Add a new entry directly to the map.
        map.put("delta", 4);
        assertEquals("entrySet size should grow after map.put()", 4, entrySet.size());

        // Remove an entry via the entry set iterator.
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext())
        {
            Map.Entry<String, Integer> e = it.next();
            if ("beta".equals(e.getKey()))
            {
                it.remove();               // remove through the entry set
                break;
            }
        }

        // The removal must be reflected in both the map and the entry set.
        assertFalse("Map still contains removed key", map.containsKey("beta"));
        assertEquals("Map size after removal via entrySet is incorrect", 3, map.size());
        assertEquals("EntrySet size after removal via iterator is incorrect", 3, entrySet.size());

        // --------------------------------------------------------------------
        // 4. Verify that modifying an entry's value via the Entry object updates the map.
        // --------------------------------------------------------------------
        for (Map.Entry<String, Integer> e : entrySet)
        {
            if ("alpha".equals(e.getKey()))
            {
                e.setValue(42);
                break;
            }
        }
        assertEquals("Value change via entrySet not reflected in map", Integer.valueOf(42), map.get("alpha"));
    }
}
