// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#subList(int, int)}.
 * The current implementation of {@code ConcurrentList} does not support sub‑list
 * operations and throws {@link UnsupportedOperationException}. This test verifies
 * that behaviour for a variety of argument combinations.
 */
public class ConcurrentList_subList_26_STest {

    @Test
    public void testSubListIsUnsupported() {
        // Populate the list
        ConcurrentList<Integer> list = new ConcurrentList<>();
        for (int i = 0; i < 10; i++) {
            list.add(i);
        }

        // Normal range – should throw UnsupportedOperationException
        try {
            list.subList(3, 7);
            fail("Expected UnsupportedOperationException for a normal subList request");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Empty range – still unsupported
        try {
            list.subList(5, 5);
            fail("Expected UnsupportedOperationException for an empty subList request");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Negative fromIndex – unsupported (and would also be out of bounds)
        try {
            list.subList(-1, 2);
            fail("Expected UnsupportedOperationException for negative fromIndex");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // toIndex greater than size – unsupported (and would also be out of bounds)
        try {
            list.subList(2, 20);
            fail("Expected UnsupportedOperationException for toIndex > size");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // fromIndex greater than toIndex – unsupported (and would also be illegal)
        try {
            list.subList(8, 5);
            fail("Expected UnsupportedOperationException for fromIndex > toIndex");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
