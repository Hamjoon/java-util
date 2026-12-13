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
        // 1. Positive case – a collection wrapped by Collections.synchronizedList(...)
        List<Integer> syncList = Collections.synchronizedList(new ArrayList<>());
        assertTrue("Wrapped list should be reported as synchronized",
                CollectionUtilities.isSynchronized(syncList.getClass()));

        // 2. Negative case – a plain collection class (ArrayList)
        assertFalse("Plain ArrayList should not be reported as synchronized",
                CollectionUtilities.isSynchronized(ArrayList.class));

        // 3. Null handling – method must throw NullPointerException with a clear message
        try {
            CollectionUtilities.isSynchronized(null);
            fail("Expected NullPointerException when targetType is null");
        } catch (NullPointerException e) {
            // Verify that the exception message mentions the parameter name (implementation‑specific)
            assertThat(e.getMessage(), Matchers.containsString("targetType"));
        }
    }
}
