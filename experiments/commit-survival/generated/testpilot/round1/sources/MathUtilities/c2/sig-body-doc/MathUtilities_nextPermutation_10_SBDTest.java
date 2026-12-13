package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MathUtilities_nextPermutation_10_SBDTest {

    @Test
    public void testNextPermutation() {
        // ----- Test normal multi‑element list -----
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        // Expected permutations in lexicographic order (starting from the initial state)
        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        // Verify the initial state matches the first expected permutation
        assertEquals(expected.get(0), list);

        // Iterate through the remaining permutations
        for (int i = 1; i < expected.size(); i++) {
            boolean hasNext = MathUtilities.nextPermutation(list);
            assertTrue("Expected another permutation at step " + i, hasNext);
            assertEquals("Permutation mismatch at step " + i, expected.get(i), list);
        }

        // After the last permutation the method should return false and leave the list unchanged
        boolean noMore = MathUtilities.nextPermutation(list);
        assertFalse("No further permutations should be available", noMore);
        assertEquals("List should remain at the final permutation", expected.get(expected.size() - 1), list);

        // ----- Test empty list -----
        List<Integer> empty = new ArrayList<>();
        boolean emptyResult = MathUtilities.nextPermutation(empty);
        assertFalse("Empty list should have no permutations", emptyResult);
        assertTrue("Empty list should stay empty", empty.isEmpty());

        // ----- Test single‑element list -----
        List<String> single = new ArrayList<>(Collections.singletonList("only"));
        boolean singleResult = MathUtilities.nextPermutation(single);
        assertFalse("Single‑element list should have no permutations", singleResult);
        assertEquals("Single‑element list should stay unchanged", Collections.singletonList("only"), single);
    }
}
