package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link CollectionUtilities#isEmpty(Collection)}.
 */
public class CollectionUtilities_isEmpty_1_STest {

    @Test
    public void testIsEmpty() {
        // null collection should be considered empty
        Collection<?> nullCol = null;
        assertTrue("null collection should be empty", CollectionUtilities.isEmpty(nullCol));

        // an explicitly empty collection should be empty
        Collection<String> empty = Collections.emptyList();
        assertTrue("empty collection should be empty", CollectionUtilities.isEmpty(empty));

        // a collection with one element should not be empty
        Collection<Integer> oneItem = new ArrayList<>();
        oneItem.add(42);
        assertFalse("non‑empty collection should not be empty", CollectionUtilities.isEmpty(oneItem));

        // a collection that reports empty via isEmpty() but has a non‑zero size (unlikely but possible)
        Collection<Object> weird = new ArrayList<Object>() {
            @Override
            public boolean isEmpty() {
                return true; // force empty
            }

            @Override
            public int size() {
                return 5; // contradictory size
            }
        };
        // The method under test should rely on isEmpty(), so it must return true
        assertTrue("collection whose isEmpty() returns true should be considered empty", CollectionUtilities.isEmpty(weird));
    }
}
