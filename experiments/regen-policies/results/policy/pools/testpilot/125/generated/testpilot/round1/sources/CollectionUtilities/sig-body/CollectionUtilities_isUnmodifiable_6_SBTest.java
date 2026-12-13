package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Tests for {@link CollectionUtilities#isUnmodifiable(Class)}.
 */
public class CollectionUtilities_isUnmodifiable_6_SBTest {

    @Test
    public void testIsUnmodifiable() {
        // ----- true: a class that represents an unmodifiable collection -----
        Class<?> unmodifiableListClass = Collections.unmodifiableList(new ArrayList<>()).getClass();
        assertTrue("The unmodifiable list class should be recognised as unmodifiable",
                CollectionUtilities.isUnmodifiable(unmodifiableListClass));

        // ----- false: a regular mutable collection class -----
        assertFalse("ArrayList.class should not be recognised as unmodifiable",
                CollectionUtilities.isUnmodifiable(ArrayList.class));

        // ----- null argument should throw NullPointerException -----
        try {
            CollectionUtilities.isUnmodifiable(null);
            fail("Calling isUnmodifiable(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
