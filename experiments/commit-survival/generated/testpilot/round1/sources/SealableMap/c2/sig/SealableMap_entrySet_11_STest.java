package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import java.util.Iterator;

public class SealableMap_entrySet_11_STest {

    @Test
    public void testEntrySet() {
        // Create a SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("one", 1);
        map.put("two", 2);

        // Verify entrySet reflects the current contents
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();
        assertEquals("Entry set size should match map size", 2, entrySet.size());
        assertTrue("Entry set should contain key 'one'",
                entrySet.stream().anyMatch(e -> e.getKey().equals("one") && e.getValue().equals(1)));
        assertTrue("Entry set should contain key 'two'",
                entrySet.stream().anyMatch(e -> e.getKey().equals("two") && e.getValue().equals(2)));

        // Remove an entry via the entrySet iterator and verify the map updates
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        assertTrue("Iterator should have at least one element", it.hasNext());
        Map.Entry<String, Integer> first = it.next();
        it.remove(); // remove the first entry

        assertEquals("Map size should be reduced after removal via entrySet", 1, map.size());
        assertEquals("Entry set size should reflect removal", 1, map.entrySet().size());
        assertFalse("Removed key should no longer be present",
                map.containsKey(first.getKey()));

        // Add another entry to ensure map is still mutable before sealing
        map.put("three", 3);
        assertEquals("Map size should be 2 after adding a new entry", 2, map.size());

        // Seal the map and verify that the entrySet becomes unmodifiable
        map.seal();
        Set<Map.Entry<String, Integer>> sealedEntrySet = map.entrySet();

        // Attempting to remove via the sealed entrySet should throw UnsupportedOperationException
        try {
            Iterator<Map.Entry<String, Integer>> sealedIt = sealedEntrySet.iterator();
            if (sealedIt.hasNext()) {
                sealedIt.next();
                sealedIt.remove();
                fail("Expected UnsupportedOperationException when removing from entrySet of a sealed map");
            }
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes
        }

        // Also verify that direct removal from the set throws the same exception
        try {
            sealedEntrySet.remove(sealedEntrySet.iterator().next());
            fail("Expected UnsupportedOperationException when calling remove on entrySet of a sealed map");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes
        }
    }
}
