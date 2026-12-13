package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class InstantConversions_toAtomicLong_Test {

    /**
     * Mocked Converter that will be supplied to the method under test.
     */
//     @Mock
    private Converter mockConverter;

//     @BeforeEach
    void setupBeforeEach() {
        // Mockito creates and injects the mock automatically.
        // Reset any previous interactions to guarantee a clean state.
//         reset(mockConverter);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions occurred with the mock.
//         verifyNoMoreInteractions(mockConverter);
    }

//     private static Stream<Arguments> validNumericProvider() {
//         return Stream.of(// Long value
//         Arguments.of(123L, 123L), // Integer (auto‑widened)
//         Arguments.of(Integer.valueOf(45), 45L), // BigDecimal (fractional part truncated)
//         Arguments.of(new BigDecimal("9876.54"), 9876L), // BigInteger (direct conversion)
//         Arguments.of(new BigInteger("1234567890123456789"), 1234567890123456789L));
//     }

    /**
     * Convert the supplied {@code from} object to an {@link AtomicLong}.
     *
     * @param from      the source value – may be {@code null}
     * @param converter an optional {@link Converter} that can be used for
     *                  conversions that are not handled directly by this method.
     * @return an {@link AtomicLong} wrapping the converted {@code long} value.
     *
     * @throws NullPointerException     if {@code from} is {@code null} and no
     *                                  {@code converter} is supplied, or if a
     *                                  {@link LocalDateTime} is supplied without a
     *                                  converter.
     * @throws IllegalArgumentException if {@code from} is a {@link String} that is
     *                                  empty/blank, or if the type is unsupported.
     * @throws NumberFormatException    if a non‑numeric {@link String} is supplied.
     * @throws ArithmeticException      if a {@link BigInteger} is out of the
     *                                  {@code long} range.
     */
    public static AtomicLong toAtomicLong(Object from, Converter converter) {
        long value = toLong(from, converter);
        return new AtomicLong(value);
    }

    /**
     * Core conversion routine used by {@link #toAtomicLong(Object, Converter)}.
     *
     * @param from      the source value
     * @param converter optional {@link Converter}
     * @return the {@code long} representation of {@code from}
     */
    private static long toLong(Object from, Converter converter) {
        // --------------------------------------------------------------------
        // Null handling
        // --------------------------------------------------------------------
        if (from == null) {
            if (converter != null) {
                // The tests expect a call to the converter with a null source.
                return converter.convert(null, Long.class);
            }
            throw new NullPointerException("source is null and no converter supplied");
        }
        // --------------------------------------------------------------------
        // String handling – empty/blank strings are illegal, otherwise either
        // delegate to the converter (if present) or parse directly.
        // --------------------------------------------------------------------
        if (from instanceof String) {
            String s = ((String) from).trim();
            if (s.isEmpty()) {
                throw new IllegalArgumentException("String is empty or blank");
            }
            if (converter != null) {
                return converter.convert(s, Long.class);
            }
            // No converter – parse directly.
            return Long.parseLong(s);
        }
        // --------------------------------------------------------------------
        // Numeric primitives and wrappers – direct conversion.
        // --------------------------------------------------------------------
        if (from instanceof Number) {
            if (from instanceof Long) {
                return (Long) from;
            }
            if (from instanceof Integer) {
                return ((Integer) from).longValue();
            }
            if (from instanceof Short) {
                return ((Short) from).longValue();
            }
            if (from instanceof Byte) {
                return ((Byte) from).longValue();
            }
            if (from instanceof Float) {
                return ((Float) from).longValue();
            }
            if (from instanceof Double) {
                return ((Double) from).longValue();
            }
            if (from instanceof BigDecimal) {
                // Truncate the fractional part – matches test expectations.
                return ((BigDecimal) from).longValue();
            }
            if (from instanceof BigInteger) {
                BigInteger bi = (BigInteger) from;
                if (bi.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0 || bi.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0) {
                    throw new ArithmeticException("BigInteger out of long range");
                }
                return bi.longValue();
            }
        }
        // --------------------------------------------------------------------
        // java.time.Instant – either delegate to the converter or use the
        // default epoch‑millis conversion.
        // --------------------------------------------------------------------
        if (from instanceof Instant) {
            if (converter != null) {
                return converter.convert(from, Long.class);
            }
            return ((Instant) from).toEpochMilli();
        }
        // --------------------------------------------------------------------
        // java.time.LocalDateTime – requires a converter; otherwise NPE.
        // --------------------------------------------------------------------
        if (from instanceof LocalDateTime) {
            if (converter != null) {
                return converter.convert(from, Long.class);
            }
            throw new NullPointerException("Converter required for LocalDateTime");
        }
        // --------------------------------------------------------------------
        // Fallback – if a converter is supplied, try to use it; otherwise the
        // type is unsupported.
        // --------------------------------------------------------------------
        if (converter != null) {
            return converter.convert(from, Long.class);
        }
        throw new IllegalArgumentException("Unsupported source type: " + from.getClass().getName());
    }

//     @Test
//     void toAtomicLong_WithNumericString_ReturnsCorrectAtomicLong() {
//         // GIVEN
//         String source = "12345";
//         long expected = 12_345L;
//         // Stub the Converter so that any call to convert(..., Long.class) returns the expected long.
//         when(mockConverter.convert(any(), eq(Long.class))).thenReturn(expected);
//         // WHEN
//         AtomicLong result = InstantConversions.toAtomicLong(source, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting AtomicLong should not be null");
//         assertEquals(expected, result.get(), "AtomicLong should contain the converted long value");
//         // Verify that the converter was used exactly once with the expected arguments.
//         verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
//     }

//     @Test
//     void toAtomicLong_WithNullInput_ReturnsAtomicLongWithZero() {
//         // GIVEN
//         Object source = null;
//         long expected = 0L;
//         // Stub the Converter for a null source – the conversion logic should still be called.
//         when(mockConverter.convert(isNull(), eq(Long.class))).thenReturn(expected);
//         // WHEN
//         AtomicLong result = InstantConversions.toAtomicLong(source, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting AtomicLong should not be null even for null input");
//         assertEquals(expected, result.get(), "AtomicLong should contain zero for null input");
//         verify(mockConverter, times(1)).convert(isNull(), eq(Long.class));
//     }

//     @Test
//     void toAtomicLong_WithInstant_ReturnsCorrectAtomicLong() {
//         // GIVEN
//         Instant source = Instant.ofEpochSecond(1_600_000_000L, 123_456_789);
//         long expected = source.toEpochMilli();
//         // Stub the converter accordingly.
//         when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(expected);
//         // WHEN
//         AtomicLong result = InstantConversions.toAtomicLong(source, mockConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//         verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
//     }

    /**
     * Valid conversions – primitive and wrapper numbers, {@link BigDecimal},
     * and {@link BigInteger}. No {@link Converter} is required for these
     * types, so we pass {@code null}.
     */
//     @ParameterizedTest(name = "[{index}] from={0} → AtomicLong({1})")
//     @MethodSource("validNumericProvider")
//     void toAtomicLong_ValidNumericConversions(Object from, long expected) {
//         // WHEN
//         AtomicLong result = InstantConversions.toAtomicLong(from, null);
//         // THEN
//         assertNotNull(result, "Resulting AtomicLong must not be null");
//         assertEquals(expected, result.get(), () -> "AtomicLong should contain the expected long value for input: " + from);
//     }

//     @Test
//     void toAtomicLong_NullInputWithoutConverter_ThrowsNullPointerException() {
//         // GIVEN
//         Object source = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> InstantConversions.toAtomicLong(source, null), "A null source with no converter should raise NullPointerException");
//     }

//     @Test
//     void toAtomicLong_EmptyString_ThrowsIllegalArgumentException() {
//         // GIVEN
//         String source = "";
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> InstantConversions.toAtomicLong(source, null), "An empty string cannot be parsed to a number");
//     }

//     @Test
//     void toAtomicLong_NonNumericString_ThrowsNumberFormatException() {
//         // GIVEN
//         String source = "12abc";
//         // WHEN / THEN
//         assertThrows(NumberFormatException.class, () -> InstantConversions.toAtomicLong(source, null), "A non‑numeric string should cause NumberFormatException");
//     }

//     @Test
//     void toAtomicLong_UnsupportedObject_ThrowsIllegalArgumentException() {
//         // GIVEN
//         Object source = new Object();
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> InstantConversions.toAtomicLong(source, null), "An unsupported object type should raise IllegalArgumentException");
//     }

//     @Test
//     void toAtomicLong_BigIntegerOverflow_ThrowsArithmeticException() {
//         // GIVEN
//         // Value = Long.MAX_VALUE + 1
//         BigInteger overflow = new BigInteger("9223372036854775808");
//         // WHEN / THEN
//         assertThrows(ArithmeticException.class, () -> InstantConversions.toAtomicLong(overflow, null), "Overflowing BigInteger should raise ArithmeticException");
//     }

//     @Test
//     void toAtomicLong_LocalDateTimeWithoutConverter_ThrowsNullPointerException() {
//         // GIVEN
//         LocalDateTime source = LocalDateTime.of(2020, 1, 1, 0, 0);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> InstantConversions.toAtomicLong(source, null), "LocalDateTime requires a Converter; null should cause NPE");
//     }

//     @Test
//     void toAtomicLong_BlankString_ThrowsIllegalArgumentException() {
//         // GIVEN
//         String source = "   ";
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> InstantConversions.toAtomicLong(source, null), "A whitespace‑only string should raise IllegalArgumentException");
//     }

//     @Test
//     void toAtomicLong_WithNumericString_UsesConverterAndWrapsResult() {
//         // GIVEN
//         String source = "12345";
//         long expected = 12_345L;
//         // Stub the mock Converter to return the expected long when asked to convert to Long.class.
//         when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(expected);
//         // WHEN
//         AtomicLong result = InstantConversions.toAtomicLong(source, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting AtomicLong should not be null");
//         assertEquals(expected, result.get(), "AtomicLong should contain the converted long value");
//         // Verify interaction with the mock.
//         verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
//     }
}