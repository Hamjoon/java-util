package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;

/**
 * Tests for {@link SealableMap#keySet()}.
 */
public class SealableMap_keySet_9_STest {

    @Test
    public void testKeySet() {
        // Create a mutable SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<String, Integer>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Obtain the key set view
        Set<String> keySet = map.keySet();

        // The key set must reflect the map's contents
        assertEquals("Key set size should match map size", 3, keySet.size());
        assertTrue("Key set should contain 'alpha'", keySet.contains("alpha"));
        assertTrue("Key set should contain 'beta'", keySet.contains("beta"));
        assertTrue("Key set should contain 'gamma'", keySet.contains("gamma"));

        // Removing a key via the key set must remove the entry from the map
        assertTrue("Removing existing key should return true", keySet.remove("beta"));
        assertFalse("Key set should no longer contain removed key", keySet.contains("beta"));
        assertNull("Map should no longer contain the removed entry", map.get("beta"));
        assertEquals("Map size should shrink after removal via keySet", 2, map.size());

        // Removing via iterator must also affect the underlying map
        Iterator<String> it = keySet.iterator();
        assertTrue("Iterator should have next element", it.hasNext());
        String nextKey = it.next();
        it.remove(); // remove the element returned by next()
        assertFalse("Key set should no longer contain the iteratively removed key", keySet.contains(nextKey));
        assertNull("Map should no longer contain the iteratively removed entry", map.get(nextKey));
        assertEquals("Map size should reflect iterator removal", 1, map.size());

        // Seal the map – after sealing, the key set must become unmodifiable
        ((Sealable) map).seal(); // SealableMap implements Sealable

        // Any mutating operation on the key set must now throw UnsupportedOperationException
        try {
            keySet.remove("alpha");
            fail("Expected UnsupportedOperationException when removing from a sealed map's keySet");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        try {
            keySet.add("delta");
            fail("Expected UnsupportedOperationException when adding to a sealed map's keySet");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        try {
            Iterator<String> sealedIt = keySet.iterator();
            sealedIt.next(); // advance to the only remaining element
            sealedIt.remove(); // attempt removal via iterator
            fail("Expected UnsupportedOperationException when removing via iterator on a sealed map's keySet");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // The key set must still reflect the current (sealed) map contents
        assertEquals("Key set size after sealing should be 1", 1, keySet.size());
        assertTrue("Key set should still contain the remaining key 'gamma'", keySet.contains("gamma"));
    }
}
