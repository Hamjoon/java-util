package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_toArray_7_STest {

    @Test
    public void testToArray() {
        // Arrange: create a case‑insensitive set and add elements with differing case
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        assertTrue(set.add("Apple"));
        assertTrue(set.add("banana"));
        // Adding a duplicate value with different case must not increase the set size
        assertFalse(set.add("APPLE"));

        // Act: obtain the array representation
        Object[] array1 = set.toArray();
        Object[] array2 = set.toArray(); // second call to verify a new array is returned

        // Assert: size is correct
        assertEquals("Array length should match set size", 2, array1.length);

        // Assert: array contains the expected values (case‑insensitively)
        assertTrue("Array should contain 'Apple' (any case)", containsIgnoreCase(array1, "Apple"));
        assertTrue("Array should contain 'banana' (any case)", containsIgnoreCase(array1, "banana"));

        // Assert: the returned array is a new instance each call (no shared mutable state)
        assertNotSame("Each call to toArray() should return a new array instance", array1, array2);

        // Assert: elements are of type String
        for (Object o : array1) {
            assertTrue("All elements returned by toArray() must be Strings", o instanceof String);
        }
    }

    /** Helper that checks whether an Object[] contains a String equal to {@code value} ignoring case. */
    private boolean containsIgnoreCase(Object[] array, String value) {
        for (Object o : array) {
            if (o instanceof String && ((String) o).equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }
}
