package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_toArray_7_STest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements that differ only by case
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Hello");
        set.add("world");
        set.add("HELLO"); // duplicate, should not increase size

        // Verify the set size reflects case‑insensitive uniqueness
        assertEquals(2, set.size());

        // Convert to an array and verify its contents
        Object[] array = set.toArray();
        assertEquals(2, array.length);
        boolean hasHello = false;
        boolean hasWorld = false;
        for (Object o : array) {
            assertTrue(o instanceof String);
            String s = (String) o;
            if (s.equalsIgnoreCase("Hello")) {
                hasHello = true;
            }
            if (s.equalsIgnoreCase("world")) {
                hasWorld = true;
            }
        }
        assertTrue("Array should contain a value equal to \"Hello\" (ignoring case)", hasHello);
        assertTrue("Array should contain a value equal to \"world\" (ignoring case)", hasWorld);

        // Ensure each call returns a fresh array instance
        Object[] secondArray = set.toArray();
        assertNotSame("Each call to toArray() should return a new array", array, secondArray);

        // Modifying the returned array must not affect the set
        array[0] = "changed";
        assertFalse("Modifying the returned array must not add the new value to the set",
                set.contains("changed"));
        // Original values must still be present
        assertTrue(set.contains("Hello"));
        assertTrue(set.contains("world"));
    }
}
