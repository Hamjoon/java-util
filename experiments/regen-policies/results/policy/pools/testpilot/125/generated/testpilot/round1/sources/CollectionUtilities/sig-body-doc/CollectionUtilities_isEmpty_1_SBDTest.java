package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CollectionUtilities_isEmpty_1_SBDTest {

    @Test
    public void testIsEmpty() {
        // null collection should be considered empty
        assertTrue("null collection must be reported as empty", CollectionUtilities.isEmpty(null));

        // an explicitly empty collection should be reported as empty
        List<String> emptyList = Collections.emptyList();
        assertTrue("empty collection must be reported as empty", CollectionUtilities.isEmpty(emptyList));

        // a mutable empty collection should also be reported as empty
        List<Integer> mutableEmpty = new ArrayList<>();
        assertTrue("mutable empty collection must be reported as empty", CollectionUtilities.isEmpty(mutableEmpty));

        // a non‑empty collection must be reported as not empty
        List<String> nonEmpty = new ArrayList<>();
        nonEmpty.add("element");
        assertFalse("non‑empty collection must be reported as not empty", CollectionUtilities.isEmpty(nonEmpty));
    }
}
