package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.ArrayList;
import java.util.HashSet;

/**
 * Tests for {@link CollectionUtilities#isUnmodifiable(Class)}.
 */
public class CollectionUtilities_isUnmodifiable_6_SBDTest {

    @Test
    public void testIsUnmodifiable() {
        // ----- true cases: classes produced by Collections.unmodifiable* -----
        Class<?> unmodListClass = Collections.unmodifiableList(new ArrayList<>()).getClass();
        assertTrue("Unmodifiable list class should be recognised",
                CollectionUtilities.isUnmodifiable(unmodListClass));

        Class<?> unmodSetClass = Collections.unmodifiableSet(new HashSet<>()).getClass();
        assertTrue("Unmodifiable set class should be recognised",
                CollectionUtilities.isUnmodifiable(unmodSetClass));

        // ----- false case: a regular mutable collection class -----
        assertFalse("Mutable collection class should NOT be recognised as unmodifiable",
                CollectionUtilities.isUnmodifiable(ArrayList.class));

        // ----- null handling: should throw NullPointerException -----
        try {
            CollectionUtilities.isUnmodifiable(null);
            fail("Expected NullPointerException when targetType is null");
        } catch (NullPointerException e) {
            // Verify that the exception message mentions the parameter name
            assertThat(e.getMessage(), Matchers.containsString("targetType"));
        }
    }
}
