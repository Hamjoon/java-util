package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;
import java.nio.ReadOnlyBufferException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.nio.ByteBuffer;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toCharBuffer_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * A fresh CharBuffer for each test.
     */
    private CharBuffer sourceBuffer;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Use the default options constructor.
//         converter = new Converter(new ConverterOptions());
    }

    @BeforeEach
    void setupBeforeEach() {
        // Allocate a buffer, put some characters and flip it so it is ready for reading.
        sourceBuffer = CharBuffer.allocate(10);
        sourceBuffer.put("abcde");
        // limit = 5, position = 0
        sourceBuffer.flip();
    }

    @AfterEach
    void teardownAfterEach() {
        // No external resources to clean up; just help GC.
        sourceBuffer = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared Converter.
        converter = null;
    }

    private static Stream<Arguments> validCharBufferProvider() {
        // 1. Writable buffer created via wrap("hello")
        CharBuffer wrapHello = CharBuffer.wrap("hello");
        // 2. Buffer created via allocate/put/flip -> contains "abc", capacity 5
        CharBuffer allocated = CharBuffer.allocate(5);
        allocated.put("abc");
        // position 0, limit 3
        allocated.flip();
        // 3. Already read‑only buffer
        CharBuffer readOnlyXyz = CharBuffer.wrap("xyz").asReadOnlyBuffer();
        return Stream.of(Arguments.of(wrapHello, "Standard case: writable CharBuffer.wrap(\"hello\")", "hello"), Arguments.of(allocated, "Allocate/put/flip buffer with content \"abc\"", "abc"), Arguments.of(readOnlyXyz, "Already read‑only CharBuffer.wrap(\"xyz\").asReadOnlyBuffer()", "xyz"));
    }

    private static Stream<Arguments> invalidSourceProvider() {
        return Stream.of(Arguments.of("plain string", "String instance"), Arguments.of(12345, "Integer instance"), Arguments.of(ByteBuffer.allocate(10), "ByteBuffer instance"));
    }

    /**
     * Verify that the method returns a *read‑only* CharBuffer that contains the same data
     * as the source and that the source buffer's position/limit are unchanged.
     */
    @Test
    void toCharBuffer_returnsReadOnlyBufferWithoutModifyingSource() {
        // Arrange: move the source position to a non‑zero value to ensure it stays unchanged.
        // now position = 2, limit = 5
        sourceBuffer.position(2);
        // Act
        CharBuffer result = CharBufferConversions.toCharBuffer(sourceBuffer, converter);
        // Assert: result is a different object, is read‑only and has identical remaining content.
        assertNotSame(sourceBuffer, result, "Result should be a different CharBuffer instance");
        assertTrue(result.isReadOnly(), "Resulting buffer must be read‑only");
        assertFalse(sourceBuffer.isReadOnly(), "Original buffer must remain writable");
        // The content of both buffers should be identical.
        assertEquals(sourceBuffer.remaining(), result.remaining(), "Remaining element count should match");
        assertEquals(sourceBuffer.toString(), result.toString(), "String representation should be identical");
        // The source buffer's position must be exactly what we set before the call.
        assertEquals(2, sourceBuffer.position(), "Original buffer's position must not be altered by the conversion");
    }

    /**
     * Ensure that attempting to write to the read‑only buffer throws the expected exception.
     */
    @Test
    void readOnlyBufferThrowsWhenModified() {
        CharBuffer readOnly = CharBufferConversions.toCharBuffer(sourceBuffer, converter);
        assertThrows(ReadOnlyBufferException.class, () -> readOnly.put('X'), "Modifying a read‑only CharBuffer should throw ReadOnlyBufferException");
    }

    /**
     * The implementation casts the input to {@link CharBuffer} directly,
     * so passing an incompatible type must result in a {@link ClassCastException}.
     */
    @Test
    void toCharBuffer_throwsClassCastExceptionWhenSourceIsNotCharBuffer() {
        Object notABuffer = "I am not a CharBuffer";
        assertThrows(ClassCastException.class, () -> CharBufferConversions.toCharBuffer(notABuffer, converter), "Calling toCharBuffer with a non‑CharBuffer source should throw ClassCastException");
    }

    /**
     * Valid CharBuffer conversion scenarios.
     *
     * Each argument supplies:
     * <ul>
     *   <li>a source CharBuffer (may be writable or already read‑only),</li>
     *   <li>a description for readability,</li>
     *   <li>the expected string content of the resulting buffer.</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("validCharBufferProvider")
    void validCharBufferConversion(CharBuffer source, String description, String expectedContent) {
        // Capture the original state of the source buffer.
        int originalPosition = source.position();
        int originalLimit = source.limit();
        boolean originalReadOnly = source.isReadOnly();
        // Act
        CharBuffer result = CharBufferConversions.toCharBuffer(source, null);
        // Assert the result is read‑only.
        assertTrue(result.isReadOnly(), "Resulting buffer must be read‑only");
        // The content must match the expected string.
        assertEquals(expectedContent, result.toString(), "Resulting buffer should contain the expected characters");
        // The result should have the same remaining count as the source at the time of conversion.
        assertEquals(source.remaining(), result.remaining(), "Remaining element count should be identical");
        // The source buffer must remain unchanged (position, limit, read‑only flag).
        assertEquals(originalPosition, source.position(), "Source buffer position must stay unchanged");
        assertEquals(originalLimit, source.limit(), "Source buffer limit must stay unchanged");
        assertEquals(originalReadOnly, source.isReadOnly(), "Source buffer read‑only flag must stay unchanged");
    }

    /**
     * Passing {@code null} as the source should result in a {@link NullPointerException}.
     */
    @Test
    void nullSourceThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toCharBuffer(null, null), "Calling toCharBuffer with a null source must throw NullPointerException");
    }

    /**
     * Invalid source types – the method casts directly to {@link CharBuffer},
     * therefore any non‑CharBuffer argument should cause a {@link ClassCastException}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidSourceProvider")
    void invalidSourceTypesThrowClassCastException(Object invalidSource, String description) {
        assertThrows(ClassCastException.class, () -> CharBufferConversions.toCharBuffer(invalidSource, null), "Invalid source (" + description + ") must cause ClassCastException");
    }
}