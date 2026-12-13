package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@code toArray()} method of {@link CompactSet}.
 */
public class CompactSet_toArray_13_STest {

    @Test
    public void testToArray() {
        // Arrange: create a set and populate it with known elements
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act: obtain an array representation of the set
        Object[] firstArray = set.toArray();

        // Assert: the array must contain exactly the three elements added
        assertEquals("Array length should match set size", 3, firstArray.length);
        List<Object> asList = Arrays.asList(firstArray);
        assertTrue("Array should contain 'alpha'", asList.contains("alpha"));
        assertTrue("Array should contain 'beta'",  asList.contains("beta"));
        assertTrue("Array should contain 'gamma'", asList.contains("gamma"));

        // Assert: each call to toArray() must return a new array instance
        Object[] secondArray = set.toArray();
        assertNotSame("Subsequent toArray() calls must return different array objects",
                      firstArray, secondArray);

        // Act: modify the set after the first array was created
        set.add("delta");

        // Assert: the previously obtained array must remain unchanged
        assertEquals("Original array length must stay unchanged after set mutation",
                     3, firstArray.length);
        assertFalse("Original array must not contain newly added element",
                    Arrays.asList(firstArray).contains("delta"));
    }
}
