package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;

public class CompactMap_keySet_13_STest {

    @Test
    public void testKeySet() {
        // Create a CompactMap and populate it
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Obtain the keySet view
        Set<String> keySet = map.keySet();

        // Basic properties
        assertNotNull("keySet should not be null", keySet);
        assertEquals("keySet size should match map size", 3, keySet.size());
        assertTrue("keySet should contain 'alpha'", keySet.contains("alpha"));
        assertTrue("keySet should contain 'beta'", keySet.contains("beta"));
        assertTrue("keySet should contain 'gamma'", keySet.contains("gamma"));

        // Removing a key via the keySet should affect the map
        boolean removed = keySet.remove("beta");
        assertTrue("Removing 'beta' via keySet should return true", removed);
        assertFalse("Map should no longer contain key 'beta'", map.containsKey("beta"));
        assertEquals("Map size should decrease after removal", 2, map.size());
        assertEquals("keySet size should reflect removal", 2, keySet.size());

        // Adding a new entry to the map should be reflected in the keySet
        map.put("delta", 4);
        assertTrue("keySet should reflect newly added key 'delta'", keySet.contains("delta"));
        assertEquals("keySet size should reflect new entry", 3, keySet.size());

        // Iterator removal should also affect both map and keySet
        Iterator<String> it = keySet.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("alpha".equals(k)) {
                it.remove(); // remove via iterator
            }
        }
        assertFalse("Map should no longer contain 'alpha' after iterator removal", map.containsKey("alpha"));
        assertFalse("keySet should no longer contain 'alpha' after iterator removal", keySet.contains("alpha"));
        assertEquals("Final map size should be 2", 2, map.size());
        assertEquals("Final keySet size should be 2", 2, keySet.size());
    }
}
