package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;
import java.util.HashMap;

public class TrackingMap_keySet_14_SBDTest {

    @Test
    public void testKeySet() {
        // Create a TrackingMap and populate it.
        // TrackingMap does not have a zero‑argument constructor, so we initialise it
        // with an empty backing map.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());

        map.put("alpha", 1);
        map.put("beta", 2);

        // Obtain the key set view
        Set<String> keySet = map.keySet();

        // The key set should contain exactly the keys we added
        assertEquals("Key set size should be 2", 2, keySet.size());
        assertTrue("Key set should contain 'alpha'", keySet.contains("alpha"));
        assertTrue("Key set should contain 'beta'", keySet.contains("beta"));

        // Removing a key from the map should be reflected in the key set
        map.remove("alpha");
        assertFalse("Key set should no longer contain 'alpha' after removal from map", keySet.contains("alpha"));
        assertEquals("Key set size should be 1 after removal", 1, keySet.size());

        // The key set returned by Map.keySet() is not expected to support add()
        try {
            keySet.add("gamma");
            fail("Adding to the key set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }

        // Removing via the iterator should remove the entry from the underlying map
        Iterator<String> iterator = keySet.iterator();
        while (iterator.hasNext()) {
            String key = iterator.next();
            if ("beta".equals(key)) {
                iterator.remove();
            }
        }
        assertFalse("Map should no longer contain 'beta' after iterator removal", map.containsKey("beta"));
        assertTrue("Key set should be empty after removing the last key", keySet.isEmpty());
    }
}
