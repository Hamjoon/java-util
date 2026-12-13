package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilities_isEmpty_1_SDTest {

    @Test
    public void testIsEmpty() {
        // null is considered empty
        assertTrue(CollectionUtilities.isEmpty(null));

        // standard empty collections
        assertTrue(CollectionUtilities.isEmpty(Collections.emptyList()));
        assertTrue(CollectionUtilities.isEmpty(Collections.emptySet()));
        assertTrue(CollectionUtilities.isEmpty(new ArrayList<>()));
        assertTrue(CollectionUtilities.isEmpty(new HashSet<>()));

        // non‑empty collections
        List<String> list = new ArrayList<>();
        list.add("item");
        assertFalse(CollectionUtilities.isEmpty(list));

        Set<Integer> set = new HashSet<>();
        set.add(42);
        assertFalse(CollectionUtilities.isEmpty(set));

        // wrapped collection (still respects underlying content)
        Collection<String> wrapped = CollectionsWrappers.unmodifiableCollection(list);
        assertFalse(CollectionUtilities.isEmpty(wrapped));

        // clear underlying collection – wrapper should now be empty
        list.clear();
        assertTrue(CollectionUtilities.isEmpty(wrapped));
    }
}
