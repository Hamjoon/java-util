package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

/**
 * Tests for {@link TrackingMap#keySet()}.
 */
public class TrackingMap_keySet_14_SBDTest {

    @Test
    public void testKeySet() {
        // Create a TrackingMap and populate it with some entries
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        map.put("b", 2);

        // Obtain the key set view
        Set<String> keys = map.keySet();

        // The key set should contain exactly the keys we added
        assertThat(keys, Matchers.containsInAnyOrder("a", "b"));

        // Removing a key via the key set must remove the entry from the map
        boolean removed = keys.remove("a");
        assertTrue("Key 'a' should be removed via keySet.remove()", removed);
        assertFalse("Map should no longer contain key 'a'", map.containsKey("a"));
        assertThat(keys, Matchers.not(Matchers.hasItem("a")));

        // Adding a new entry to the map must be reflected in the key set
        map.put("c", 3);
        assertTrue("Key set should reflect newly added key 'c'", keys.contains("c"));
        assertThat(keys, Matchers.containsInAnyOrder("b", "c"));

        // Removing via the iterator of the key set must also affect the map
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("b".equals(k)) {
                it.remove();
            }
        }
        assertFalse("Map should no longer contain key 'b' after iterator removal", map.containsKey("b"));
        assertFalse("Key set should no longer contain 'b' after iterator removal", keys.contains("b"));
        assertThat(keys, Matchers.contains("c"));

        // Verify that subsequent calls to keySet() return the same backing set
        Set<String> keysAgain = map.keySet();
        assertSame("Subsequent keySet() calls should return the same backing set", keys, keysAgain);
    }
}
