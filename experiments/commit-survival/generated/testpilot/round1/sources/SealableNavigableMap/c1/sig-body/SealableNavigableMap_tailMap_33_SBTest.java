package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.Supplier;

public class SealableNavigableMap_tailMap_33_SBTest {

    @Test
    public void testTailMap() {
        // Set up a backing TreeMap with known ordering
        TreeMap<Integer, String> backing = new TreeMap<>();
        backing.put(1, "a");
        backing.put(2, "b");
        backing.put(3, "c");
        backing.put(4, "d");

        // Create a SealableNavigableMap that is *not* sealed (supplier always returns false)
        Supplier<Boolean> notSealed = () -> false;
        SealableNavigableMap<Integer, String> sealedMap = new SealableNavigableMap<>(backing, notSealed);

        // ----- inclusive tailMap -----
        NavigableMap<Integer, String> tailInclusive = sealedMap.tailMap(2, true);
        // The returned map should itself be a SealableNavigableMap (a view wrapper)
        assertTrue("tailMap(inclusive) should be a SealableNavigableMap",
                tailInclusive instanceof SealableNavigableMap);
        // It should contain keys 2,3,4
        assertEquals("Inclusive tailMap size", 3, tailInclusive.size());
        assertThat("Inclusive tailMap keys",
                tailInclusive.keySet(),
                Matchers.contains(2, 3, 4));

        // ----- exclusive tailMap -----
        NavigableMap<Integer, String> tailExclusive = sealedMap.tailMap(2, false);
        assertTrue("tailMap(exclusive) should be a SealableNavigableMap",
                tailExclusive instanceof SealableNavigableMap);
        // It should contain keys 3,4 only
        assertEquals("Exclusive tailMap size", 2, tailExclusive.size());
        assertThat("Exclusive tailMap keys",
                tailExclusive.keySet(),
                Matchers.contains(3, 4));

        // ----- mutation through the view should affect the backing map -----
        tailInclusive.put(5, "e");
        assertTrue("Backing map should contain newly added key 5", backing.containsKey(5));
        assertEquals("Value for key 5 in original SealableNavigableMap", "e", sealedMap.get(5));

        // Verify that the exclusive view also sees the new entry (since it's a view of the same underlying map)
        assertTrue("Exclusive view should now contain key 5", tailExclusive.containsKey(5));
        assertEquals("Value for key 5 in exclusive view", "e", tailExclusive.get(5));
    }
}
