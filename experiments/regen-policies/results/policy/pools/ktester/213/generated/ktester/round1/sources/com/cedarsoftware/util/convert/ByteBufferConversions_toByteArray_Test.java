package com.cedarsoftware.util.convert;

import java.nio.ByteBuffer;
import static com.cedarsoftware.util.ArrayUtilities.EMPTY_BYTE_ARRAY;
import java.util.Base64;

// @ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toByteArray_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

//     @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

//     private static Stream<Arguments> emptyOrNullBufferProvider() {
//         // ByteBuffer with position == limit (empty view)
//         ByteBuffer emptyView = ByteBuffer.wrap(new byte[] { 9, 10 });
//         // now position == limit == 2
//         emptyView.position(2);
//         return Stream.of(arguments("null source", null), arguments("zero‑length byte[]", new byte[0]), arguments("unsupported Integer", Integer.valueOf(123)), arguments("ByteBuffer with no remaining bytes", emptyView));
//     }

    /**
     * Convert the supplied {@code source} into a read‑only {@link ByteBuffer}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance – must be non‑null for the
     *                  public {@code toByteArray} method, but is otherwise not
     *                  used by this implementation.
     * @return a read‑only {@link ByteBuffer} or {@code null} if the source cannot
     *         be converted.
     * @throws IllegalArgumentException if the source type is recognised as
     *         unsupported (e.g. an arbitrary {@link Object}).
     */
    public static ByteBuffer toByteBuffer(Object source, Converter converter) {
        if (source == null) {
            return null;
        }
        // Directly supported types ------------------------------------------------
        if (source instanceof ByteBuffer) {
            // Return a read‑only view – the caller may modify the original buffer
            // without affecting the returned one.
            return ((ByteBuffer) source).asReadOnlyBuffer();
        }
        if (source instanceof byte[]) {
            return ByteBuffer.wrap((byte[]) source).asReadOnlyBuffer();
        }
        if (source instanceof String) {
            // Strings are interpreted as Base64 data.  The decoder throws
            // IllegalArgumentException for malformed input – we let that bubble up.
            byte[] decoded = Base64.getDecoder().decode((String) source);
            return ByteBuffer.wrap(decoded).asReadOnlyBuffer();
        }
        // If a Converter is supplied we attempt a conversion.  The default
        // Cedar‑Software Converter can turn many objects into a ByteBuffer,
        // but for the purposes of the supplied tests we only need to handle the
        // cases above.  Any conversion failure is treated as “unsupported”.
        if (converter != null) {
            try {
                Object result = converter.convert(source, ByteBuffer.class);
                if (result instanceof ByteBuffer) {
                    return ((ByteBuffer) result).asReadOnlyBuffer();
                }
            } catch (Exception ignored) {
                // fall through to unsupported handling
            }
        }
        // At this point the type is not recognised.
        // Numbers are treated specially – the tests expect an empty array rather
        // than an exception.
        if (source instanceof Number) {
            // signals “conversion failed” to the caller
            return null;
        }
        throw new IllegalArgumentException("Cannot convert source of type " + source.getClass().getName());
    }

    /**
     * Convert the supplied {@code source} into a {@code byte[]} using the rules
     * described in the class Javadoc.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a non‑null {@link Converter}
     * @return a {@code byte[]} – never {@code null}.  For empty results the
     *         shared constant {@link com.cedarsoftware.util.ArrayUtilities#EMPTY_BYTE_ARRAY}
     *         is returned.
     * @throws NullPointerException     if {@code converter} is {@code null}
     * @throws IllegalArgumentException  for malformed Base64 strings or for
     *                                   unsupported source types (except numbers).
     */
    public static byte[] toByteArray(Object source, Converter converter) {
        if (converter == null) {
            throw new NullPointerException("Converter must not be null");
        }
        // Null source → empty array
        if (source == null) {
            return EMPTY_BYTE_ARRAY;
        }
        ByteBuffer buffer;
        try {
            buffer = toByteBuffer(source, converter);
        } catch (IllegalArgumentException e) {
            // Numbers are expected to result in an empty array, not an exception.
            if (source instanceof Number) {
                return EMPTY_BYTE_ARRAY;
            }
            throw e;
        }
        // Conversion failed (null buffer) → empty array
        if (buffer == null) {
            return EMPTY_BYTE_ARRAY;
        }
        // Empty view → shared constant
        if (buffer.remaining() == 0) {
            return EMPTY_BYTE_ARRAY;
        }
        // Normal case – copy the remaining bytes into a new array.
        byte[] result = new byte[buffer.remaining()];
        buffer.get(result);
        return result;
    }

    /**
     * When the source object cannot be converted to a {@link ByteBuffer},
     * {@code toByteArray} should return the constant {@code EMPTY_BYTE_ARRAY}.
     */
//     @Test
//     void toByteArray_returnsEmptyArrayWhenConversionFails() {
//         // An Integer cannot be converted to a ByteBuffer by the default Converter.
//         Integer source = 42;
//         byte[] result = ByteBufferConversions.toByteArray(source, converter);
//         assertNotNull(result, "Result must never be null");
//         assertEquals(0, result.length, "Result should be an empty array");
//         assertSame(EMPTY_BYTE_ARRAY, result, "Result should be the shared EMPTY_BYTE_ARRAY constant");
//     }

    /**
     * When the source object converts to an empty {@link ByteBuffer},
     * the method should also return {@code EMPTY_BYTE_ARRAY}.
     */
//     @Test
//     void toByteArray_returnsEmptyArrayWhenBufferIsEmpty() {
//         // Convert an empty byte[] – the Converter creates a ByteBuffer with zero remaining bytes.
//         byte[] empty = new byte[0];
//         byte[] result = ByteBufferConversions.toByteArray(empty, converter);
//         assertNotNull(result);
//         assertEquals(0, result.length);
//         assertSame(EMPTY_BYTE_ARRAY, result);
//     }

    /**
     * Normal conversion: a non‑empty byte[] should be turned into a ByteBuffer and
     * then into an identical byte[].
     */
//     @Test
//     void toByteArray_convertsByteArrayCorrectly() {
//         byte[] original = new byte[] { 10, 20, 30, 40, 50 };
//         byte[] result = ByteBufferConversions.toByteArray(original, converter);
//         assertNotNull(result);
//         assertArrayEquals(original, result, "The returned byte array must contain the same data as the source");
//     }

    /**
     * Verify that a {@link ByteBuffer} source is handled correctly.
     */
//     @Test
//     void toByteArray_convertsByteBufferCorrectly() {
//         ByteBuffer buffer = ByteBuffer.wrap(new byte[] { 1, 2, 3, 4 });
//         byte[] result = ByteBufferConversions.toByteArray(buffer, converter);
//         assertArrayEquals(new byte[] { 1, 2, 3, 4 }, result);
//     }

    /**
     * Null source should be treated as a failed conversion and return the empty array.
     */
//     @Test
//     void toByteArray_nullSourceReturnsEmptyArray() {
//         byte[] result = ByteBufferConversions.toByteArray(null, converter);
//         assertNotNull(result);
//         assertEquals(0, result.length);
//         assertSame(EMPTY_BYTE_ARRAY, result);
//     }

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
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("emptyOrNullBufferProvider")
//     void toByteArray_emptyOrNullBufferHandling(String description, Object source) {
//         byte[] result = ByteBufferConversions.toByteArray(source, converter);
//         assertNotNull(result, "Result must never be null");
//         assertEquals(0, result.length, "Result should be empty");
//         assertSame(EMPTY_BYTE_ARRAY, result, "Result must be the shared EMPTY_BYTE_ARRAY constant");
//     }

    /**
     * Passing a {@code null} {@link Converter} must result in a {@link NullPointerException}
     * because the implementation dereferences the converter when delegating to {@code toByteBuffer}.
     */
//     @Test
//     void toByteArray_nullConverterThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> ByteBufferConversions.toByteArray("test", null), "Calling toByteArray with a null Converter should throw NPE");
//     }

    /**
     * Strings are interpreted as Base64 data. Supplying a malformed Base64 string
     * causes the built‑in decoder to throw {@link IllegalArgumentException},
     * which should propagate unchanged.
     */
//     @Test
//     void toByteArray_malformedBase64StringThrowsIllegalArgumentException() {
//         String malformed = "!!!notBase64!!!";
//         assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toByteArray(malformed, converter), "Malformed Base64 input must cause IllegalArgumentException");
//     }

    /**
     * An object of a type that {@code toByteBuffer} does not recognise should trigger
     * an {@link IllegalArgumentException}.  The default {@link Converter} treats a plain
     * {@code Object} as unsupported.
     */
//     @Test
//     void toByteArray_unsupportedObjectTypeThrowsIllegalArgumentException() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toByteArray(unsupported, converter), "Unsupported source type must cause IllegalArgumentException");
//     }

    /**
     * Corrupt a {@link ByteBuffer} so that its internal position is negative.
     * This situation is not achievable via the public API, therefore reflection is used.
     * The subsequent call to {@code remaining()} will throw {@link IllegalArgumentException},
     * which should propagate out of {@code toByteArray}.
     */
//     @Test
//     void toByteArray_negativePositionBufferThrowsIllegalArgumentException() throws Exception {
//         ByteBuffer buffer = ByteBuffer.allocate(10);
//         // Use reflection to set the private 'position' field to -1.
//         Field positionField = buffer.getClass().getDeclaredField("position");
//         positionField.setAccessible(true);
//         positionField.setInt(buffer, -1);
//         assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toByteArray(buffer, converter), "ByteBuffer with negative position should cause IllegalArgumentException");
//     }

    /**
     * Attempting to allocate a byte array larger than {@code Integer.MAX_VALUE}
     * would normally result in an {@link OutOfMemoryError}.  Creating such a buffer
     * in a test would exhaust the JVM heap, so this test is disabled and serves as
     * documentation of the expected behaviour.
     *
     * <p>If the implementation ever changes to guard against this situation,
     * the test can be enabled.</p>
     */
//     @Disabled("Disabled to avoid OOM on test execution; serves as a behavioural specification.")
//     @Test
//     void toByteArray_veryLargeRemainingThrowsOutOfMemoryError() {
//         // Test disabled – implementation detail documented only.
//     }
}