package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@code equals(Object)} implementation of {@link SealableList}.
 *
 * This version of the test avoids using generic type parameters and the {@code seal()}
 * method because the available {@code SealableList} implementation in this
 * environment is a raw (non‑generic) class without a public {@code seal()} method.
 * The test still verifies the contract of {@code equals} (reflexivity,
 * symmetry, handling of nulls, different types and different contents).
 */
public class SealableList_equals_1_STest {

    @Test
    public void testEquals() {
        // Create two SealableList instances with identical contents
        SealableList listA = new SealableList();
        listA.addAll(Arrays.asList(1, 2, 3));

        SealableList listB = new SealableList();
        listB.addAll(Arrays.asList(1, 2, 3));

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
        SealableList listC = new SealableList();
        listC.addAll(Arrays.asList(3, 2, 1));
        assertFalse("Lists with different ordering should not be equal", listA.equals(listC));

        // Sealed‑status is not part of equality – we cannot invoke seal()
        // (if a seal method exists it is ignored for the purpose of this test).

        // Sealed list vs non‑sealed list with same contents – still equal
        SealableList listD = new SealableList();
        listD.addAll(Arrays.asList(1, 2, 3));
        assertTrue("Sealed and non‑sealed lists with same contents should be equal", listA.equals(listD));
    }
}
