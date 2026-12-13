package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class CollectionUtilities_hasContent_2_SBDUTest {

    @Test
    public void testHasContent() {
        // Null collection should return false
        assertFalse(CollectionUtilities.hasContent(null));

        // Empty collection should return false
        assertFalse(CollectionUtilities.hasContent(Collections.emptyList()));

        // Collection that contains a null element is still considered to have content
        List<Object> listWithNull = new ArrayList<>();
        listWithNull.add(null);
        assertTrue(CollectionUtilities.hasContent(listWithNull));

        // Collection with a non‑null element should return true
        Set<String> set = new HashSet<>(Arrays.asList("element"));
        assertTrue(CollectionUtilities.hasContent(set));
    }
}
