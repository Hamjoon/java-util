package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Iterator;
import java.util.Map.Entry;

/**
 * Tests the protected getNewMap() method of CompactLinkedMap.
 * The test uses a concrete subclass that exposes the method as public.
 */
public class CompactLinkedMap_getNewMap_1_SBTest {

    /** Simple subclass that makes the protected getNewMap() method public. */
    private static class TestCompactLinkedMap<K, V> extends CompactLinkedMap<K, V> {
        @Override
        public Map<K, V> getNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Create an instance of the test subclass.
        TestCompactLinkedMap<Integer, String> map = new TestCompactLinkedMap<>();

        // Invoke the method under test.
        Map<Integer, String> newMap = map.getNewMap();

        // 1. The returned map must be a LinkedHashMap (preserves insertion order).
        assertTrue("Returned map should be a LinkedHashMap",
                newMap instanceof LinkedHashMap);

        // 2. It must be initially empty.
        assertTrue("Returned map should be empty initially", newMap.isEmpty());
        assertEquals("Initial size should be 0", 0, newMap.size());

        // 3. Verify insertion‑order semantics of the returned map.
        newMap.put(2, "second");
        newMap.put(1, "first");
        newMap.put(3, "third");

        Iterator<Entry<Integer, String>> it = newMap.entrySet().iterator();

        // Expected order is the same as insertion order: 2, 1, 3.
        assertTrue("Iterator should have first element", it.hasNext());
        Entry<Integer, String> e1 = it.next();
        assertEquals(Integer.valueOf(2), e1.getKey());
        assertEquals("second", e1.getValue());

        assertTrue("Iterator should have second element", it.hasNext());
        Entry<Integer, String> e2 = it.next();
        assertEquals(Integer.valueOf(1), e2.getKey());
        assertEquals("first", e2.getValue());

        assertTrue("Iterator should have third element", it.hasNext());
        Entry<Integer, String> e3 = it.next();
        assertEquals(Integer.valueOf(3), e3.getKey());
        assertEquals("third", e3.getValue());

        assertFalse("Iterator should be exhausted", it.hasNext());
    }
}
