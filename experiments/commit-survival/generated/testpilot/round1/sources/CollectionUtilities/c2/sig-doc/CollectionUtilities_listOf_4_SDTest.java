package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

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

        // Verify that modifications to the returned list do not affect the original array
        result.set(0, "delta");
        assertEquals("Original array element should remain unchanged after list modification",
                     "alpha", source[0]);

        // Verify that the list is mutable (we can add a new element)
        result.add("epsilon");
        assertEquals("List size should increase after adding an element", source.length + 1, result.size());
        assertEquals("Newly added element should be present at the end of the list", "epsilon", result.get(result.size() - 1));

        // Verify that calling listOf with an empty array returns an empty list
        String[] empty = new String[0];
        List<String> emptyResult = CollectionUtilities.listOf(empty);
        assertNotNull("Empty result list should not be null", emptyResult);
        assertTrue("Empty result list should be empty", emptyResult.isEmpty());
    }
}
