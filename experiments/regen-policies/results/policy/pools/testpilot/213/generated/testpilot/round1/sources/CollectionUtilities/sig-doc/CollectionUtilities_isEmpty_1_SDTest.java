package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;

public class CollectionUtilities_isEmpty_1_SDTest {

    @Test
    public void testIsEmpty() {
        // Null collection should be considered empty
        assertTrue(CollectionUtilities.isEmpty(null));

        // Empty collections of different types should be considered empty
        List<String> emptyList = Collections.emptyList();
        Set<Integer> emptySet = Collections.emptySet();
        assertTrue(CollectionUtilities.isEmpty(emptyList));
        assertTrue(CollectionUtilities.isEmpty(emptySet));

        // Non‑empty collections should not be considered empty
        List<String> list = new ArrayList<>();
        list.add("element");
        Set<Integer> set = new HashSet<>();
        set.add(42);
        assertFalse(CollectionUtilities.isEmpty(list));
        assertFalse(CollectionUtilities.isEmpty(set));
    }
}
