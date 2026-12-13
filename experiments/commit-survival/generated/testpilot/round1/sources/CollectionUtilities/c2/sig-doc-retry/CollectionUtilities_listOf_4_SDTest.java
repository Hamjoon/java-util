package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CollectionUtilities_listOf_4_SDTest {

    @Test
    public void testListOf() {
        // Prepare a source array with several elements, including a null
        String[] source = new String[] { "alpha", "beta", null, "gamma" };

        // Call the method under test
        List<String> result = CollectionUtilities.listOf(source);

        // Verify the list is not null and has the expected size
        assertNotNull("Resulting list should not be null", result);
        assertEquals("Resulting list should have the same number of elements as the source array",
                     source.length, result.size());

        // Verify the contents and order (including the null element)
        assertThat("Resulting list should contain the same elements in order",
                   result, contains("alpha", "beta", null, "gamma"));

        // Verify that modifications to the returned list do NOT affect the original array
        // and that the list is immutable (as per the current implementation of CollectionUtilities.listOf)
        assertThrows("Attempting to modify the list should throw UnsupportedOperationException",
                     UnsupportedOperationException.class,
                     () -> result.set(0, "delta"));
        assertEquals("Original array element should remain unchanged after attempted list modification",
                     "alpha", source[0]);

        // Verify that the list is indeed immutable – adding an element should also fail
        assertThrows("Attempting to add to the list should throw UnsupportedOperationException",
                     UnsupportedOperationException.class,
                     () -> result.add("epsilon"));
        // Size must remain unchanged
        assertEquals("List size should remain unchanged after failed add attempt",
                     source.length, result.size());

        // Verify that calling listOf with an empty array returns an empty (but still immutable) list
        String[] empty = new String[0];
        List<String> emptyResult = CollectionUtilities.listOf(empty);
        assertNotNull("Empty result list should not be null", emptyResult);
        assertTrue("Empty result list should be empty", emptyResult.isEmpty());

        // The empty list should also be immutable
        assertThrows("Adding to an empty result list should throw UnsupportedOperationException",
                     UnsupportedOperationException.class,
                     () -> emptyResult.add("any"));
    }
}
