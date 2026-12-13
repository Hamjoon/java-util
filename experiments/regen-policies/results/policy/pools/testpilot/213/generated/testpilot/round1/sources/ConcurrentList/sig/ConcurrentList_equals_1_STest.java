package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#equals(Object)}.
 */
public class ConcurrentList_equals_1_STest {

    @Test
    public void testEquals() {
        // --- equal lists with same elements and order ---
        ConcurrentList<String> list1 = new ConcurrentList<>();
        list1.add("alpha");
        list1.add("beta");
        ConcurrentList<String> list2 = new ConcurrentList<>();
        list2.add("alpha");
        list2.add("beta");

        assertTrue("Lists with identical contents should be equal", list1.equals(list2));
        assertTrue("Equality should be symmetric", list2.equals(list1));
        assertTrue("A list must be equal to itself (reflexive)", list1.equals(list1));

        // --- comparison with null and unrelated type ---
        assertFalse("A list must not be equal to null", list1.equals(null));
        assertFalse("A list must not be equal to an object of a different class", list1.equals("not a list"));

        // --- lists with different contents ---
        ConcurrentList<String> listDiffContent = new ConcurrentList<>();
        listDiffContent.add("alpha");
        listDiffContent.add("gamma");
        assertFalse("Lists with different elements should not be equal", list1.equals(listDiffContent));

        // --- lists with different sizes ---
        ConcurrentList<String> listShorter = new ConcurrentList<>();
        listShorter.add("alpha");
        assertFalse("Lists of different sizes should not be equal", list1.equals(listShorter));

        // --- equality with a standard java.util.List implementation ---
        List<String> arrayList = Arrays.asList("alpha", "beta");
        assertTrue("ConcurrentList should be equal to a standard List with same elements", list1.equals(arrayList));
        assertTrue("Standard List should be equal to a ConcurrentList with same elements", arrayList.equals(list1));
    }
}
