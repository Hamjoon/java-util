package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SealableMap#entrySet()}.
 */
public class SealableMap_entrySet_11_SBTest {

    @Test
    public void testEntrySet() {
        // --------------------------------------------------------------------
        // 1. Create a mutable SealableMap and populate it.
        // --------------------------------------------------------------------
        // SealableMap does not have a no‑arg constructor in this version, so we
        // provide an underlying mutable map (HashMap) to wrap.
        SealableMap<String, Integer> map = new SealableMap<>(new HashMap<>());

        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // --------------------------------------------------------------------
        // 2. Verify that entrySet reflects the current contents of the map.
        // --------------------------------------------------------------------
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals("entrySet size must match map size", 3, entrySet.size());

        // contains() works with Map.Entry implementations that implement equals()
        assertTrue("entrySet must contain entry (one,1)",
                entrySet.contains(new AbstractMap.SimpleEntry<>("one", 1)));
        assertTrue("entrySet must contain entry (two,2)",
                entrySet.contains(new AbstractMap.SimpleEntry<>("two", 2)));
        assertTrue("entrySet must contain entry (three,3)",
                entrySet.contains(new AbstractMap.SimpleEntry<>("three", 3)));

        // --------------------------------------------------------------------
        // 3. Verify that modifications through the entrySet affect the map.
        // --------------------------------------------------------------------
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("two".equals(e.getKey())) {
                it.remove();               // remove the entry via the iterator
            }
        }
        assertFalse("Map must no longer contain key \"two\" after removal via entrySet",
                map.containsKey("two"));
        assertEquals("Map size must be 2 after removal", 2, map.size());

        // --------------------------------------------------------------------
        // 4. Verify that the entrySet view stays in sync after the map changes.
        // --------------------------------------------------------------------
        map.put("four", 4);
        assertEquals("entrySet must reflect new entry", 3, entrySet.size());
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("four", 4)));

        // --------------------------------------------------------------------
        // 5. Seal the map and verify that mutating operations on entrySet are blocked.
        // --------------------------------------------------------------------
        map.seal();   // make the map immutable

        Set<Map.Entry<String, Integer>> sealedEntrySet = map.entrySet();

        // 5a. iterator.remove() must throw UnsupportedOperationException
        Iterator<Map.Entry<String, Integer>> sealedIt = sealedEntrySet.iterator();
        assertTrue("There must be at least one element in the sealed entrySet", sealedIt.hasNext());
        sealedIt.next(); // advance to first element
        try {
            sealedIt.remove();
            fail("iterator.remove() on a sealed entrySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // 5b. entrySet.remove(Object) must also throw UnsupportedOperationException
        try {
            sealedEntrySet.remove(new AbstractMap.SimpleEntry<>("one", 1));
            fail("entrySet.remove() on a sealed map should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // 5c. entrySet.add(...) is not supported regardless of sealed state
        try {
            sealedEntrySet.add(new AbstractMap.SimpleEntry<>("five", 5));
            fail("entrySet.add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // --------------------------------------------------------------------
        // 6. Verify that the map content has not changed after the failed mutating attempts.
        // --------------------------------------------------------------------
        assertTrue("Map must still contain key \"one\"", map.containsKey("one"));
        assertTrue("Map must still contain key \"three\"", map.containsKey("three"));
        assertTrue("Map must still contain key \"four\"", map.containsKey("four"));
        assertEquals("Map size must remain 3 after attempted mutations on sealed entrySet", 3, map.size());
    }
}
