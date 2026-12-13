package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

/**
 * Tests the {@link CaseInsensitiveSet#toArray()} method.
 */
public class CaseInsensitiveSet_toArray_7_SBTest {

    @Test
    public void testToArray() {
        // Arrange: create a case‑insensitive set and add values with mixed case.
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Hello");
        set.add("world");
        set.add("HELLO"); // duplicate, should be ignored because of case‑insensitivity

        // Act: obtain the array representation.
        Object[] firstArray = set.toArray();
        Object[] secondArray = set.toArray(); // call a second time to verify a new array is created

        // Assert: the array length reflects the number of *unique* case‑insensitive entries.
        assertEquals("Array length should be 2 (unique case‑insensitive elements)", 2, firstArray.length);

        // Convert to a sorted String[] for deterministic comparison.
        String[] actual = Arrays.stream(firstArray)
                                .map(Object::toString)
                                .sorted()
                                .toArray(String[]::new);
        String[] expected = {"hello", "world"}; // toArray returns lower‑cased keys

        assertArrayEquals("Array contents should be the lower‑cased set elements", expected, actual);

        // Verify that a new array instance is returned on each call.
        assertNotSame("Each call to toArray() should return a new array instance", firstArray, secondArray);
    }
}
