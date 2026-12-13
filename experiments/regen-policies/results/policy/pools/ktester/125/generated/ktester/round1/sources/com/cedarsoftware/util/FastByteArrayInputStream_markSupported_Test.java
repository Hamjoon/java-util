package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_markSupported_Test {

    /**
     * The stream instance used in the tests.
     */
    private FastByteArrayInputStream stream;

    /**
     * Sample data for constructing the stream.
     */
    private static final byte[] SAMPLE_DATA = { 10, 20, 30 };

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        stream = new FastByteArrayInputStream(SAMPLE_DATA.clone());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the stream is closed after each test – the implementation
        // allows further reads after close, but closing is good practice.
        try {
            stream.close();
        } catch (Exception ignored) {
            // Ignored – close is not expected to throw for this implementation.
        }
    }

    @Test
    @DisplayName("markSupported() should always return true")
    void testMarkSupportedAlwaysTrue() {
        // given – a newly created stream (handled in @BeforeEach)
        // when
        boolean supported = stream.markSupported();
        // then
        assertTrue(supported, "FastByteArrayInputStream must report that mark is supported");
    }

    @Test
    @DisplayName("markSupported() remains true after reading some bytes")
    void testMarkSupportedAfterRead() {
        // given – advance the read position
        stream.read();
        // when
        boolean supported = stream.markSupported();
        // then
        assertTrue(supported, "markSupported() must stay true after reading");
    }

    @Test
    @DisplayName("markSupported() remains true after calling mark and reset")
    void testMarkSupportedAfterMarkReset() {
        // given – set a mark, read a byte, then reset to the mark
        stream.mark(0);
        stream.read();
        stream.reset();
        // when
        boolean supported = stream.markSupported();
        // then
        assertTrue(supported, "markSupported() must stay true after mark/reset");
    }

    @Test
    @DisplayName("markSupported() remains true after stream is closed")
    void testMarkSupportedAfterClose() throws Exception {
        // given – close the stream
        stream.close();
        // when
        boolean supported = stream.markSupported();
        // then
        assertTrue(supported, "markSupported() must stay true after close");
    }
}
