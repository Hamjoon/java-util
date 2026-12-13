package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class CollectionUtilities_isUnmodifiable_6_SDTest {

    @Test
    public void testIsUnmodifiable() {
        // ----- Positive cases: unmodifiable collection classes -----
        List<Integer> modifiable = new ArrayList<>();
        List<Integer> unmodifiable = Collections.unmodifiableList(modifiable);
        Class<?> unmodifiableClass = unmodifiable.getClass();

        // The method should recognise the unmodifiable wrapper class
        assertTrue("Expected unmodifiable list class to be recognised",
                CollectionUtilities.isUnmodifiable(unmodifiableClass));

        // ----- Negative case: a regular mutable collection class -----
        assertFalse("Expected mutable ArrayList class to be recognised as modifiable",
                CollectionUtilities.isUnmodifiable(ArrayList.class));

        // ----- Null handling: should throw NullPointerException -----
        try {
            CollectionUtilities.isUnmodifiable(null);
            fail("Expected NullPointerException when targetType is null");
        } catch (NullPointerException e) {
            // Expected exception – optionally verify the message is non‑null
            assertNotNull("Exception message should not be null", e.getMessage());
        }
    }
}
