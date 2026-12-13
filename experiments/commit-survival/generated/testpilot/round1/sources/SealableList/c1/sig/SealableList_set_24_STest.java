package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

/**
 * Tests the {@code set(int, T)} method of {@link SealableList}.
 * The test verifies that:
 * <ul>
 *   <li>The method returns the previous element.</li>
 *   <li>The element at the specified index is replaced.</li>
 *   <li>After the list is sealed, any attempt to modify it via {@code set}
 *       results in an {@link IllegalStateException}.</li>
 * </ul>
 */
public class SealableList_set_24_STest {

    @Test
    public void testSet() {
        // Create a SealableList with initial elements.
        SealableList<String> list = new SealableList<>(Arrays.asList("a", "b", "c"));

        // Verify the original element at index 1.
        assertEquals("b", list.get(1));

        // Replace the element at index 1 and capture the returned old value.
        String old = list.set(1, "x");
        assertEquals("b", old);               // set should return the previous element
        assertEquals("x", list.get(1));        // the new element should be stored

        // Seal the list – after this point any mutating operation must fail.
        list.seal();

        // Attempting to set a value after sealing should throw IllegalStateException.
        try {
            list.set(0, "y");
            fail("Expected IllegalStateException when calling set on a sealed list");
        } catch (IllegalStateException e) {
            // Expected exception – test passes.
            assertEquals("List is sealed and cannot be modified", e.getMessage());
        }
    }
}
