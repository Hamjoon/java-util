package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Arrays;
import java.util.Iterator;

public class SealableMap_values_10_STest {

    @Test
    public void testValues() {
        // Create a SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // Obtain the values collection and verify its contents
        Collection<Integer> values = map.values();
        assertEquals("Initial size should be 2", 2, values.size());
        assertTrue("Values should contain 1 and 2", values.containsAll(Arrays.asList(1, 2)));

        // Adding a new entry should be reflected in the same values view
        map.put("c", 3);
        assertEquals("Size after adding another entry should be 3", 3, values.size());
        assertTrue("Values should now contain 3", values.contains(3));

        // Verify iterator works before sealing
        Iterator<Integer> iter = values.iterator();
        assertTrue("Iterator should have at least one element", iter.hasNext());
        Integer first = iter.next();
        assertNotNull("First element from iterator should not be null", first);
        // No removal before sealing
        iter.remove(); // allowed because map is not sealed

        // Seal the map – further modifications via the values view must be prohibited
        map.seal();

        Collection<Integer> sealedValues = map.values();

        // Attempt to remove an element directly from the collection
        try {
            sealedValues.remove(1);
            fail("Expected UnsupportedOperationException when removing from sealed values collection");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // Attempt to remove via iterator after sealing
        Iterator<Integer> sealedIter = sealedValues.iterator();
        assertTrue("Iterator should have elements after sealing", sealedIter.hasNext());
        sealedIter.next();
        try {
            sealedIter.remove();
            fail("Expected UnsupportedOperationException when calling iterator.remove() on sealed values collection");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // Ensure the collection still reflects the map's current state
        assertEquals("Sealed values size should still be 3", 3, sealedValues.size());
        assertTrue("Sealed values should contain 2, 3 and the element removed earlier (if any)", sealedValues.containsAll(Arrays.asList(2, 3)));
    }
}
