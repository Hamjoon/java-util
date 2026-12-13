package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.*;

public class CollectionUtilities_isEmpty_1_SBUTest {

    @Test
    public void testIsEmpty() {
        // 1. Null collection should be considered empty.
        assertTrue("null collection should be empty",
                CollectionUtilities.isEmpty(null));

        // 2. An explicitly empty collection should be considered empty.
        Collection<String> empty = new ArrayList<>();
        assertTrue("empty collection should be empty",
                CollectionUtilities.isEmpty(empty));

        // 3. A collection containing elements should not be considered empty.
        Collection<Integer> populated = new ArrayList<>(Arrays.asList(1, 2, 3));
        assertFalse("non‑empty collection should not be empty",
                CollectionUtilities.isEmpty(populated));
    }
}
