package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Two empty ConcurrentLists must have the same hash code
        ConcurrentList<String> empty1 = new ConcurrentList<>();
        ConcurrentList<String> empty2 = new ConcurrentList<>();
        assertEquals("Empty lists should have identical hash codes", empty1.hashCode(), empty2.hashCode());

        // Lists with identical elements in the same order must have identical hash codes
        ConcurrentList<String> listA = new ConcurrentList<>();
        ConcurrentList<String> listB = new ConcurrentList<>();
        listA.add("alpha");
        listA.add("beta");
        listB.add("alpha");
        listB.add("beta");
        assertEquals("Lists with same elements/order should have identical hash codes", listA.hashCode(), listB.hashCode());

        // Changing the order of elements must change the hash code
        ConcurrentList<String> listC = new ConcurrentList<>();
        listC.add("beta");
        listC.add("alpha");
        assertNotEquals("Lists with same elements in different order must have different hash codes", listA.hashCode(), listC.hashCode());

        // Adding an element must change the hash code
        int hashBefore = listA.hashCode();
        listA.add("gamma");
        int hashAfter = listA.hashCode();
        assertNotEquals("Hash code must change after list mutation", hashBefore, hashAfter);

        // Null elements are allowed and affect the hash code in a predictable way
        ConcurrentList<String> listWithNull = new ConcurrentList<>();
        listWithNull.add(null);
        listWithNull.add("delta");
        // Compute expected hash code using List contract: sum of (elementHash ^ 31)
        int expected = 1;
        expected = 31 * expected + (listWithNull.get(0) == null ? 0 : listWithNull.get(0).hashCode());
        expected = 31 * expected + (listWithNull.get(1) == null ? 0 : listWithNull.get(1).hashCode());
        assertEquals("Hash code should match List contract even with null elements", expected, listWithNull.hashCode());
    }
}
