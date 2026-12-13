package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toArray()} method of {@link CaseInsensitiveSet}.
 */
public class CaseInsensitiveSet_toArray_7_STest {

    @Test
    public void testToArray() {
        // Arrange: create a case‑insensitive set and add elements that differ only by case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("apple");   // duplicate, should be ignored
        set.add("Banana");

        // Act: retrieve the backing array.
        Object[] array = set.toArray();

        // Assert: the array should contain exactly the two distinct values,
        // regardless of the order in which they appear.
        assertEquals("Array length should match the number of distinct elements", 2, array.length);
        assertThat("Array contents should be the distinct elements, case‑insensitively",
                array, Matchers.arrayContainingInAnyOrder("Apple", "Banana"));
    }
}
