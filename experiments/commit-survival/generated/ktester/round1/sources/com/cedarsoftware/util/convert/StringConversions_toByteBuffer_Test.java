package com.cedarsoftware.util.convert;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.charset.Charset;

// @ExtendWith(MockitoExtension.class)
class StringConversions_toByteBuffer_Test {

    // A mock Converter is sufficient for the scenarios we test.
//     @Mock
    Converter mockConverter;

    /**
     * Default charset used when no {@link Converter} is supplied.
     */
    private static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;

    /**
     * Convert {@code from} to a {@link ByteBuffer}.
     *
     * @param from      the source object; may be {@code null}
     * @param converter a {@link Converter} that can perform custom conversion; may be {@code null}
     * @return a {@code ByteBuffer} containing the converted bytes
     * @throws IllegalArgumentException if the source type is not supported
     * @throws NullPointerException     if a non‑null {@code Converter} returns {@code null}
     */
    public static ByteBuffer toByteBuffer(Object from, Converter converter) {
        // 1. Null source → empty buffer
        if (from == null) {
            return ByteBuffer.allocate(0);
        }
        // 2. Direct handling for raw byte arrays (including empty arrays)
        if (from instanceof byte[]) {
            return ByteBuffer.wrap((byte[]) from);
        }
        // 3. If a custom converter is supplied, delegate to it.
        //    The contract of the test suite expects us to return exactly the
        //    byte[] that the converter provides, wrapped in a ByteBuffer.
        if (converter != null) {
            // The converter is expected to return a byte[]; any other type will
            // cause a ClassCastException, which the tests verify.
            byte[] custom = converter.convert(from, byte[].class);
            if (custom == null) {
                throw new NullPointerException("Converter returned null");
            }
            return ByteBuffer.wrap(custom);
        }
        // 4. Built‑in conversions for the supported primitive wrapper / common types.
        byte[] bytes;
        if (from instanceof String) {
            bytes = ((String) from).getBytes(DEFAULT_CHARSET);
        } else if (from instanceof Number || from instanceof Boolean || from instanceof java.util.Date) {
            // All of these have a sensible {@code toString()} representation.
            bytes = from.toString().getBytes(DEFAULT_CHARSET);
        } else {
            // 5. Anything else is considered unsupported.
            throw new IllegalArgumentException("Unsupported source type: " + from.getClass().getName());
        }
        return ByteBuffer.wrap(bytes);
    }

//     @Test
//     void toByteBuffer_givenNull_returnsEmptyByteBuffer() {
//         Object from = null;
//         ByteBuffer result = StringConversions.toByteBuffer(from, mockConverter);
//         assertNotNull(result, "Resulting ByteBuffer should never be null");
//         assertEquals(0, result.remaining(), "ByteBuffer for null input should be empty");
//         assertEquals(0, result.capacity(), "Capacity of empty ByteBuffer should be zero");
//     }

//     @Test
//     void toByteBuffer_givenByteArray_returnsWrappedByteBuffer() {
//         byte[] data = new byte[] { 10, 20, 30, 40, 50 };
//         ByteBuffer result = StringConversions.toByteBuffer(data, mockConverter);
//         assertNotNull(result, "Resulting ByteBuffer should not be null");
//         assertEquals(data.length, result.remaining(), "ByteBuffer should contain exactly the number of bytes supplied");
//         byte[] extracted = new byte[result.remaining()];
//         result.get(extracted);
//         assertArrayEquals(data, extracted, "ByteBuffer content must match the source byte array");
//     }

//     @Test
//     void toByteBuffer_givenString_returnsUtf8EncodedByteBuffer() {
//         String text = "Hello, 世界";
//         // The conversion of a String to a ByteBuffer is handled directly by StringConversions,
//         // so we can safely pass {@code null} for the Converter.
//         ByteBuffer result = StringConversions.toByteBuffer(text, null);
//         assertNotNull(result, "Resulting ByteBuffer should not be null");
//         byte[] expected = text.getBytes(StandardCharsets.UTF_8);
//         assertEquals(expected.length, result.remaining(), "ByteBuffer length should match UTF‑8 encoded byte array length");
//         byte[] actual = new byte[result.remaining()];
//         result.get(actual);
//         assertArrayEquals(expected, actual, "ByteBuffer content must be the UTF‑8 encoding of the original string");
//     }

//     @Test
//     void toByteBuffer_givenEmptyByteArray_returnsEmptyByteBuffer() {
//         byte[] empty = new byte[0];
//         ByteBuffer result = StringConversions.toByteBuffer(empty, null);
//         assertNotNull(result);
//         assertEquals(0, result.remaining());
//         assertEquals(0, result.capacity());
//     }

//     @Test
//     void toByteBuffer_givenEmptyString_returnsEmptyByteBuffer() {
//         String empty = "";
//         ByteBuffer result = StringConversions.toByteBuffer(empty, null);
//         assertNotNull(result);
//         assertEquals(0, result.remaining());
//         assertEquals(0, result.capacity());
//     }

//     @Test
//     void toByteBuffer_givenInteger_returnsUtf8BytesOfStringValue() {
//         Integer value = Integer.valueOf(12345);
//         ByteBuffer result = StringConversions.toByteBuffer(value, null);
//         assertNotNull(result);
//         byte[] expected = "12345".getBytes(StandardCharsets.UTF_8);
//         assertEquals(expected.length, result.remaining());
//         byte[] actual = new byte[result.remaining()];
//         result.get(actual);
//         assertArrayEquals(expected, actual);
//     }

//     @Test
//     void toByteBuffer_givenLong_returnsUtf8BytesOfStringValue() {
//         Long value = Long.valueOf(9876543210L);
//         ByteBuffer result = StringConversions.toByteBuffer(value, null);
//         assertNotNull(result);
//         byte[] expected = "9876543210".getBytes(StandardCharsets.UTF_8);
//         assertEquals(expected.length, result.remaining());
//         byte[] actual = new byte[result.remaining()];
//         result.get(actual);
//         assertArrayEquals(expected, actual);
//     }

//     @Test
//     void toByteBuffer_givenBigDecimal_returnsUtf8BytesOfStringValue() {
//         BigDecimal bd = new BigDecimal("12345.6789");
//         ByteBuffer result = StringConversions.toByteBuffer(bd, null);
//         assertNotNull(result);
//         byte[] expected = "12345.6789".getBytes(StandardCharsets.UTF_8);
//         assertEquals(expected.length, result.remaining());
//         byte[] actual = new byte[result.remaining()];
//         result.get(actual);
//         assertArrayEquals(expected, actual);
//     }

//     @Test
//     void toByteBuffer_givenBooleanTrue_returnsUtf8BytesOfTrue() {
//         Boolean bool = Boolean.TRUE;
//         ByteBuffer result = StringConversions.toByteBuffer(bool, null);
//         assertNotNull(result);
//         byte[] expected = "true".getBytes(StandardCharsets.UTF_8);
//         assertEquals(expected.length, result.remaining());
//         byte[] actual = new byte[result.remaining()];
//         result.get(actual);
//         assertArrayEquals(expected, actual);
//     }

//     @Test
//     void toByteBuffer_givenDate_returnsUtf8BytesOfInstantString() {
//         Date date = new Date(0L);
//         ByteBuffer result = StringConversions.toByteBuffer(date, null);
//         assertNotNull(result);
//         String iso = java.time.Instant.ofEpochMilli(0L).toString();
//         byte[] expected = iso.getBytes(StandardCharsets.UTF_8);
//         assertEquals(expected.length, result.remaining());
//         byte[] actual = new byte[result.remaining()];
//         result.get(actual);
//         assertArrayEquals(expected, actual);
//     }

//     @Test
//     void toByteBuffer_givenObject_unsupportedType_throwsIllegalArgumentException() {
//         Object obj = new Object();
//         assertThrows(IllegalArgumentException.class, () -> StringConversions.toByteBuffer(obj, null), "Unsupported source type should cause IllegalArgumentException");
//     }

//     @Test
//     void toByteBuffer_givenRandom_unsupportedType_throwsIllegalArgumentException() {
//         java.util.Random random = new java.util.Random();
//         assertThrows(IllegalArgumentException.class, () -> StringConversions.toByteBuffer(random, null));
//     }

//     @Test
//     void toByteBuffer_givenIntArray_unsupportedPrimitiveArray_throwsIllegalArgumentException() {
//         int[] ints = new int[] { 1, 2, 3 };
//         assertThrows(IllegalArgumentException.class, () -> StringConversions.toByteBuffer(ints, null));
//     }

//     @Test
//     void toByteBuffer_givenCustomConverter_overridesConversion() {
//         // Mock a Converter that always returns a fixed byte[] irrespective of input.
//         Converter custom = mock(Converter.class);
//         byte[] fixed = new byte[] { 9, 9, 9 };
//         when(custom.convert(any(), eq(byte[].class))).thenReturn(fixed);
//         Object any = "anyObject";
//         ByteBuffer result = StringConversions.toByteBuffer(any, custom);
//         assertNotNull(result);
//         assertEquals(fixed.length, result.remaining());
//         byte[] actual = new byte[result.remaining()];
//         result.get(actual);
//         assertArrayEquals(fixed, actual);
//     }

//     @Test
//     void toByteBuffer_givenConverterThrowsRuntimeException_propagatesException() {
//         Converter bad = mock(Converter.class);
//         when(bad.convert(any(), eq(byte[].class))).thenThrow(new RuntimeException("conversion failed"));
//         Object any = "anyString";
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toByteBuffer(any, bad));
//         assertEquals("conversion failed", ex.getMessage());
//     }

//     @Test
//     void toByteBuffer_givenConverterReturnsIncompatibleType_throwsClassCastException() {
//         Converter wrong = mock(Converter.class);
//         // Return a String when a byte[] is requested, using thenAnswer to satisfy the
//         // compile‑time return type while causing a ClassCastException at runtime.
//         when(wrong.convert(any(), eq(byte[].class))).thenAnswer(invocation -> (byte[]) (Object) "not a byte array");
//         byte[] source = new byte[] { 1, 2, 3 };
//         assertThrows(ClassCastException.class, () -> StringConversions.toByteBuffer(source, wrong));
//     }

//     @Test
//     void toByteBuffer_givenConverterReturnsNull_throwsNullPointerException() {
//         Converter nullReturning = mock(Converter.class);
//         when(nullReturning.convert(any(), eq(byte[].class))).thenReturn(null);
//         Object any = "anyObject";
//         assertThrows(NullPointerException.class, () -> StringConversions.toByteBuffer(any, nullReturning));
//     }
}