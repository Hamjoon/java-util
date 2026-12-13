// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;

// com.cedarsoftware.util.CollectionUtilities
// public static boolean isEmpty(Collection<?> col)
import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.Collections;
import java.util.ArrayList;
import java.util.HashSet;

public class CollectionUtilities_isEmpty_1_STest {

    @Test
    public void testIsEmpty() {
        // Null collection should be considered empty
        assertTrue("null should be empty", CollectionUtilities.isEmpty(null));

        // Empty collection should be considered empty
        Collection<String> empty = Collections.emptyList();
        assertTrue("empty collection should be empty", CollectionUtilities.isEmpty(empty));

        // Non‑empty List should not be empty
        Collection<Integer> list = new ArrayList<>();
        list.add(42);
        assertFalse("non‑empty list should not be empty", CollectionUtilities.isEmpty(list));

        // Non‑empty Set should not be empty
        Collection<Double> set = new HashSet<>();
        set.add(3.14);
        assertFalse("non‑empty set should not be empty", CollectionUtilities.isEmpty(set));
    }
}
