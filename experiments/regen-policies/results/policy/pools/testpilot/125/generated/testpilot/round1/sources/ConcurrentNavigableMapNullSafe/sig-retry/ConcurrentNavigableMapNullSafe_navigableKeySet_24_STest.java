package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Arrays;

public class ConcurrentNavigableMapNullSafe_navigableKeySet_24_STest {

    @Test
    public void testNavigableKeySet() {
        // Arrange – create a real ConcurrentNavigableMap and wrap it
        ConcurrentSkipListMap<Integer, String> underlying = new ConcurrentSkipListMap<>();
        underlying.put(1, "one");
        underlying.put(2, "two");
        // Explicitly specify the generic type arguments for the wrapper
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(underlying);

        // Act – obtain the navigable key set view
        NavigableSet<Integer> keySet = safeMap.navigableKeySet();

        // Assert – the view reflects the underlying map contents
        assertEquals("Key set size should match underlying map size", 2, keySet.size());
        assertTrue("Key set should contain key 1", keySet.contains(1));
        assertTrue("Key set should contain key 2", keySet.contains(2));
        assertTrue("Key set should contain exactly the expected keys",
                keySet.containsAll(Arrays.asList(1, 2)));

        // Removing a key via the view must remove it from the underlying map
        assertTrue("Removing existing key should return true", keySet.remove(1));
        assertFalse("Underlying map should no longer contain removed key", underlying.containsKey(1));
        assertFalse("Key set should no longer contain removed key", keySet.contains(1));

        // Removing a non‑existent key should return false and not affect the map
        assertFalse("Removing absent key should return false", keySet.remove(99));
        assertEquals("Map size should remain unchanged after failed removal", 1, underlying.size());

        // The navigableKeySet view is not modifiable for addition – it must throw
        try {
            keySet.add(3);
            fail("Adding to the navigableKeySet view should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
