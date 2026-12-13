package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link CollectionUtilities#isSynchronized(Class)}.
 */
public class CollectionUtilities_isSynchronized_7_SBDTest {

    @Test
    public void testIsSynchronized() {
        // ----- true: a class produced by Collections.synchronized* wrappers -----
        List<Integer> syncList = Collections.synchronizedList(new ArrayList<>());
        Class<?> syncClass = syncList.getClass();
        assertTrue("The synchronized list class should be reported as synchronized",
                CollectionUtilities.isSynchronized(syncClass));

        // ----- false: a regular collection class -----
        assertFalse("ArrayList.class should not be reported as synchronized",
                CollectionUtilities.isSynchronized(ArrayList.class));

        // ----- null argument should throw NullPointerException -----
        try {
            CollectionUtilities.isSynchronized(null);
            fail("Expected NullPointerException when targetType is null");
        } catch (NullPointerException e) {
            // Verify that the exception message mentions the parameter name
            assertThat(e.getMessage(), Matchers.containsString("targetType"));
        }
    }
}
