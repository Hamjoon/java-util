package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CollectionUtilities_hasContent_2_SBTest {

    @Test
    public void testHasContent() {
        // Case 1: null collection should return false
        assertFalse("null collection should have no content", CollectionUtilities.hasContent(null));

        // Case 2: empty collection should return false
        List<String> emptyList = Collections.emptyList();
        assertFalse("empty collection should have no content", CollectionUtilities.hasContent(emptyList));

        // Case 3: collection with a non‑null element should return true
        List<Integer> numbers = new ArrayList<>();
        numbers.add(42);
        assertTrue("non‑empty collection should have content", CollectionUtilities.hasContent(numbers));

        // Case 4: collection containing only null elements is still non‑empty
        List<Object> nulls = new ArrayList<>();
        nulls.add(null);
        assertTrue("collection with null element is non‑empty and should have content", CollectionUtilities.hasContent(nulls));
    }
}
