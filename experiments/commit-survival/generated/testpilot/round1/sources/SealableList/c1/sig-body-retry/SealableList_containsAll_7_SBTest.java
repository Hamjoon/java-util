package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableList_containsAll_7_SBTest {

    @Test
    public void testContainsAll() {
        // Arrange: create a SealableList with known elements
        SealableList<Integer> list = new SealableList<Integer>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Act & Assert: subset collection should be reported as contained
        Collection<Integer> subset = Arrays.asList(1, 2);
        assertTrue("List should contain all elements of the subset", list.containsAll(subset));

        // Act & Assert: collection with an element not present should return false
        Collection<Integer> notPresent = Collections.singleton(4);
        assertFalse("List should not contain element 4", list.containsAll(notPresent));

        // Act & Assert: empty collection is always considered contained
        Collection<Integer> empty = Collections.emptyList();
        assertTrue("List should contain all elements of an empty collection", list.containsAll(empty));

        // Act & Assert: collection identical to the list should return true
        Collection<Integer> identical = Arrays.asList(1, 2, 3);
        assertTrue("List should contain all elements of an identical collection", list.containsAll(identical));

        // Act & Assert: collection containing null (when list has no null) should return false
        Collection<Integer> withNull = Arrays.asList(1, null);
        assertFalse("List should not contain null element", list.containsAll(withNull));
    }
}
