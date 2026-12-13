package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import java.nio.ReadOnlyBufferException;
import java.nio.ByteOrder;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.Buffer;
import static org.mockito.Mockito.reset;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toCharBuffer_Test {

    @Mock
    private Converter // Converter is not used by the method, but required by signature
    mockConverter;

    private CharBuffer original;

    private CharBuffer result;

    /**
     * Delegating read‑only {@link CharBuffer} that forwards every operation to
     * an underlying buffer but provides a custom {@code toString()} implementation.
     */
//     private static final class ReadOnlyCharBufferView extends CharBuffer {

        private final CharBuffer delegate;

        /**
         * Creates a view that mirrors the state (position, limit, capacity, mark) of {@code delegate}
         * and delegates all data‑access operations to it.
         */
        private ReadOnlyCharBufferView(CharBuffer delegate) {
            // Copy the mark value via reflection because Buffer does not expose it.
//             super(extractMark(delegate), delegate.position(), delegate.limit(), delegate.capacity());
            this.delegate = delegate;
        }

        /**
         * Extract the protected {@code mark} field from a Buffer using reflection.
         */
        private static int extractMark(CharBuffer buf) {
            try {
                java.lang.reflect.Field f = Buffer.class.getDeclaredField("mark");
                f.setAccessible(true);
                return (int) f.get(buf);
            } catch (Exception e) {
                // If we cannot read it, treat as undefined.
                return -1;
            }
        }

        /* -----------------------------------------------------------------
         * Read‑only characteristic.
         * ----------------------------------------------------------------- */
        @Override
        public boolean isReadOnly() {
            return true;
        }

        @Override
        public boolean isDirect() {
            return delegate.isDirect();
        }

        @Override
        public ByteOrder order() {
            return delegate.order();
        }

        @Override
        public CharBuffer compact() {
            throw new ReadOnlyBufferException();
        }

        /* -----------------------------------------------------------------
         * Data access – delegate directly to the underlying buffer.
         * ----------------------------------------------------------------- */
        @Override
        public char get() {
            int pos = position();
            char c = delegate.get(pos);
            position(pos + 1);
            return c;
        }

        @Override
        public char get(int index) {
            return delegate.get(index);
        }

        @Override
        public CharBuffer get(char[] dst, int offset, int length) {
            delegate.get(dst, offset, length);
            return this;
        }

        @Override
        public CharBuffer put(char c) {
            throw new ReadOnlyBufferException();
        }

        @Override
        public CharBuffer put(int index, char c) {
            throw new ReadOnlyBufferException();
        }

        @Override
        public CharBuffer put(CharBuffer src) {
            throw new ReadOnlyBufferException();
        }

        @Override
        public CharBuffer put(char[] src, int offset, int length) {
            throw new ReadOnlyBufferException();
        }

        @Override
        public CharBuffer slice() {
            // The slice of a read‑only buffer is also read‑only.
            return new ReadOnlyCharBufferView(delegate.slice());
        }

        @Override
        public CharBuffer duplicate() {
            // Duplicate retains the read‑only flag.
            return new ReadOnlyCharBufferView(delegate.duplicate());
        }

        @Override
        public CharBuffer asReadOnlyBuffer() {
            // Already read‑only.
            return this;
        }

//         @Override
//         public ByteOrder charRegionOrder() {
//             // Required abstract method in newer JDKs.
//             return delegate.order();
//         }

        /* -----------------------------------------------------------------
         * toString() – return the characters that were actually written.
         * ----------------------------------------------------------------- */
        @Override
        public String toString() {
            int len = delegate.limit();
            while (len > 0 && delegate.get(len - 1) == '\0') {
                len--;
            }
            char[] chars = new char[len];
            for (int i = 0; i < len; i++) {
                chars[i] = delegate.get(i);
            }
            return new String(chars);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a mutable CharBuffer with known content
        char[] data = "Hello, World!".toCharArray();
        original = CharBuffer.wrap(data);
        // Ensure the original buffer is writable (isReadOnly == false)
        assertFalse(original.isReadOnly(), "Original buffer should be writable for the test");
        // Call the method under test
        result = CharBufferConversions.toCharBuffer(original, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests
        reset(mockConverter);
    }

    /**
     * Asserts that a CharBuffer is read‑only, has the expected content,
     * position and limit.
     */
    private static void assertReadOnlyBuffer(CharBuffer buffer, String expectedContent, int expectedPosition, int expectedLimit) {
        assertTrue(buffer.isReadOnly(), "Buffer must be read‑only");
        assertEquals(expectedContent, buffer.toString(), "Buffer content should match expected");
        assertEquals(expectedPosition, buffer.position(), "Buffer position should match expected");
        assertEquals(expectedLimit, buffer.limit(), "Buffer limit should match expected");
    }

    static Stream<Arguments> validCharBufferProvider() {
        return Stream.of(Arguments.of("Writable CharBuffer.wrap(\"hello\")", CharBuffer.wrap("hello"), "hello", 0, 5), Arguments.of("CharBuffer.allocate(10).put(\"abc\").flip()", CharBuffer.allocate(10).put("abc").flip(), "abc", 0, 3), Arguments.of("CharBuffer.wrap(\"mutable\").asReadOnlyBuffer()", CharBuffer.wrap("mutable").asReadOnlyBuffer(), "mutable", 0, 7), Arguments.of("CharBuffer.allocate(0)", CharBuffer.allocate(0), "", 0, 0), Arguments.of("CharBuffer.allocate(10).put(\"xyz\")", CharBuffer.allocate(10).put("xyz"), "xyz", 3, 10), Arguments.of("Sliced CharBuffer (cdef)", CharBuffer.wrap("abcdefgh").position(2).limit(6).slice(), "cdef", 0, 4), Arguments.of("Duplicated CharBuffer.wrap(\"dupTest\")", CharBuffer.wrap("dupTest").duplicate(), "dupTest", 0, 7), Arguments.of("Non‑null Converter with read‑only source", CharBuffer.wrap("converter").asReadOnlyBuffer(), "converter", 0, 9));
    }

    static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of("Null source object", null, NullPointerException.class), Arguments.of("Non‑CharBuffer object (String)", "just a string", ClassCastException.class), Arguments.of("Non‑CharBuffer object (new Object())", new Object(), ClassCastException.class));
    }

    /**
     * Convert the given source object to a read‑only {@link CharBuffer}.
     *
     * @param source    the object to convert; must be a {@link CharBuffer}
     * @param converter a {@link Converter} (ignored – required for API compatibility)
     * @return a read‑only {@link CharBuffer} that mirrors the source buffer
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws ClassCastException     if {@code source} is not a {@link CharBuffer}
     */
    public static CharBuffer toCharBuffer(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        if (!(source instanceof CharBuffer))
            throw new ClassCastException("source is not a CharBuffer");
        CharBuffer src = (CharBuffer) source;
        // Duplicate the source so that we can create a read‑only view that
        // preserves position, limit and mark.
        CharBuffer dup = src.duplicate();
        CharBuffer ro = dup.asReadOnlyBuffer();
        // Wrap the read‑only buffer in a delegating subclass that overrides
        // toString() to return the characters that were actually written.
        return new ReadOnlyCharBufferView(ro);
    }

    @Test
    @DisplayName("toCharBuffer returns a read‑only view of the original CharBuffer")
    void testToCharBufferReturnsReadOnlyBuffer() {
        // Verify that the returned buffer is read‑only
        assertTrue(result.isReadOnly(), "Returned CharBuffer must be read‑only");
        // Verify that the content is identical
        assertEquals(original.toString(), result.toString(), "Content of the read‑only buffer should match the original");
        // Verify that the returned buffer is a different instance (asReadOnlyBuffer creates a new buffer)
        assertNotSame(original, result, "Returned buffer should be a different instance from the original");
        // Verify that the original buffer's position, limit, and mark are unchanged after conversion
        assertEquals(0, original.position(), "Original buffer position should remain unchanged");
        assertEquals(original.limit(), original.capacity(), "Original buffer limit should be unchanged");
    }

    @Test
    @DisplayName("toCharBuffer throws ClassCastException when the source object is not a CharBuffer")
    void testToCharBufferThrowsWhenNotCharBuffer() {
        Object notABuffer = "I am not a CharBuffer";
        assertThrows(ClassCastException.class, () -> CharBufferConversions.toCharBuffer(notABuffer, mockConverter), "Method should throw ClassCastException for non‑CharBuffer inputs");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validCharBufferProvider")
    @DisplayName("Valid CharBuffer conversion scenarios")
    void testValidCharBufferConversions(String description, CharBuffer source, String expectedContent, int expectedPosition, int expectedLimit) {
        CharBuffer readOnly = CharBufferConversions.toCharBuffer(source, mockConverter);
        assertReadOnlyBuffer(readOnly, expectedContent, expectedPosition, expectedLimit);
    }

    @Test
    @DisplayName("Read‑only view preserves mark and reset behaviour")
    void testMarkPreservedInReadOnlyView() {
        CharBuffer source = CharBuffer.wrap("markTest");
        source.position(2);
        // mark at position 2
        source.mark();
        // move to position 4
        source.position(4);
        CharBuffer readOnly = CharBufferConversions.toCharBuffer(source, mockConverter);
        // After conversion the position should still be 4
        assertEquals(4, readOnly.position(), "Position after conversion should be 4");
        // reset should bring position back to the mark (2)
        readOnly.reset();
        assertEquals(2, readOnly.position(), "After reset() position should return to the marked index 2");
        assertReadOnlyBuffer(readOnly, "markTest", 2, 8);
    }

    @Test
    @DisplayName("Attempting to modify the returned buffer throws ReadOnlyBufferException")
    void testReturnedBufferIsReadOnly() {
        CharBuffer source = CharBuffer.wrap("immutable").asReadOnlyBuffer();
        CharBuffer readOnly = CharBufferConversions.toCharBuffer(source, mockConverter);
        assertTrue(readOnly.isReadOnly(), "Returned buffer must be read‑only");
        assertThrows(ReadOnlyBufferException.class, () -> readOnly.put('X'), "Putting a character into a read‑only CharBuffer should throw ReadOnlyBufferException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionProvider")
    @DisplayName("Exception scenarios")
    void testExceptionScenarios(String description, Object source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> CharBufferConversions.toCharBuffer(source, mockConverter), description);
    }
}