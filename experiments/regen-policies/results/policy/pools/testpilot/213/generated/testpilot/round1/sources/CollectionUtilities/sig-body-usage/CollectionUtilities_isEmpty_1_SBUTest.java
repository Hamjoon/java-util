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
        // null collection should be considered empty
        assertTrue("null collection should be considered empty",
                CollectionUtilities.isEmpty(null));

        // empty collection should be considered empty
        Collection<String> emptyList = Collections.emptyList();
        assertTrue("empty collection should be considered empty",
                CollectionUtilities.isEmpty(emptyList));

        // non‑empty collection should not be considered empty
        List<Integer> list = new ArrayList<>();
        list.add(42);
        assertFalse("non‑empty collection should not be considered empty",
                CollectionUtilities.isEmpty(list));

        // wrapper around an empty collection should be considered empty
        Collection<String> emptyWrapper = CollectionsWrappers.wrap(Collections.emptySet());
        assertTrue("wrapped empty collection should be considered empty",
                CollectionUtilities.isEmpty(emptyWrapper));

        // wrapper around a non‑empty collection should not be considered empty
        Collection<Integer> nonEmptyWrapper = CollectionsWrappers.wrap(Arrays.asList(1, 2, 3));
        assertFalse("wrapped non‑empty collection should not be considered empty",
                CollectionUtilities.isEmpty(nonEmptyWrapper));
    }
}
