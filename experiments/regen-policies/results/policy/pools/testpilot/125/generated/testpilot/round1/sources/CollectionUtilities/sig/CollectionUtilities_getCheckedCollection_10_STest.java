package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collection;

/**
 * Tests for {@link CollectionUtilities#getCheckedCollection(Collection, Class)}.
 */
public class CollectionUtilities_getCheckedCollection_10_STest {

    @Test
    public void testGetCheckedCollection() {
        // Prepare a mutable collection of Strings
        Collection<String> original = new ArrayList<>();
        original.add("alpha");
        original.add("beta");

        // Obtain a checked view that should only accept Strings
        Collection<String> checked = CollectionUtilities.getCheckedCollection(original, String.class);

        // The checked collection must contain the original elements
        assertThat(checked, containsInAnyOrder("alpha", "beta"));

        // Adding a correct type succeeds
        checked.add("gamma");
        assertTrue(checked.contains("gamma"));
        assertTrue(original.contains("gamma")); // changes reflect back to the original collection

        // Adding a wrong type must throw ClassCastException
        try {
            // The raw type is needed to bypass compile‑time generics checking
            @SuppressWarnings("unchecked")
            Collection rawChecked = (Collection) checked;
            rawChecked.add(123); // Integer is not a String
            fail("Expected ClassCastException when adding an element of the wrong type");
        } catch (ClassCastException expected) {
            // expected exception
        }

        // Removing via the checked view also removes from the original collection
        checked.remove("alpha");
        assertFalse(original.contains("alpha"));
        assertFalse(checked.contains("alpha"));
    }
}
