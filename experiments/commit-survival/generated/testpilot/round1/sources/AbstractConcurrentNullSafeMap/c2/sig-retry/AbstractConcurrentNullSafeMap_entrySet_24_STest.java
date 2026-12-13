package com.cedarsoftware.util;

import org.junit.Test;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_entrySet_24_STest {

    @Test
    public void testEntrySet() {
        // Arrange – create a concrete implementation of the abstract map
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // Populate with normal, null‑key and null‑value entries
        map.put("a", 1);
        map.put(null, 2);
        map.put("c", null);

        // Act – obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Assert – size matches map size
        assertEquals(3, entrySet.size());

        // Assert – each entry reflects the underlying map contents
        for (Map.Entry<String, Integer> e : entrySet) {
            if (e.getKey() == null) {
                assertEquals(Integer.valueOf(2), e.getValue());
            } else if ("a".equals(e.getKey())) {
                assertEquals(Integer.valueOf(1), e.getValue());
            } else if ("c".equals(e.getKey())) {
                assertNull(e.getValue());
            } else {
                fail("Unexpected entry key: " + e.getKey());
            }
        }

        // Remove an entry via the iterator and verify the map is updated
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("a".equals(e.getKey())) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("a"));
        assertEquals(2, map.size());
        assertEquals(2, entrySet.size());

        // Remove another entry via Set.remove(Object) and verify consistency
        Map.Entry<String, Integer> entryC = null;
        for (Map.Entry<String, Integer> e : entrySet) {
            if ("c".equals(e.getKey())) {
                entryC = e;
                break;
            }
        }
        assertNotNull("Entry for key \"c\" should be present", entryC);
        assertTrue(entrySet.remove(entryC));
        assertFalse(map.containsKey("c"));
        assertEquals(1, map.size());
        assertEquals(1, entrySet.size());

        // Verify that attempting to add a new entry throws UnsupportedOperationException
        try {
            entrySet.add(new Map.Entry<String, Integer>() {
                @Override public String getKey() { return "newKey"; }
                @Override public Integer getValue() { return 99; }
                @Override public Integer setValue(Integer value) { return null; }
            });
            fail("entrySet.add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}

/**
 * Minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
 * used solely for the purpose of this test suite. It delegates all operations
 * to an internal {@link java.util.concurrent.ConcurrentHashMap}.
 *
 * The real library provides a full implementation named
 * {@code ConcurrentNullSafeHashMap}. In the test environment that class is
 * missing, so we supply a lightweight stand‑in that satisfies the abstract
 * contract.
 */
class ConcurrentNullSafeHashMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
    private final java.util.concurrent.ConcurrentMap<K, V> delegate =
            new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * The abstract base class expects a concrete subclass to supply the
     * underlying {@link java.util.concurrent.ConcurrentMap}.  The protected
     * {@code getDelegate()} method is the hook used by the base class.
     */
    @Override
    protected java.util.concurrent.ConcurrentMap<K, V> getDelegate() {
        return delegate;
    }
}
