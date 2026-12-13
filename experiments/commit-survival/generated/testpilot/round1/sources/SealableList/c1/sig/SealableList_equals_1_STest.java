package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@code equals(Object)} implementation of {@link SealableList}.
 */
public class SealableList_equals_1_STest {

    @Test
    public void testEquals() {
        // Create two SealableList instances with identical contents
        SealableList<Integer> listA = new SealableList<>(Arrays.asList(1, 2, 3));
        SealableList<Integer> listB = new SealableList<>(Arrays.asList(1, 2, 3));

        // Reflexivity
        assertTrue("A list should be equal to itself", listA.equals(listA));

        // Symmetry and content equality
        assertTrue("Two lists with the same elements should be equal (A vs B)", listA.equals(listB));
        assertTrue("Two lists with the same elements should be equal (B vs A)", listB.equals(listA));

        // Different type – should not be equal
        List<Integer> plainList = Arrays.asList(1, 2, 3);
        assertFalse("SealableList should not be equal to a plain List", listA.equals(plainList));

        // Null comparison – should not be equal
        assertFalse("SealableList should not be equal to null", listA.equals(null));

        // Different contents – should not be equal
        SealableList<Integer> listC = new SealableList<>(Arrays.asList(3, 2, 1));
        assertFalse("Lists with different ordering should not be equal", listA.equals(listC));

        // After sealing both lists, equality should still hold if contents are identical
        listA.seal();
        listB.seal();
        assertTrue("Sealed lists with identical contents should remain equal", listA.equals(listB));

        // Sealed list vs non‑sealed list with same contents – still equal (seal status is not part of equality)
        SealableList<Integer> listD = new SealableList<>(Arrays.asList(1, 2, 3));
        assertTrue("Sealed and non‑sealed lists with same contents should be equal", listA.equals(listD));
    }
}
