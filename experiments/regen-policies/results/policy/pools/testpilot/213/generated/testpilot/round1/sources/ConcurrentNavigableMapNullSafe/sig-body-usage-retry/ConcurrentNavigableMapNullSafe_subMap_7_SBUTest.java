package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_subMap_7_SBUTest {

    @Test
    public void testSubMap() {
        // Set up a backing ConcurrentSkipListMap (which is naturally sorted)
        ConcurrentNavigableMap<String, Integer> backing = new ConcurrentSkipListMap<>();
        backing.put("A", 1);
        backing.put("B", 2);
        backing.put("C", 3);
        backing.put("D", 4);
        backing.put("E", 5);

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<String, Integer>(backing);

        // Obtain a sub‑map from "B" (inclusive) to "D" (exclusive)
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("B", "D");

        // Basic view properties
        assertNotNull("subMap should not be null", sub);
        assertThat("subMap should contain exactly two entries", sub.size(), Matchers.is(2));
        assertTrue("subMap should contain key \"B\"", sub.containsKey("B"));
        assertTrue("subMap should contain key \"C\"", sub.containsKey("C"));
        assertFalse("subMap should not contain key \"D\"", sub.containsKey("D"));
        assertThat(sub.get("B"), Matchers.is(2));
        assertThat(sub.get("C"), Matchers.is(3));

        // Mutations in the sub‑map must be reflected in the original map
        sub.remove("B");
        assertFalse("Original map should no longer contain \"B\" after removal via subMap", map.containsKey("B"));
        assertFalse("SubMap should no longer contain \"B\" after removal", sub.containsKey("B"));
        assertThat("Original map size should be reduced", map.size(), Matchers.is(4));

        // Mutations in the original map must be visible in the sub‑map
        map.put("B", 22);
        assertTrue("SubMap should see newly added \"B\"", sub.containsKey("B"));
        assertThat(sub.get("B"), Matchers.is(22));

        // Attempt to insert a key outside the sub‑map range should throw IllegalArgumentException
        try {
            sub.put("D", 44); // "D" is the exclusive upper bound
            fail("Putting a key equal to the exclusive upper bound should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }

        // Null keys are not allowed – the implementation should propagate the NPE from the backing map
        try {
            map.subMap(null, "C");
            fail("Calling subMap with a null fromKey should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }

        try {
            map.subMap("A", null);
            fail("Calling subMap with a null toKey should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
