package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import java.util.Arrays;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class SealableNavigableMap_keySet_12_SBTest {

    @Test
    public void testKeySet() {
        // create a SealableNavigableMap and populate it
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(new TreeMap<>());
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        // obtain the key set
        Set<Integer> keySet = map.keySet();

        // basic assertions about the key set contents
        assertEquals(3, keySet.size());
        assertTrue(keySet.containsAll(Arrays.asList(1, 2, 3)));

        // remove a key through the key set iterator and verify the map reflects the change
        Iterator<Integer> it = keySet.iterator();
        assertTrue(it.hasNext());
        Integer first = it.next();
        it.remove(); // should remove the entry from the underlying map
        assertFalse(keySet.contains(first));
        assertFalse(map.containsKey(first));
        assertEquals(2, keySet.size());

        // seal the map – after this the key set must become immutable
        map.seal();

        // any mutating operation on the key set should now throw UnsupportedOperationException
        try {
            keySet.remove(2);
            fail("Expected UnsupportedOperationException after sealing the map");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            keySet.clear();
            fail("Expected UnsupportedOperationException after sealing the map");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // the key set should still reflect the current map contents
        assertEquals(2, keySet.size());
        assertTrue(keySet.containsAll(Arrays.asList(2, 3)));
    }
}
