package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toCharBuffer_Test {

    /**
     * Mocked Converter – not used by the method but required for the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple {@link Converter} implementation used to verify that a
     * non‑null converter does not affect the behaviour.
     * The real {@code Converter} class has no required methods for
     * this test, so an empty subclass is sufficient.
     */
//     private static class DummyConverter extends Converter {
        // No behaviour needed for the current tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid interference.
        reset(mockConverter);
    }

    /**
     * Provides valid {@code from} objects (char arrays) together with
     * a converter (null or a dummy instance).  The expected buffer
     * characteristics are derived from the source array length.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> validInputProvider() {
        return Stream.of(// non‑empty array, null converter
        arguments(new char[] { 'a', 'b', 'c' }, null), // empty array, null converter
        arguments(new char[0], null), // single‑character array, null converter
        arguments(new char[] { 'x' }, null));
    }

    /**
     * Supplies objects that are not {@code char[]} to provoke a
     * {@link ClassCastException}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> invalidTypeProvider() {
        return Stream.of(arguments(new int[] { 1, 2, 3 }), arguments("string"), arguments(new Object()));
    }

    @Test
    @DisplayName("toCharBuffer wraps a non‑empty char[] correctly")
    void testToCharBufferWrapsCharArray() {
        char[] source = { 'a', 'b', 'c' };
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, mockConverter);
        assertNotNull(buffer, "Returned CharBuffer should not be null");
        assertEquals(source.length, buffer.remaining(), "Buffer should contain all characters");
        assertSame(source, buffer.array(), "Underlying array should be the original char[]");
        assertArrayEquals(source, buffer.array(), "Buffer contents must match source array");
    }

    @Test
    @DisplayName("toCharBuffer wraps an empty char[] without error")
    void testToCharBufferWrapsEmptyArray() {
        char[] empty = new char[0];
        CharBuffer buffer = CharArrayConversions.toCharBuffer(empty, mockConverter);
        assertNotNull(buffer);
        assertEquals(0, buffer.remaining());
        assertSame(empty, buffer.array());
    }

    @Test
    @DisplayName("toCharBuffer throws ClassCastException when source is not a char[]")
    void testToCharBufferInvalidSourceType() {
        Object notACharArray = new byte[] { 1, 2, 3 };
        assertThrows(ClassCastException.class, () -> CharArrayConversions.toCharBuffer(notACharArray, mockConverter), "Method should throw ClassCastException for non‑char[] input");
    }

    @Test
    @DisplayName("toCharBuffer throws NullPointerException when source is null")
    void testToCharBufferNullSource() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toCharBuffer(null, null), "Method should throw NPE when the source object is null");
    }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("validInputProvider")
    @DisplayName("toCharBuffer wraps valid char[] inputs correctly")
    void testToCharBufferValidInputs(char[] source, Converter converter) {
        // Act
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, converter);
        // Assert basic non‑null contract
        assertNotNull(buffer, "Returned CharBuffer should never be null");
        // Verify buffer state matches the source array
        assertEquals(0, buffer.position(), "Buffer position must start at 0");
        assertEquals(source.length, buffer.limit(), "Buffer limit should equal the source array length");
        assertEquals(source.length, buffer.remaining(), "Remaining characters should equal the source array length");
        // The underlying array must be the exact same instance (wrap does not copy)
        assertSame(source, buffer.array(), "Underlying char[] should be the original array passed to the method");
        assertArrayEquals(source, buffer.array(), "Buffer contents must match the source array");
    }
}