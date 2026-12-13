package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.fail;

/**
 * Tests the {@code listIterator(int)} method of {@link ConcurrentList}.
 * The current implementation is expected to throw {@link UnsupportedOperationException}
 * for any index value.
 */
public class ConcurrentList_listIterator_25_SBTest {

    @Test
    public void testListIterator() {
        // Arrange: create an empty ConcurrentList
        ConcurrentList<Integer> list = new ConcurrentList<>();

        // Act & Assert: invoking listIterator should throw UnsupportedOperationException
        try {
            list.listIterator(0);
            fail("Expected UnsupportedOperationException to be thrown by listIterator(int)");
        } catch (UnsupportedOperationException expected) {
            // success – the method correctly signals that it is not implemented
        }
    }
}
