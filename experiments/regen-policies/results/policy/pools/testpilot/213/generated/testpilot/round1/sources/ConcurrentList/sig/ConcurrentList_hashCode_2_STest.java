// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

/**
 * Tests for {@link ConcurrentList#hashCode()}.
 */
public class ConcurrentList_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Create two independent ConcurrentList instances with identical contents
        ConcurrentList<Integer> listA = new ConcurrentList<>();
        ConcurrentList<Integer> listB = new ConcurrentList<>();

        // Populate both lists with the same sequence of elements
        listA.addAll(Arrays.asList(1, 2, 3, 4, 5));
        listB.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // The hash codes of equal lists must be equal
        int hashA1 = listA.hashCode();
        int hashB1 = listB.hashCode();
        assertEquals("Hash codes of equal lists should match", hashA1, hashB1);

        // Hash code must be stable when the list is not modified
        int hashA2 = listA.hashCode();
        assertEquals("Hash code should be stable across calls when list is unchanged", hashA1, hashA2);

        // Changing the contents must change the hash code
        listA.add(6);
        int hashAAfterChange = listA.hashCode();
        assertNotEquals("Hash code should change after list modification", hashA1, hashAAfterChange);

        // Ensure that a list with different contents does not accidentally share the same hash code
        // (while hash collisions are possible, the probability for this small data set is negligible)
        assertNotEquals("Different lists should normally have different hash codes", hashAAfterChange, hashB1);
    }
}
