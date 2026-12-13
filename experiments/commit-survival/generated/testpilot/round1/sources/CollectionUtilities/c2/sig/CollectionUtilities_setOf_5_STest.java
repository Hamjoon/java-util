package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link CollectionUtilities#setOf(Object...)}.
 */
public class CollectionUtilities_setOf_5_STest {

    @Test
    public void testSetOf() {
        // Arrange: an array with duplicates, a null element and normal values
        Integer[] source = new Integer[] { 1, 2, 2, 3, null };

        // Act: create a set from the array
        Set<Integer> result = CollectionUtilities.setOf(source);

        // Assert: the set is not null
        assertNotNull("Resulting set should not be null", result);

        // Assert: size reflects duplicate removal (4 distinct elements: 1,2,3,null)
        assertEquals("Set should contain 4 distinct elements", 4, result.size());

        // Assert: contains all expected elements (order is irrelevant)
        assertThat("Set should contain exactly the expected elements",
                result, Matchers.containsInAnyOrder(1, 2, 3, null));

        // Assert: the original array is unchanged (setOf should not modify the input)
        assertArrayEquals("Original array must remain unchanged",
                new Integer[] { 1, 2, 2, 3, null }, source);
    }
}
