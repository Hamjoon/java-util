package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ArrayUtilities#getArraySubset(Object[], int, int)}.
 */
public class ArrayUtilities_getArraySubset_7_STest {

    @Test
    public void testGetArraySubset() {
        // Prepare a source array.
        Integer[] source = new Integer[]{0, 1, 2, 3, 4};

        // 1. Normal subset (start inclusive, end exclusive).
        Integer[] sub = ArrayUtilities.getArraySubset(source, 1, 4);
        assertArrayEquals(new Integer[]{1, 2, 3}, sub);

        // 2. Full‑range subset – should be equal in content but a different instance.
        Integer[] full = ArrayUtilities.getArraySubset(source, 0, source.length);
        assertArrayEquals(source, full);
        assertNotSame("Full‑range subset must be a new array", source, full);

        // 3. Empty subset – start == end yields an empty array of the same component type.
        Integer[] empty = ArrayUtilities.getArraySubset(source, 2, 2);
        assertEquals("Empty subset should have length 0", 0, empty.length);
        assertEquals("Component type should be Integer", Integer.class, empty.getClass().getComponentType());

        // 4. Invalid indices – expect an exception (implementation may throw either
        //    IllegalArgumentException or IndexOutOfBoundsException).
        try {
            ArrayUtilities.getArraySubset(source, -1, 3);
            fail("Expected an exception for negative start index");
        } catch (Exception e) {
            assertThat(e, Matchers.anyOf(
                    Matchers.instanceOf(IndexOutOfBoundsException.class),
                    Matchers.instanceOf(IllegalArgumentException.class)
            ));
        }

        try {
            ArrayUtilities.getArraySubset(source, 1, 6);
            fail("Expected an exception for end index beyond array length");
        } catch (Exception e) {
            assertThat(e, Matchers.anyOf(
                    Matchers.instanceOf(IndexOutOfBoundsException.class),
                    Matchers.instanceOf(IllegalArgumentException.class)
            ));
        }
    }
}
