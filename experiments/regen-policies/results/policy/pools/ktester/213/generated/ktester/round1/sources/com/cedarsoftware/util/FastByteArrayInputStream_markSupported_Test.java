package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_markSupported_Test {

    /**
     * Stream instance used by the tests.
     */
    private FastByteArrayInputStream stream;

    /**
     * Runs before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Initialise the stream with a non‑empty buffer so that the
        // instance is in a realistic state (reading, skipping, etc.).
        byte[] data = { 1, 2, 3, 4, 5 };
        stream = new FastByteArrayInputStream(data);
    }

    /**
     * Runs after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly necessary but
        // makes the intent clear and mirrors typical cleanup patterns.
        stream = null;
    }

    /**
     * Verifies that {@code markSupported()} always returns {@code true}.
     */
    @Test
    void testMarkSupportedReturnsTrue() {
        assertTrue(stream.markSupported(), "FastByteArrayInputStream should report that mark is supported");
    }

    /**
     * Ensures that the result of {@code markSupported()} does not change
     * after normal stream operations such as {@code read()} and {@code skip()}.
     */
    @Test
    void testMarkSupportedRemainsTrueAfterOperations() {
        // Perform a few reads and a skip to change internal state.
        assertEquals(1, stream.read(), "First byte should be 1");
        assertEquals(2, stream.read(), "Second byte should be 2");
        // skip the third byte (value 3)
        stream.skip(1);
        // The contract of {@code markSupported()} is independent of state.
        assertTrue(stream.markSupported(), "markSupported() must remain true after read/skip operations");
    }

    /**
     * Repeated invocation test – calling {@code markSupported()} many times
     * should always yield {@code true}. This gives extra confidence that the
     * method does not have hidden side‑effects.
     */
    @RepeatedTest(5)
    void testMarkSupportedRepeatedCalls() {
        assertTrue(stream.markSupported(), "Repeated calls to markSupported() must consistently return true");
    }
}
