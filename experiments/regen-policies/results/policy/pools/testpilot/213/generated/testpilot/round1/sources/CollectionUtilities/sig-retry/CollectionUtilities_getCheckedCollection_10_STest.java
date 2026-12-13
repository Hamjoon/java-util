package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CollectionUtilities_getCheckedCollection_10_STest {

    @Test
    public void testGetCheckedCollection() {
        // Prepare a raw (untyped) collection
        List<Object> raw = new ArrayList<>();
        raw.add(10);               // an Integer already present
        raw.add("string");         // a String – this will be allowed in the raw list

        // Obtain a checked view that only accepts Integer objects
        Collection<Integer> checked = CollectionUtilities.getCheckedCollection(raw, Integer.class);

        // The returned object must be a Collection and not the original list instance
        assertThat(checked, instanceOf(Collection.class));
        assertNotSame("Checked collection should be a wrapper, not the original list", raw, checked);

        // Adding a correct type succeeds and is reflected in the underlying raw list
        checked.add(42);
        assertTrue("Underlying raw list should contain the newly added Integer", raw.contains(42));

        // Adding an incorrect type must throw ClassCastException
        try {
            // Need to bypass generic compile‑time checking
            @SuppressWarnings("unchecked")
            Collection rawChecked = (Collection) checked;
            rawChecked.add("bad"); // attempt to add a String
            fail("Expected ClassCastException when adding an element of the wrong type");
        } catch (ClassCastException expected) {
            // expected path
        }

        // Existing illegal element ("string") remains in the raw list and is also visible through the checked view
        assertTrue("Raw list still contains the original String", raw.contains("string"));
        assertTrue("Checked view should still expose the illegal String element", checked.contains("string"));

        // The checked collection should iterate over all elements present in the underlying list.
        // Since the view does not filter out illegal elements, we verify the runtime type of each element.
        for (Object element : checked) {
            assertNotNull("Iterated element must be non‑null", element);
            // The element must be either an Integer (the allowed type) or the original String.
            assertTrue("Iterated element must be Integer or String",
                    element instanceof Integer || element instanceof String);
        }
    }
}
