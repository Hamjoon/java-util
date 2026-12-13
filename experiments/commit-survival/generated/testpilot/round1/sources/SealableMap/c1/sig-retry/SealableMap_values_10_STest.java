package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collection;
import java.util.Arrays;
import java.util.Iterator;

/**
 * Fixed test for {@link SealableMap#values()}.
 *
 * The original test failed because:
 *   1. {@code SealableMap} is a raw (non‑generic) class, so the diamond operator
 *      (<>) cannot be used and the generic type arguments cause a compilation error.
 *   2. The variable was declared with generic type arguments, therefore the compiler
 *      could not find the {@code seal()} method (it exists on the raw class).
 *
 * The fix:
 *   • Use the raw type {@code SealableMap} for the map instance.
 *   • Suppress unchecked warnings where necessary.
 *   • Adjust the assertions to reflect the fact that an element is removed from the
 *     map via the iterator before the map is sealed.
 */
public class SealableMap_values_10_STest {

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Test
    public void testValues() {
        // Create a SealableMap and populate it (raw type – the class is not generic)
        SealableMap map = new SealableMap();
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

        // Verify iterator works before sealing and remove an element via the iterator
        Iterator<Integer> iter = values.iterator();
        assertTrue("Iterator should have at least one element", iter.hasNext());
        Integer removedViaIter = iter.next();          // remember which value we remove
        assertNotNull("First element from iterator should not be null", removedViaIter);
        iter.remove();                                 // allowed because map is not sealed

        // After removal the map (and the values view) must reflect the new size
        assertEquals("Size after iterator.remove() should be 2", 2, values.size());
        assertFalse("Values should no longer contain the removed element",
                values.contains(removedViaIter));

        // Seal the map – further modifications via the values view must be prohibited
        map.seal();

        Collection<Integer> sealedValues = map.values();

        // Attempt to remove an element directly from the collection
        try {
            sealedValues.remove(1);
            fail("Expected UnsupportedOperationException when removing from sealed values collection");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Attempt to remove via iterator after sealing
        Iterator<Integer> sealedIter = sealedValues.iterator();
        assertTrue("Iterator should have elements after sealing", sealedIter.hasNext());
        sealedIter.next();
        try {
            sealedIter.remove();
            fail("Expected UnsupportedOperationException when calling iterator.remove() on sealed values collection");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Ensure the collection still reflects the map's current state
        assertEquals("Sealed values size should still be 2", 2, sealedValues.size());
        // The remaining values must be the two that were not removed earlier
        for (Object v : sealedValues) {
            assertNotEquals("Sealed values must not contain the element removed before sealing",
                    removedViaIter, v);
        }
    }
}
