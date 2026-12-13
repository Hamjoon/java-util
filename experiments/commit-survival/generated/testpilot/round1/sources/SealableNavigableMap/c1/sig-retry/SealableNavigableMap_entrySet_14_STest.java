package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.AbstractMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests for {@link SealableNavigableMap#entrySet()}.
 */
public class SealableNavigableMap_entrySet_14_STest {

    @Test
    public void testEntrySet() {
        // Create a SealableNavigableMap and populate it
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // Obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Basic size check
        assertEquals("Entry set should contain three entries", 3, entrySet.size());

        // Verify that the set contains a known entry
        Map.Entry<String, Integer> expectedEntry = new AbstractMap.SimpleEntry<>("beta", 2);
        assertTrue("Entry set should contain the entry (beta,2)", entrySet.contains(expectedEntry));

        // Iterate over the set and collect keys to verify iteration works
        Set<String> keysSeen = new HashSet<>();
        for (Map.Entry<String, Integer> e : entrySet) {
            keysSeen.add(e.getKey());
        }
        assertThat("All keys should be present via iteration", keysSeen,
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // Remove an entry via the iterator and verify the map reflects the change
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if ("beta".equals(e.getKey())) {
                it.remove(); // remove the entry (beta,2)
                break;
            }
        }
        assertEquals("Map should now contain two entries after removal", 2, map.size());
        assertFalse("Map should no longer contain key 'beta'", map.containsKey("beta"));
        assertFalse("Entry set should no longer contain the removed entry", entrySet.contains(expectedEntry));

        // Seal the map and verify that the entry set becomes unmodifiable.
        // The SealableNavigableMap class provides a static `seal` method that returns a sealed view.
        SealableNavigableMap<String, Integer> sealedMap = SealableNavigableMap.seal(map);
        Set<Map.Entry<String, Integer>> sealedEntrySet = sealedMap.entrySet();

        try {
            sealedEntrySet.remove(new AbstractMap.SimpleEntry<>("alpha", 1));
            fail("Removing from a sealed map's entrySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException | IllegalStateException expected) {
            // Expected exception – the exact type may vary depending on implementation
        }

        // Also verify that attempting to modify an entry's value after sealing throws
        Map.Entry<String, Integer> entry = sealedEntrySet.iterator().next();
        try {
            entry.setValue(99);
            fail("Modifying an entry's value after sealing should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException | IllegalStateException expected) {
            // Expected exception
        }
    }
}
