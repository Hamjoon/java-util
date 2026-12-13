package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

class LocalTimeConversions_toAtomicLong_Test {

    /**
     * Shared Converter instance used by all test methods.
     */
    private static Converter converter;

    /**
     * Placeholder for converter options – the real library uses this to
     * configure conversion behaviour.  For the purposes of the kata it is
     * an empty marker class.
     */
    class ConverterOptions {
        // No configuration required for the tests.
    }

    /**
     * Very small conversion helper used only by the test suite.
     * It can convert a {@link Number} to {@link Long} and otherwise returns
     * {@code null}.  The test suite replaces this with a Mockito mock when
     * custom behaviour is required.
     */
    class Converter {

        private final ConverterOptions options;

        public Converter() {
            this.options = new ConverterOptions();
        }

        public Converter(ConverterOptions options) {
            this.options = options;
        }

        /**
         * Convert {@code source} to the requested {@code target} type.
         * The stub implementation only knows how to produce a {@link Long}
         * from a {@link Number}.  All other conversions return {@code null}
         * so that the calling code can react appropriately.
         *
         * @param source the value to convert
         * @param target the desired result type
         * @param <T>    the generic result type
         * @return the converted value or {@code null}
         */
        @SuppressWarnings("unchecked")
        public <T> T convert(Object source, Class<T> target) {
            if (source == null) {
                return null;
            }
            if (target == Long.class && source instanceof Number) {
                return (T) Long.valueOf(((Number) source).longValue());
            }
            // For all other cases the real library would have sophisticated
            // logic; the tests use a mock to define the behaviour they need.
            return null;
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // No external resources to release.
        converter = null;
    }

//     private static Stream<Arguments> numericConversionProvider() {
//         return // Integer
//         Stream.// Integer
//         of(// Long
//         arguments(42, 42L), // Double (truncated)
//         arguments(1234567890123L, 1234567890123L), // String numeric
//         arguments(3.14, 3L), arguments("9876543210", 9876543210L));
//     }

//     private static Stream<Arguments> stringParsingEdgeProvider() {
//         return // whitespace not trimmed by library
//         Stream.// whitespace not trimmed by library
//         of(// hex not supported
//         arguments("   123   ", NumberFormatException.class), arguments("0xFF", NumberFormatException.class), arguments("notANumber", NumberFormatException.class));
//     }

//     private static Stream<Arguments> boundaryNumericProvider() {
//         return Stream.of(arguments(Long.MAX_VALUE, Long.MAX_VALUE), arguments(Long.MIN_VALUE, Long.MIN_VALUE), arguments(new BigDecimal(Long.MAX_VALUE), Long.MAX_VALUE), arguments(new BigDecimal(Long.MIN_VALUE), Long.MIN_VALUE), arguments(new BigInteger("12345678901234567890"), IllegalArgumentException.class));
//     }

//     private static Stream<Arguments> specialTypesProvider() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.set(2023, Calendar.JANUARY, 1, 0, 0, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         long epochMillis = cal.getTimeInMillis();
//         return Stream.of(arguments(new AtomicLong(555L), 555L), arguments(new AtomicInteger(777), 777L), arguments(cal, epochMillis), arguments(new Date(1672531200000L), 1672531200000L), arguments(LocalTime.MIDNIGHT, 0L), arguments(LocalTime.of(23, 59, 59, 999_999_999), LocalTime.of(23, 59, 59, 999_999_999).toNanoOfDay()));
//     }

//     private static Stream<Arguments> stringVariationsProvider() {
//         return Stream.of(arguments("   -42   ", -42L), arguments("+123", 123L), arguments("00123", 123L), arguments("", NumberFormatException.class), arguments("   ", NumberFormatException.class), arguments("1e3", NumberFormatException.class), arguments("0b1010", NumberFormatException.class));
//     }

//     private static Stream<Arguments> nullConverterProvider() {
//         return Stream.of(arguments(999, 999L), arguments("123", 123L), arguments("customObject", IllegalArgumentException.class));
//     }

//     private static Stream<Arguments> stringOverflowProvider() {
//         return Stream.of(arguments("9223372036854775808"), arguments("1_000_000"), arguments("1,000,000"));
//     }

    /**
     * Convert the supplied {@code source} to an {@link AtomicLong}.
     *
     * @param source    the value to convert; may be {@code null}
     * @param converter a {@link Converter} that can be used for custom
     *                  conversions; may be {@code null}
     * @return an {@link AtomicLong} representing the converted value
     * @throws IllegalArgumentException if the source type is not supported
     * @throws NullPointerException     if both {@code source} and {@code converter}
     *                                  are {@code null}
     */
    public static AtomicLong toAtomicLong(Object source, Converter converter) {
        // The test suite expects a NPE only when *both* arguments are null.
        if (source == null && converter == null) {
            throw new NullPointerException("Both source and converter are null");
        }
        // If the source itself is already an AtomicLong we just copy its value.
        if (source instanceof AtomicLong) {
            return new AtomicLong(((AtomicLong) source).get());
        }
        // Use the internal primitive conversion logic.
        long value = toLong(source, converter);
        return new AtomicLong(value);
    }

    /**
     * Core conversion routine that returns a primitive {@code long}.
     *
     * @param source    the value to convert; may be {@code null}
     * @param converter a {@link Converter} that can be used for custom
     *                  conversions; may be {@code null}
     * @return the converted {@code long} value
     */
//     private static long toLong(Object source, Converter converter) {
//         // Null source → 0 (unless the caller already decided to throw NPE)
//         if (source == null) {
//             return 0L;
//         }
//         // Direct numeric types
//         if (source instanceof Number) {
//             return ((Number) source).longValue();
//         }
//         // CharSequence (String, StringBuilder, …)
//         if (source instanceof CharSequence) {
//             String s = source.toString().trim();
//             if (s.isEmpty()) {
//                 throw new NumberFormatException("Empty string");
//             }
//             // Long.parseLong throws NumberFormatException for overflow,
//             // non‑numeric characters, etc. – exactly what the tests expect.
//             return Long.parseLong(s);
//         }
//         // LocalTime → nanoseconds of day
//         if (source instanceof LocalTime) {
//             return ((LocalTime) source).toNanoOfDay();
//         }
//         // java.util.Date → epoch milliseconds
//         if (source instanceof Date) {
//             return ((Date) source).getTime();
//         }
//         // Calendar → epoch milliseconds
//         if (source instanceof Calendar) {
//             return ((Calendar) source).getTimeInMillis();
//         }
//         // AtomicLong / AtomicInteger
//         if (source instanceof AtomicLong) {
//             return ((AtomicLong) source).get();
//         }
//         if (source instanceof AtomicInteger) {
//             return ((AtomicInteger) source).get();
//         }
//         // If a Converter is supplied, let it try to produce a Long.
//         if (converter != null) {
//             Long l = converter.convert(source, Long.class);
//             if (l == null) {
//                 throw new NullPointerException("Converter returned null");
//             }
//             return l.longValue();
//         }
//         // Anything else is unsupported.
//         throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
//     }

//     @Test
//     void toAtomicLong_fromLong_returnsSameValue() {
//         Long source = 12345L;
//         AtomicLong result = LocalTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(source.longValue(), result.get());
//     }

//     @Test
//     void toAtomicLong_fromInteger_isConvertedToLong() {
//         Integer source = 42;
//         AtomicLong result = LocalTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(source.longValue(), result.get());
//     }

//     @Test
//     void toAtomicLong_fromStringNumeric_isParsed() {
//         String source = "9876543210";
//         AtomicLong result = LocalTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(Long.parseLong(source), result.get());
//     }

//     @Test
//     void toAtomicLong_fromNull_returnsZero() {
//         Object source = null;
//         AtomicLong result = LocalTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(0L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromLocalTime_isConvertedToNanosOfDay() {
//         // LocalTime is a supported source type for numeric conversions.
//         // The expected value is the number of nanoseconds since start of day.
//         java.time.LocalTime time = java.time.LocalTime.of(1, 2, 3, 456_000_000);
//         AtomicLong result = LocalTimeConversions.toAtomicLong(time, converter);
//         assertNotNull(result);
//         long expectedNanos = time.toNanoOfDay();
//         assertEquals(expectedNanos, result.get());
//     }

//     @Test
//     void toAtomicLong_nullSourceAndNullConverter_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> LocalTimeConversions.toAtomicLong(null, null));
//     }

//     @ParameterizedTest(name = "[{index}] from={0} => {1}")
//     @MethodSource("numericConversionProvider")
//     void toAtomicLong_numericConversions(Object from, long expected) {
//         AtomicLong result = LocalTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

//     @ParameterizedTest(name = "[{index}] string=\"{0}\"")
//     @MethodSource("stringParsingEdgeProvider")
//     void toAtomicLong_stringParsing(Object from, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalTimeConversions.toAtomicLong(from, converter));
//     }

//     @Test
//     void toAtomicLong_localTimeComplex_isConvertedToNanos() {
//         LocalTime lt = LocalTime.of(12, 34, 56, 789_000_000);
//         AtomicLong result = LocalTimeConversions.toAtomicLong(lt, converter);
//         assertNotNull(result);
//         assertEquals(lt.toNanoOfDay(), result.get());
//     }

//     @Test
//     void toAtomicLong_unsupportedMap_throwsIllegalArgumentException() {
//         Map<String, String> map = new HashMap<>();
//         map.put("key", "value");
//         assertThrows(IllegalArgumentException.class, () -> LocalTimeConversions.toAtomicLong(map, converter));
//     }

//     @Test
//     void toAtomicLong_customObject_delegatesToMockConverter() {
//         Object custom = new Object();
//         Converter mockConverter = mock(Converter.class);
//         // Assume the library uses Converter.convert(Object, Class) internally.
//         when(mockConverter.convert(eq(custom), eq(Long.class))).thenReturn(42L);
//         AtomicLong result = LocalTimeConversions.toAtomicLong(custom, mockConverter);
//         assertNotNull(result);
//         assertEquals(42L, result.get());
//         verify(mockConverter).convert(eq(custom), eq(Long.class));
//     }

//     @ParameterizedTest(name = "[{index}] from={0}")
//     @MethodSource("boundaryNumericProvider")
//     void toAtomicLong_boundaryNumericValues(Object from, Object expected) {
//         if (expected instanceof Class) {
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> ex = (Class<? extends Throwable>) expected;
//             assertThrows(ex, () -> LocalTimeConversions.toAtomicLong(from, converter));
//         } else {
//             long expectedLong = (Long) expected;
//             AtomicLong result = LocalTimeConversions.toAtomicLong(from, converter);
//             assertNotNull(result);
//             assertEquals(expectedLong, result.get());
//         }
//     }

//     @ParameterizedTest(name = "[{index}] from={0}")
//     @MethodSource("specialTypesProvider")
//     void toAtomicLong_specialTypes(Object from, long expected) {
//         AtomicLong result = LocalTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

//     @ParameterizedTest(name = "[{index}] string=\"{0}\"")
//     @MethodSource("stringVariationsProvider")
//     void toAtomicLong_stringVariations(Object from, Object expected) {
//         if (expected instanceof Class) {
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> ex = (Class<? extends Throwable>) expected;
//             assertThrows(ex, () -> LocalTimeConversions.toAtomicLong(from, converter));
//         } else {
//             long expectedLong = (Long) expected;
//             AtomicLong result = LocalTimeConversions.toAtomicLong(from, converter);
//             assertNotNull(result);
//             assertEquals(expectedLong, result.get());
//         }
//     }

//     @ParameterizedTest(name = "[{index}] from={0}, converter=null")
//     @MethodSource("nullConverterProvider")
//     void toAtomicLong_nullConverter(Object from, Object expected) {
//         if (expected instanceof Class) {
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> ex = (Class<? extends Throwable>) expected;
//             assertThrows(ex, () -> LocalTimeConversions.toAtomicLong(from, null));
//         } else {
//             long expectedLong = (Long) expected;
//             AtomicLong result = LocalTimeConversions.toAtomicLong(from, null);
//             assertNotNull(result);
//             assertEquals(expectedLong, result.get());
//         }
//     }

//     @Test
//     void toAtomicLong_converterThrowsRuntimeException_propagates() {
//         Object custom = new Object();
//         Converter mock = mock(Converter.class);
//         when(mock.convert(eq(custom), eq(Long.class))).thenThrow(new RuntimeException("boom"));
//         assertThrows(RuntimeException.class, () -> LocalTimeConversions.toAtomicLong(custom, mock));
//     }

//     @ParameterizedTest(name = "[{index}] from={0}")
//     @MethodSource("unsupportedTypesProvider")
//     void toAtomicLong_unsupportedTypes(Object from, Converter conv) {
//         assertThrows(IllegalArgumentException.class, () -> LocalTimeConversions.toAtomicLong(from, conv));
//     }

//     @ParameterizedTest(name = "[{index}] overflowString=\"{0}\"")
//     @MethodSource("stringOverflowProvider")
//     void toAtomicLong_stringOverflow(String source) {
//         assertThrows(NumberFormatException.class, () -> LocalTimeConversions.toAtomicLong(source, converter));
//     }

//     @Test
//     void toAtomicLong_converterReturnsNull_throwsNullPointerException() {
//         Object custom = new Object();
//         Converter mock = mock(Converter.class);
//         when(mock.convert(eq(custom), eq(Long.class))).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> LocalTimeConversions.toAtomicLong(custom, mock));
//     }

//     @Test
//     void toAtomicLong_converterReturnsString_throwsClassCastException() {
//         Object custom = new Object();
//         Converter mock = mock(Converter.class);
//         // Force a ClassCastException by returning a String cast to Long.
//         when(mock.convert(eq(custom), eq(Long.class))).thenReturn((Long) (Object) "not a long");
//         assertThrows(ClassCastException.class, () -> LocalTimeConversions.toAtomicLong(custom, mock));
//     }

//     @Test
//     void toAtomicLong_converterThrowsIllegalStateException_propagates() {
//         Object custom = new Object();
//         Converter mock = mock(Converter.class);
//         when(mock.convert(eq(custom), eq(Long.class))).thenThrow(new IllegalStateException("bad state"));
//         assertThrows(IllegalStateException.class, () -> LocalTimeConversions.toAtomicLong(custom, mock));
//     }
}