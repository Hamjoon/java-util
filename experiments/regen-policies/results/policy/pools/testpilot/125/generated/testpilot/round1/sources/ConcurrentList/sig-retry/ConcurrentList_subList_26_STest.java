package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#subList(int, int)}.
 * <p>
 * The current implementation of {@code ConcurrentList} does not support {@code subList}
 * and throws {@link UnsupportedOperationException}. This test verifies that behaviour.
 * </p>
 */
public class ConcurrentList_subList_26_STest {

    @Test
    public void testSubListThrowsUnsupportedOperationException() {
        // Build a list with known contents.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        for (int i = 0; i < 10; i++) {
            list.add(i);
        }

        // Normal sub‑list extraction should fail.
        assertThrows("subList should throw UnsupportedOperationException",
                UnsupportedOperationException.class,
                () -> list.subList(3, 7));

        // Empty sub‑list (fromIndex == toIndex) should also fail.
        assertThrows("subList with equal bounds should throw UnsupportedOperationException",
                UnsupportedOperationException.class,
                () -> list.subList(2, 2));

        // Negative fromIndex should fail (the same exception type is expected).
        assertThrows("subList with negative fromIndex should throw UnsupportedOperationException",
                UnsupportedOperationException.class,
                () -> list.subList(-1, 5));

        // toIndex beyond size should fail.
        assertThrows("subList with toIndex beyond size should throw UnsupportedOperationException",
                UnsupportedOperationException.class,
                () -> list.subList(0, 20));
    }

    /**
     * Helper method for JUnit 4 compatibility with {@code assertThrows}.
     * JUnit 4.13 introduced {@code assertThrows}, but older versions may not have it.
     * This method simply forwards to JUnit's implementation.
     */
    private static <T extends Throwable> void assertThrows(String message,
                                                            Class<T> expectedType,
                                                            Runnable executable) {
        try {
            executable.run();
            fail(message + " – expected exception: " + expectedType.getName());
        } catch (Throwable actual) {
            if (!expectedType.isInstance(actual)) {
                String err = String.format("%s – expected %s but got %s",
                        message, expectedType.getName(), actual.getClass().getName());
                fail(err);
            }
            // expected exception was thrown – test passes
        }
    }
}
