package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CollectionUtilities_isUnmodifiable_6_SDTest {

    @Test
    public void testIsUnmodifiable() {
        // 1. A regular mutable collection class should be reported as modifiable.
        assertFalse("ArrayList should not be considered unmodifiable",
                CollectionUtilities.isUnmodifiable(ArrayList.class));

        // 2. An unmodifiable collection wrapper class should be reported as unmodifiable.
        List<Integer> mutable = new ArrayList<>();
        List<Integer> unmodifiable = Collections.unmodifiableList(mutable);
        Class<?> unmodifiableClass = unmodifiable.getClass();

        assertTrue("Collections.unmodifiableList() wrapper class should be considered unmodifiable",
                CollectionUtilities.isUnmodifiable(unmodifiableClass));

        // 3. Passing null must throw a NullPointerException with a clear message.
        try {
            CollectionUtilities.isUnmodifiable(null);
            fail("Expected NullPointerException when targetType is null");
        } catch (NullPointerException e) {
            // Verify that the exception message mentions null (implementation‑specific wording may vary)
            assertThat(e.getMessage(), Matchers.containsString("null"));
        }
    }
}
