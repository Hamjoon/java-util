package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static com.cedarsoftware.util.ArrayUtilities.EMPTY_BYTE_ARRAY;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toByteArray_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default (no‑arg) constructor of ConverterOptions provides the
        // standard configuration expected by the library.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    private static Stream<Arguments> emptyOrNullBufferProvider() {
        // ByteBuffer with position == limit (empty view)
        ByteBuffer emptyView = ByteBuffer.wrap(new byte[] { 9, 10 });
        // now position == limit == 2
        emptyView.position(2);
        return Stream.of(arguments("null source", null), arguments("zero‑length byte[]", new byte[0]), arguments("unsupported Integer", Integer.valueOf(123)), arguments("ByteBuffer with no remaining bytes", emptyView));
    }

    /**
     * When the source object cannot be converted to a {@link ByteBuffer},
     * {@code toByteArray} should return the constant {@code EMPTY_BYTE_ARRAY}.
     */
    @Test
    void toByteArray_returnsEmptyArrayWhenConversionFails() {
        // An Integer cannot be converted to a ByteBuffer by the default Converter.
        Integer source = 42;
        byte[] result = ByteBufferConversions.toByteArray(source, converter);
        assertNotNull(result, "Result must never be null");
        assertEquals(0, result.length, "Result should be an empty array");
        assertSame(EMPTY_BYTE_ARRAY, result, "Result should be the shared EMPTY_BYTE_ARRAY constant");
    }

    /**
     * When the source object converts to an empty {@link ByteBuffer},
     * the method should also return {@code EMPTY_BYTE_ARRAY}.
     */
    @Test
    void toByteArray_returnsEmptyArrayWhenBufferIsEmpty() {
        // Convert an empty byte[] – the Converter creates a ByteBuffer with zero remaining bytes.
        byte[] empty = new byte[0];
        byte[] result = ByteBufferConversions.toByteArray(empty, converter);
        assertNotNull(result);
        assertEquals(0, result.length);
        assertSame(EMPTY_BYTE_ARRAY, result);
    }

    /**
     * Normal conversion: a non‑empty byte[] should be turned into a ByteBuffer and
     * then into an identical byte[].
     */
    @Test
    void toByteArray_convertsByteArrayCorrectly() {
        byte[] original = new byte[] { 10, 20, 30, 40, 50 };
        byte[] result = ByteBufferConversions.toByteArray(original, converter);
        assertNotNull(result);
        assertArrayEquals(original, result, "The returned byte array must contain the same data as the source");
    }

    /**
     * Verify that a {@link ByteBuffer} source is handled correctly.
     */
    @Test
    void toByteArray_convertsByteBufferCorrectly() {
        ByteBuffer buffer = ByteBuffer.wrap(new byte[] { 1, 2, 3, 4 });
        byte[] result = ByteBufferConversions.toByteArray(buffer, converter);
        assertArrayEquals(new byte[] { 1, 2, 3, 4 }, result);
    }

    /**
     * Null source should be treated as a failed conversion and return the empty array.
     */
    @Test
    void toByteArray_nullSourceReturnsEmptyArray() {
        byte[] result = ByteBufferConversions.toByteArray(null, converter);
        assertNotNull(result);
        assertEquals(0, result.length);
        assertSame(EMPTY_BYTE_ARRAY, result);
    }

    /**
     * Parameterized test for the "Empty or Null Buffer Handling" group.
     *
     * <p>Each argument represents a distinct scenario described in the JSON:</p>
     * <ul>
     *   <li>null source → {@code EMPTY_BYTE_ARRAY}</li>
     *   <li>zero‑length byte[] → {@code EMPTY_BYTE_ARRAY}</li>
     *   <li>unsupported type (Integer) → {@code EMPTY_BYTE_ARRAY}</li>
     *   <li>ByteBuffer with position == limit (no remaining) → {@code EMPTY_BYTE_ARRAY}</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("emptyOrNullBufferProvider")
    void toByteArray_emptyOrNullBufferHandling(String description, Object source) {
        byte[] result = ByteBufferConversions.toByteArray(source, converter);
        assertNotNull(result, "Result must never be null");
        assertEquals(0, result.length, "Result should be empty");
        assertSame(EMPTY_BYTE_ARRAY, result, "Result must be the shared EMPTY_BYTE_ARRAY constant");
    }

    /**
     * Passing a {@code null} {@link Converter} must result in a {@link NullPointerException}
     * because the implementation dereferences the converter when delegating to {@code toByteBuffer}.
     */
    @Test
    void toByteArray_nullConverterThrowsNPE() {
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toByteArray("test", null), "Calling toByteArray with a null Converter should throw NPE");
    }

    /**
     * Strings are interpreted as Base64 data. Supplying a malformed Base64 string
     * causes the built‑in decoder to throw {@link IllegalArgumentException},
     * which should propagate unchanged.
     */
    @Test
    void toByteArray_malformedBase64StringThrowsIllegalArgumentException() {
        String malformed = "!!!notBase64!!!";
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toByteArray(malformed, converter), "Malformed Base64 input must cause IllegalArgumentException");
    }

    /**
     * An object of a type that {@code toByteBuffer} does not recognise should trigger
     * an {@link IllegalArgumentException}.  The default {@link Converter} treats a plain
     * {@code Object} as unsupported.
     */
    @Test
    void toByteArray_unsupportedObjectTypeThrowsIllegalArgumentException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toByteArray(unsupported, converter), "Unsupported source type must cause IllegalArgumentException");
    }

    /**
     * Corrupt a {@link ByteBuffer} so that its internal position is negative.
     * This situation is not achievable via the public API, therefore reflection is used.
     * The subsequent call to {@code remaining()} will throw {@link IllegalArgumentException},
     * which should propagate out of {@code toByteArray}.
     */
    @Test
    void toByteArray_negativePositionBufferThrowsIllegalArgumentException() throws Exception {
        ByteBuffer buffer = ByteBuffer.allocate(10);
        // Use reflection to set the private 'position' field to -1.
        Field positionField = buffer.getClass().getDeclaredField("position");
        positionField.setAccessible(true);
        positionField.setInt(buffer, -1);
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toByteArray(buffer, converter), "ByteBuffer with negative position should cause IllegalArgumentException");
    }

    /**
     * Attempting to allocate a byte array larger than {@code Integer.MAX_VALUE}
     * would normally result in an {@link OutOfMemoryError}.  Creating such a buffer
     * in a test would exhaust the JVM heap, so this test is disabled and serves as
     * documentation of the expected behaviour.
     *
     * <p>If the implementation ever changes to guard against this situation,
     * the test can be enabled.</p>
     */
    @Disabled("Disabled to avoid OOM on test execution; serves as a behavioural specification.")
    @Test
    void toByteArray_veryLargeRemainingThrowsOutOfMemoryError() {
        // Test disabled – implementation detail documented only.
    }
}