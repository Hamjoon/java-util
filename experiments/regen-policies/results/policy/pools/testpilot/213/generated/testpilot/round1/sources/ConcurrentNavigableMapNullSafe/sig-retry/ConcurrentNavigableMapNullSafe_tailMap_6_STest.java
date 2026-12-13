package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_tailMap_6_STest {

    @Test
    public void testTailMap() {
        // -----------------------------------------------------------------
        // Set‑up a simple ConcurrentNavigableMap and wrap it with the
        // null‑safe decorator.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "a");
        base.put(2, "b");
        base.put(3, "c");

        // Explicit generic type arguments are required for the constructor
        // to avoid the “cannot infer type arguments” compilation error.
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(base);

        // -----------------------------------------------------------------
        // 1️⃣  Inclusive tailMap – should contain the fromKey and all higher keys.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> inclusive = safe.tailMap(2, true);
        assertEquals("Inclusive tailMap should have 2 entries", 2, inclusive.size());
        assertTrue("Inclusive tailMap must contain key 2", inclusive.containsKey(2));
        assertTrue("Inclusive tailMap must contain key 3", inclusive.containsKey(3));
        assertFalse("Inclusive tailMap must not contain key 1", inclusive.containsKey(1));

        // -----------------------------------------------------------------
        // 2️⃣  Exclusive tailMap – should contain only keys greater than fromKey.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> exclusive = safe.tailMap(2, false);
        assertEquals("Exclusive tailMap should have 1 entry", 1, exclusive.size());
        assertTrue("Exclusive tailMap must contain key 3", exclusive.containsKey(3));
        assertFalse("Exclusive tailMap must not contain key 2", exclusive.containsKey(2));

        // -----------------------------------------------------------------
        // 3️⃣  Null fromKey – the contract of ConcurrentNavigableMapNullSafe is to
        //     treat a null key as the lowest possible key, i.e. return the whole map.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> nullKeyMap = safe.tailMap(null, true);
        assertEquals("Null‑key tailMap should contain all entries", 3, nullKeyMap.size());
        assertTrue(nullKeyMap.containsKey(1));
        assertTrue(nullKeyMap.containsKey(2));
        assertTrue(nullKeyMap.containsKey(3));

        // -----------------------------------------------------------------
        // 4️⃣  Verify that the returned view is live – modifications affect the
        //     underlying map.
        // -----------------------------------------------------------------
        inclusive.put(4, "d");
        assertTrue("Underlying map must reflect changes made through the view", safe.containsKey(4));
        assertEquals("Value for newly added key must be correct", "d", safe.get(4));

        // Also ensure that the exclusive view sees the new entry when appropriate.
        assertTrue("Exclusive view should now contain the newly added key 4", exclusive.containsKey(4));
    }
}
