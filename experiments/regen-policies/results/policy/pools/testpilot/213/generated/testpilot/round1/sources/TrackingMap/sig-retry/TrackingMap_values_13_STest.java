package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Iterator;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.HashMap;

/**
 * Tests the {@code values()} view of {@link TrackingMap}.
 */
public class TrackingMap_values_13_STest {

    @Test
    public void testValues() {
        // create a TrackingMap and populate it
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // obtain the values collection
        Collection<Integer> values = map.values();

        // 1. The collection reflects the map's current contents
        assertEquals(3, values.size());
        assertTrue(values.containsAll(Arrays.asList(10, 20, 30)));

        // 2. Removing an element via the iterator removes the corresponding entry from the map
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(20)) {
                it.remove();               // should delete the "beta" entry
                break;
            }
        }
        assertEquals(2, map.size());
        assertFalse(map.containsKey("beta"));
        assertFalse(values.contains(20));

        // 3. Adding a new entry to the map is immediately visible in the values view
        map.put("delta", 40);
        assertEquals(3, values.size());
        assertTrue(values.contains(40));

        // 4. The values collection must be unmodifiable for add operations (as per Map contract)
        try {
            values.add(99);
            fail("Expected UnsupportedOperationException when adding to values collection");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // 5. Removing via the collection's remove(Object) also removes the map entry
        assertTrue(values.remove(10));
        assertFalse(map.containsKey("alpha"));
        assertEquals(2, map.size());
        assertFalse(values.contains(10));
    }
}
