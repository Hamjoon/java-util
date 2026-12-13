package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code keySet()} view returned by {@link AbstractConcurrentNullSafeMap}.
 * The test exercises size, contains, iteration (including null keys), removal via the
 * view and via the iterator, and clear semantics.
 */
public class AbstractConcurrentNullSafeMap_keySet_23_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that delegates to a {@link ConcurrentHashMap}.  This is sufficient for
     * exercising the {@code keySet()} implementation.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testKeySet() {
        // --------------------------------------------------------------------
        // Setup: create map and populate with normal keys and a null key.
        // --------------------------------------------------------------------
        TestMap<String, Integer> map = new TestMap<>();
        map.put("alpha", 1);
        map.put(null, 2);
        map.put("beta", 3);

        // --------------------------------------------------------------------
        // Obtain the keySet view and verify basic properties.
        // --------------------------------------------------------------------
        Set<String> ks = map.keySet();

        // size should reflect all entries, including the null key
        assertEquals("keySet size should be 3", 3, ks.size());

        // contains should work for normal keys and null
        assertTrue("keySet should contain 'alpha'", ks.contains("alpha"));
        assertTrue("keySet should contain 'beta'", ks.contains("beta"));
        assertTrue("keySet should contain null", ks.contains(null));

        // --------------------------------------------------------------------
        // Verify iterator returns all keys, preserving null handling.
        // --------------------------------------------------------------------
        boolean sawAlpha = false, sawBeta = false, sawNull = false;
        Iterator<String> it = ks.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("alpha".equals(k)) sawAlpha = true;
            else if ("beta".equals(k)) sawBeta = true;
            else if (k == null) sawNull = true;
        }
        assertTrue("Iterator should have seen 'alpha'", sawAlpha);
        assertTrue("Iterator should have seen 'beta'", sawBeta);
        assertTrue("Iterator should have seen null", sawNull);

        // --------------------------------------------------------------------
        // Test removal via the keySet view.
        // --------------------------------------------------------------------
        assertTrue("remove('alpha') should succeed", ks.remove("alpha"));
        assertFalse("map should no longer contain 'alpha'", map.containsKey("alpha"));
        assertEquals("size after removal should be 2", 2, ks.size());

        // --------------------------------------------------------------------
        // Test iterator.remove() semantics.
        // --------------------------------------------------------------------
        Iterator<String> it2 = ks.iterator();
        while (it2.hasNext()) {
            String k = it2.next();
            if ("beta".equals(k)) {
                it2.remove(); // remove via iterator
                break;
            }
        }
        assertFalse("map should no longer contain 'beta' after iterator.remove()", map.containsKey("beta"));
        assertEquals("size after iterator.remove should be 1", 1, ks.size());

        // --------------------------------------------------------------------
        // Test clear() on the keySet view.
        // --------------------------------------------------------------------
        ks.clear();
        assertTrue("map should be empty after clear()", map.isEmpty());
        assertEquals("keySet should be empty after clear()", 0, ks.size());
    }
}
