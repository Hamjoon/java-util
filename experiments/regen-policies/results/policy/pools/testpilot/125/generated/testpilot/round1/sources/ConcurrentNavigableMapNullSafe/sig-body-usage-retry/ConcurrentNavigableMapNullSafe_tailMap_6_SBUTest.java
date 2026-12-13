package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_tailMap_6_SBUTest {

    @Test
    public void testTailMap() {
        // Set up a base ConcurrentNavigableMap with a known ordering.
        ConcurrentNavigableMap<String, Integer> base = new ConcurrentSkipListMap<>();
        base.put("A", 1);
        base.put("B", 2);
        base.put("C", 3);
        base.put("D", 4);

        // Wrap the base map with the null‑safe implementation.
        // Explicitly specify the generic types to avoid type‑inference issues.
        ConcurrentNavigableMapNullSafe<String, Integer> safe = new ConcurrentNavigableMapNullSafe<String, Integer>(base, null);

        // 1️⃣ Inclusive tailMap – should contain the fromKey and all higher keys.
        ConcurrentNavigableMap<String, Integer> tailInclusive = safe.tailMap("B", true);
        assertEquals("Inclusive tailMap should have three entries", 3, tailInclusive.size());
        assertTrue("Inclusive tailMap must contain key B", tailInclusive.containsKey("B"));
        assertTrue("Inclusive tailMap must contain key C", tailInclusive.containsKey("C"));
        assertTrue("Inclusive tailMap must contain key D", tailInclusive.containsKey("D"));

        // 2️⃣ Exclusive tailMap – should omit the fromKey.
        ConcurrentNavigableMap<String, Integer> tailExclusive = safe.tailMap("B", false);
        assertEquals("Exclusive tailMap should have two entries", 2, tailExclusive.size());
        assertFalse("Exclusive tailMap must not contain key B", tailExclusive.containsKey("B"));
        assertTrue("Exclusive tailMap must contain key C", tailExclusive.containsKey("C"));
        assertTrue("Exclusive tailMap must contain key D", tailExclusive.containsKey("D"));

        // 3️⃣ Mutations on the view must be reflected in the original map.
        tailInclusive.remove("C");
        assertFalse("After removal, original map must not contain key C", safe.containsKey("C"));
        assertFalse("After removal, underlying map must not contain key C", base.containsKey("C"));
        assertEquals("Tail view size should shrink after removal", 2, tailInclusive.size());
        assertEquals("Original map size should shrink after removal", 3, safe.size());
    }
}
