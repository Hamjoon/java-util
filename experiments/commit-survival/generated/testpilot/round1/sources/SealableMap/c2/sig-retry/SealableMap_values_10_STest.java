package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collection;
import java.util.Iterator;

/**
 * Tests for {@link SealableMap#values()}.
 */
public class SealableMap_values_10_STest {

    @Test
    public void testValues() {
        // Create a SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Obtain the values collection
        Collection<Integer> values = map.values();

        // The collection should contain exactly the three values
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3));
        assertEquals(3, values.size());

        // Modifying the map should be reflected in the values collection
        map.put("four", 4);
        assertThat(values, Matchers.containsInAnyOrder(1, 2, 3, 4));
        assertEquals(4, values.size());

        // Removing an entry via the values collection should affect the map
        boolean removed = values.remove(2);
        assertTrue("Value 2 should be removable via the collection", removed);
        assertFalse(map.containsKey("two"));
        assertThat(values, Matchers.containsInAnyOrder(1, 3, 4));
        assertEquals(3, values.size());

        // Removing via iterator should also affect the map
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            Integer v = it.next();
            if (v.equals(3)) {
                it.remove();
                break;
            }
        }
        assertFalse(map.containsKey("three"));
        assertThat(values, Matchers.containsInAnyOrder(1, 4));
        assertEquals(2, values.size());

        // Seal the map – after sealing, the values collection must be unmodifiable
        ((Sealable) map).seal();

        // Attempting to add via the collection should throw UnsupportedOperationException
        try {
            values.add(99);
            fail("Adding to a sealed map's values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Attempting to remove via the collection should also throw UnsupportedOperationException
        try {
            values.remove(1);
            fail("Removing from a sealed map's values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Attempting to remove via iterator should also throw UnsupportedOperationException
        Iterator<Integer> sealedIt = values.iterator();
        assertTrue(sealedIt.hasNext());
        sealedIt.next(); // advance to first element
        try {
            sealedIt.remove();
            fail("Iterator.remove() on a sealed map's values collection should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // The underlying map must still contain the remaining values
        assertThat(map.values(), Matchers.containsInAnyOrder(1, 4));
    }
}
