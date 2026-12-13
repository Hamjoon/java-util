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
public class CollectionUtilities_isSynchronized_7_SDTest {

    @Test
    public void testIsSynchronized() {
        // 1. A class that represents a synchronized collection should return true.
        List<Integer> syncList = Collections.synchronizedList(new ArrayList<>());
        assertTrue("Synchronized list class should be recognised as synchronized",
                CollectionUtilities.isSynchronized(syncList.getClass()));

        // 2. A regular (non‑synchronized) collection class should return false.
        assertFalse("ArrayList class should NOT be recognised as synchronized",
                CollectionUtilities.isSynchronized(ArrayList.class));

        // 3. Passing null must throw NullPointerException with a clear message.
        try {
            CollectionUtilities.isSynchronized(null);
            fail("Expected NullPointerException when targetType is null");
        } catch (NullPointerException e) {
            // Verify that the exception message mentions the parameter name (implementation‑specific)
            assertThat(e.getMessage(), Matchers.containsString("targetType"));
        }
    }
}
