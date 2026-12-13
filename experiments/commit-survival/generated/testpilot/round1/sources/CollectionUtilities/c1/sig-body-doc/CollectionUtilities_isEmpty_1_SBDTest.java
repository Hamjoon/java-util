package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Collections;

public class CollectionUtilities_isEmpty_1_SBDTest {

    @Test
    public void testIsEmpty() {
        // Null collection should be considered empty
        assertTrue("null collection should be empty", CollectionUtilities.isEmpty(null));

        // An explicitly empty collection should be considered empty
        Collection<String> empty = Collections.emptyList();
        assertTrue("empty collection should be empty", CollectionUtilities.isEmpty(empty));

        // A non‑empty collection should not be considered empty
        Collection<Integer> nonEmpty = new ArrayList<>();
        nonEmpty.add(42);
        assertFalse("non‑empty collection should not be empty", CollectionUtilities.isEmpty(nonEmpty));
    }
}
