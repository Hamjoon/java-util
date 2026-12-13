package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.*;

public class CollectionUtilities_isEmpty_1_SBTest {

    @Test
    public void testIsEmpty() {
        // null collection should be considered empty
        Collection<?> nullCol = null;
        assertTrue("null collection should be empty", CollectionUtilities.isEmpty(nullCol));

        // empty collection
        Collection<String> empty = new ArrayList<>();
        assertTrue("empty collection should be empty", CollectionUtilities.isEmpty(empty));

        // non‑empty collection
        Collection<Integer> numbers = new ArrayList<>(Arrays.asList(1, 2, 3));
        assertFalse("non‑empty collection should not be empty", CollectionUtilities.isEmpty(numbers));

        // collection that becomes empty after clear()
        Collection<String> list = new LinkedList<>(Arrays.asList("a"));
        list.clear();
        assertTrue("cleared collection should be empty", CollectionUtilities.isEmpty(list));
    }
}
