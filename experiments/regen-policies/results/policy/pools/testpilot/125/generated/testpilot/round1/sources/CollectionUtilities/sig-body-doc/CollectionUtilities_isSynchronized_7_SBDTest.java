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
 * Tests for {@link CollectionUtilities#isSynchronized(Class)}.
 */
public class CollectionUtilities_isSynchronized_7_SBDTest {

    @Test
    public void testIsSynchronized() {
        // ----- Positive cases: synchronized wrappers should be recognised -----
        Class<?> syncListClass = Collections.synchronizedList(new ArrayList<>()).getClass();
        assertTrue("synchronized List wrapper should be recognised",
                CollectionUtilities.isSynchronized(syncListClass));

        Class<?> syncSetClass = Collections.synchronizedSet(new HashSet<>()).getClass();
        assertTrue("synchronized Set wrapper should be recognised",
                CollectionUtilities.isSynchronized(syncSetClass));

        // ----- Negative cases: regular collection classes must not be recognised -----
        assertFalse("plain ArrayList should NOT be recognised as synchronized",
                CollectionUtilities.isSynchronized(ArrayList.class));

        assertFalse("plain HashSet should NOT be recognised as synchronized",
                CollectionUtilities.isSynchronized(HashSet.class));

        // ----- Null handling: method must throw NullPointerException with a clear message -----
        try {
            CollectionUtilities.isSynchronized(null);
            fail("Expected NullPointerException when targetType is null");
        } catch (NullPointerException e) {
            // Verify that the exception message mentions the parameter name
            assertThat(e.getMessage(), Matchers.containsString("targetType"));
        }
    }
}
