package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentNavigableMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_keySet_27_SBTest {

    @Test
    public void testKeySet() {
        // Create a real concurrent navigable map and wrap it with the null‑safe wrapper
        ConcurrentNavigableMap<String, Integer> backingMap = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<String, Integer>(backingMap);

        // Populate the map
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Obtain the navigable key set (the Map.keySet() returns a plain Set, not a NavigableSet)
        NavigableSet<String> keySet = map.navigableKeySet();

        // Verify the returned type is a NavigableSet
        assertTrue("keySet should be a NavigableSet", keySet instanceof NavigableSet);

        // Verify size and contents
        assertEquals("keySet size should match map size", 3, keySet.size());
        assertTrue("keySet should contain 'alpha'", keySet.contains("alpha"));
        assertTrue("keySet should contain 'beta'", keySet.contains("beta"));
        assertTrue("keySet should contain 'gamma'", keySet.contains("gamma"));

        // Verify ordering (natural order of strings)
        assertEquals("first key should be 'alpha'", "alpha", keySet.first());
        assertEquals("last key should be 'gamma'", "gamma", keySet.last());

        // Remove a key via the keySet view and ensure the map reflects the change
        assertTrue("remove should succeed", keySet.remove("beta"));
        assertFalse("map should no longer contain 'beta'", map.containsKey("beta"));
        assertEquals("keySet size should decrease after removal", 2, keySet.size());

        // Add a new entry directly to the map and verify the keySet view updates automatically
        map.put("delta", 4);
        assertTrue("keySet should reflect newly added key 'delta'", keySet.contains("delta"));
        assertEquals("keySet size should reflect new entry", 3, keySet.size());

        // Verify navigable operations still work after modifications
        assertEquals("lower key of 'gamma' should be 'alpha'", "alpha", keySet.lower("gamma"));
        assertEquals("higher key of 'alpha' should be 'delta'", "delta", keySet.higher("alpha"));
    }
}
