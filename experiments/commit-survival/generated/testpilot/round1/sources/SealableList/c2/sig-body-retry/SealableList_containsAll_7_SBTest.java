package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SealableList#containsAll(java.util.Collection)}.
 */
public class SealableList_containsAll_7_SBTest {

    @Test
    public void testContainsAll() {
        // Prepare a SealableList with a known set of elements
        SealableList<Integer> list = new SealableList<Integer>();
        list.addAll(Arrays.asList(1, 2, 3, null));

        // 1. A collection that is fully contained should return true
        List<Integer> subset = Arrays.asList(1, 2);
        assertTrue("List should contain all elements of subset", list.containsAll(subset));

        // 2. A collection that contains an element not present should return false
        List<Integer> superset = Arrays.asList(1, 4);
        assertFalse("List should not contain element 4", list.containsAll(superset));

        // 3. An empty collection is always considered contained
        assertTrue("Empty collection should always be contained", list.containsAll(Collections.emptyList()));

        // 4. A collection containing null should be true because the list contains null
        List<Integer> withNull = Collections.singletonList(null);
        assertTrue("List contains null, so containsAll(null) should be true", list.containsAll(withNull));

        // 5. A collection containing null when the list does not have null should be false
        SealableList<String> stringList = new SealableList<String>();
        stringList.addAll(Arrays.asList("a", "b"));
        List<String> nullOnly = Collections.singletonList(null);
        assertFalse("List without null should not containAll(null)", stringList.containsAll(nullOnly));
    }
}
