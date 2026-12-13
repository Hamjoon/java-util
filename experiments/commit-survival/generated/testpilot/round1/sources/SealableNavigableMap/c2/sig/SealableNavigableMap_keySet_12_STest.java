package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;
import java.util.Arrays;

public class SealableNavigableMap_keySet_12_STest {

    @Test
    public void testKeySet() {
        // Create a mutable SealableNavigableMap and populate it
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Obtain the key set view
        Set<String> keys = map.keySet();

        // Basic properties of the key set
        assertEquals("Key set should contain three elements", 3, keys.size());
        assertTrue("Key set should contain 'a'", keys.contains("a"));
        assertTrue("Key set should contain all inserted keys",
                keys.containsAll(Arrays.asList("a", "b", "c")));

        // Verify iteration order (NavigableMap is sorted by natural order of keys)
        Iterator<String> it = keys.iterator();
        assertEquals("First key should be 'a'", "a", it.next());
        assertEquals("Second key should be 'b'", "b", it.next());
        assertEquals("Third key should be 'c'", "c", it.next());
        assertFalse("No more elements expected", it.hasNext());

        // Mutate the underlying map and ensure the key set reflects the change
        map.put("d", 4);
        assertTrue("Key set should reflect newly added key 'd'", keys.contains("d"));
        assertEquals("Key set size should now be four", 4, keys.size());

        // Remove a key via the key set before sealing
        assertTrue("Removal via key set should succeed for existing key", keys.remove("b"));
        assertFalse("Map should no longer contain key 'b' after removal via key set", map.containsKey("b"));
        assertEquals("Key set size should decrease after removal", 3, keys.size());

        // Seal the map – after this point the map (and its views) become immutable
        map.seal();

        // Any mutating operation on the key set must now throw UnsupportedOperationException
        try {
            keys.remove("a");
            fail("Expected UnsupportedOperationException when removing from key set after seal");
        } catch (UnsupportedOperationException expected) {
            // Expected exception
        }

        // Also verify that the iterator's remove operation is prohibited after sealing
        try {
            Iterator<String> itr = keys.iterator();
            itr.next(); // advance to first element
            itr.remove();
            fail("Expected UnsupportedOperationException when calling iterator.remove() after seal");
        } catch (UnsupportedOperationException expected) {
            // Expected exception
        }
    }
}
