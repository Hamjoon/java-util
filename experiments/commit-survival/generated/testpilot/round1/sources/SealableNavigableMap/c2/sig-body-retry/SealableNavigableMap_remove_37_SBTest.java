package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#remove(Object)}.
 */
public class SealableNavigableMap_remove_37_SBTest {

    @Test
    public void testRemove() {
        // Create a SealableNavigableMap backed by a TreeMap and populate it.
        SealableNavigableMap<String, Integer> map =
                new SealableNavigableMap<String, Integer>(new TreeMap<String, Integer>());
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify normal removal works and returns the previous value.
        Integer removed = map.remove("two");
        assertThat("remove should return the previous value associated with the key",
                removed, Matchers.is(2));
        assertThat("map should no longer contain the removed key",
                map.containsKey("two"), Matchers.is(false));
        assertThat("size should be decreased by one",
                map.size(), Matchers.is(2));

        // Seal the map – further modifications must fail.
        ((Sealable) map).seal();

        // Attempting to remove after sealing should throw IllegalStateException.
        try {
            map.remove("one");
            fail("Expected IllegalStateException when removing from a sealed map");
        } catch (IllegalStateException e) {
            // Expected exception – verify the message mentions sealing (optional).
            assertThat(e.getMessage(), Matchers.containsString("sealed"));
        }

        // Ensure the map state is unchanged after the failed removal.
        assertThat("sealed map should still contain the key 'one'",
                map.containsKey("one"), Matchers.is(true));
        assertThat("sealed map size should remain unchanged after failed removal",
                map.size(), Matchers.is(2));
    }
}
