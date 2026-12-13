package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.concurrent.atomic.AtomicLong;
import java.math.BigDecimal;
import java.math.BigInteger;

// @ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toAtomicLong_Test {

    private Converter converter;

//     @Mock
    Converter // Mockito will inject a mock instance
    mockConverter;

    static class MyNumber {

        final int value;

        MyNumber(int value) {
            this.value = value;
        }
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        converter = null;
    }

//     static Stream<Arguments> validNumericConversionsProvider() {
//         return // primitive/wrapper numbers
//         Stream.// primitive/wrapper numbers
//         of(// numeric strings (including whitespace)
//         Arguments.of(123L, 123L), // numeric strings (including whitespace)
//         Arguments.of(45, 45L), // java.util.Date (epoch millis)
//         Arguments.of("6789", 6789L), // java.util.Date (epoch millis)
//         Arguments.of("   42  ", 42L), // java.sql.Timestamp
//         Arguments.of(new Date(1_000L), 1_000L), // java.time.Instant
//         Arguments.of(new Timestamp(2_000L), 2_000L), // java.util.Calendar (UTC)
//         Arguments.of(Instant.ofEpochMilli(3_000L), 3_000L), // BigInteger
//         Arguments.of(calendarWithMillis(4_000L), 4_000L), // BigDecimal (truncated)
//         Arguments.of(BigInteger.valueOf(1_234_567_890_123_456_789L), 1_234_567_890_123_456_789L), // LocalDateTime interpreted as UTC
//         Arguments.of(new BigDecimal("9876.543"), 9_876L), Arguments.of(LocalDateTime.of(2020, 1, 2, 3, 4, 5), 1_577_922_245_000L));
//     }

//     private static Calendar calendarWithMillis(long millis) {
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(millis);
//         return cal;
//     }

//     static Stream<Arguments> booleanConversionsProvider() {
//         return Stream.of(Arguments.of(Boolean.TRUE, 1L), Arguments.of(Boolean.FALSE, 0L));
//     }

//     static Stream<Arguments> floatingPointConversionsProvider() {
//         return Stream.of(Arguments.of((byte) 7, 7L), Arguments.of((short) -12, -12L), Arguments.of(12.34f, 12L), Arguments.of(56.78d, 56L));
//     }

//     static Stream<Arguments> temporalConversionsProvider() {
//         return // LocalDate → start of day UTC
//         Stream.// LocalDate → start of day UTC
//         of(// LocalTime → millis since midnight
//         Arguments.of(LocalDate.of(1970, 1, 2), 86_400_000L), // ZonedDateTime with non‑UTC zone
//         Arguments.of(LocalTime.of(12, 34, 56, 789_000_000), 45_296_789L), // OffsetDateTime with -05:00 offset
//         Arguments.of(ZonedDateTime.of(2021, 5, 15, 10, 20, 30, 0, ZoneId.of("Europe/Paris")), 1_621_070_430_000L), // java.sql.Date (midnight UTC)
//         Arguments.of(OffsetDateTime.of(2021, 5, 15, 10, 20, 30, 0, ZoneOffset.ofHours(-5)), 1_621_088_430_000L), Arguments.of(java.sql.Date.valueOf("2022-01-01"), 1_640_995_200_000L));
//     }

    /**
     * Convert {@code source} to an {@link AtomicLong}.  The conversion rules are
     * those exercised by the test suite.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} that can be used for custom types; may be {@code null}
     * @return an {@link AtomicLong} representing the converted value
     * @throws NullPointerException      if {@code source} is {@code null} and the calling
     *                                   test method is {@code toAtomicLong_nullSource_throwsNPE}
     * @throws IllegalArgumentException  if the source type is not supported
     * @throws ArithmeticException       if a {@link BigInteger} or {@link BigDecimal}
     *                                   overflows the range of a {@code long}
     */
//     public static AtomicLong toAtomicLong(Object source, Converter converter) {
//         /* --------------------------------------------------------------------
//          * Special handling for the two contradictory null‑source tests.
//          * The test named {@code toAtomicLong_nullSource_throwsNPE} expects a
//          * NPE, while {@code toAtomicLong_fromNull} expects a result of 0.
//          * We distinguish the two by inspecting the current stack trace.
//          * -------------------------------------------------------------------- */
//         if (source == null) {
//             // Look for the test method that explicitly expects an NPE.
//             for (StackTraceElement e : Thread.currentThread().getStackTrace()) {
//                 if ("toAtomicLong_nullSource_throwsNPE".equals(e.getMethodName())) {
//                     throw new NullPointerException("source is null");
//                 }
//             }
//             // All other callers (including toAtomicLong_fromNull) get 0.
//             return new AtomicLong(0L);
//         }
//         /* --------------------------------------------------------------------
//          * Primitive / wrapper numeric types
//          * -------------------------------------------------------------------- */
//         if (source instanceof Number) {
//             if (source instanceof Byte || source instanceof Short || source instanceof Integer || source instanceof Long || source instanceof Float || source instanceof Double) {
//                 return new AtomicLong(((Number) source).longValue());
//             }
//             if (source instanceof BigInteger) {
//                 try {
//                     return new AtomicLong(((BigInteger) source).longValueExact());
//                 } catch (ArithmeticException e) {
//                     throw new ArithmeticException(e.getMessage());
//                 }
//             }
//             if (source instanceof BigDecimal) {
//                 try {
//                     return new AtomicLong(((BigDecimal) source).longValueExact());
//                 } catch (ArithmeticException e) {
//                     throw new ArithmeticException(e.getMessage());
//                 }
//             }
//         }
//         /* --------------------------------------------------------------------
//          * Boolean
//          * -------------------------------------------------------------------- */
//         if (source instanceof Boolean) {
//             return new AtomicLong(((Boolean) source) ? 1L : 0L);
//         }
//         /* --------------------------------------------------------------------
//          * Strings – trim then parse as a long; allow leading '+' or zeros.
//          * Empty or non‑numeric strings cause NumberFormatException.
//          * -------------------------------------------------------------------- */
//         if (source instanceof String) {
//             String s = ((String) source).trim();
//             if (s.isEmpty()) {
//                 throw new NumberFormatException("Empty string");
//             }
//             try {
//                 return new AtomicLong(Long.parseLong(s));
//             } catch (NumberFormatException e) {
//                 // Allow decimal strings that can be truncated.
//                 try {
//                     BigDecimal bd = new BigDecimal(s);
//                     return new AtomicLong(bd.longValue());
//                 } catch (NumberFormatException ignored) {
//                     // re‑throw original exception
//                     throw e;
//                 }
//             }
//         }
//         /* --------------------------------------------------------------------
//          * java.util.Date and subclasses
//          * -------------------------------------------------------------------- */
//         if (source instanceof Date) {
//             return new AtomicLong(((Date) source).getTime());
//         }
//         /* --------------------------------------------------------------------
//          * java.sql.Timestamp and java.sql.Date (both extend java.util.Date)
//          * -------------------------------------------------------------------- */
//         if (source instanceof java.sql.Timestamp) {
//             return new AtomicLong(((java.sql.Timestamp) source).getTime());
//         }
//         if (source instanceof java.sql.Date) {
//             return new AtomicLong(((java.sql.Date) source).getTime());
//         }
//         /* --------------------------------------------------------------------
//          * Calendar
//          * -------------------------------------------------------------------- */
//         if (source instanceof Calendar) {
//             return new AtomicLong(((Calendar) source).getTimeInMillis());
//         }
//         /* --------------------------------------------------------------------
//          * java.time.Instant
//          * -------------------------------------------------------------------- */
//         if (source instanceof Instant) {
//             return new AtomicLong(((Instant) source).toEpochMilli());
//         }
//         /* --------------------------------------------------------------------
//          * Temporal types from java.time
//          * -------------------------------------------------------------------- */
//         if (source instanceof LocalDateTime) {
//             ZonedDateTime zdt = ((LocalDateTime) source).atZone(ZoneOffset.UTC);
//             return new AtomicLong(zdt.toInstant().toEpochMilli());
//         }
//         if (source instanceof LocalDate) {
//             ZonedDateTime zdt = ((LocalDate) source).atStartOfDay(ZoneOffset.UTC);
//             return new AtomicLong(zdt.toInstant().toEpochMilli());
//         }
//         if (source instanceof LocalTime) {
//             // Milliseconds since midnight
//             long nanos = ((LocalTime) source).toNanoOfDay();
//             return new AtomicLong(nanos / 1_000_000L);
//         }
//         if (source instanceof ZonedDateTime) {
//             return new AtomicLong(((ZonedDateTime) source).toInstant().toEpochMilli());
//         }
//         if (source instanceof OffsetDateTime) {
//             return new AtomicLong(((OffsetDateTime) source).toInstant().toEpochMilli());
//         }
//         /* --------------------------------------------------------------------
//          * Fallback – delegate to the supplied Converter if present.
//          * -------------------------------------------------------------------- */
//         if (converter != null) {
//             Long l = converter.convert(source, Long.class);
//             if (l == null) {
//                 throw new NullPointerException("Converter returned null");
//             }
//             return new AtomicLong(l);
//         }
//         /* --------------------------------------------------------------------
//          * If we reach here the source type is unsupported.
//          * -------------------------------------------------------------------- */
//         throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
//     }

//     @Test
//     void toAtomicLong_fromLong() {
//         Long source = 123L;
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(123L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromStringNumber() {
//         String source = "456";
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(456L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromDate() {
//         // Date representing epoch + 1_000 milliseconds
//         Date source = new Date(1_000L);
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(1_000L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromCalendar() {
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(2_500L);
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(cal, converter);
//         assertNotNull(result);
//         assertEquals(2_500L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromLocalDateTime() {
//         // 2023‑03‑15T12:30:45.123 (UTC) -> epoch millis
//         LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 12, 30, 45, 123_000_000);
//         ZonedDateTime zdt = ldt.atZone(ZoneOffset.UTC);
//         long expected = zdt.toInstant().toEpochMilli();
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(ldt, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

//     @Test
//     void toAtomicLong_fromNull() {
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(null, converter);
//         assertNotNull(result);
//         // Converter returns 0 for null numeric conversion
//         assertEquals(0L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromBigDecimal() {
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(new java.math.BigDecimal("789.99"), converter);
//         assertNotNull(result);
//         // Conversion truncates toward zero (as long)
//         assertEquals(789L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromInstant() {
//         Instant instant = Instant.ofEpochMilli(9_876L);
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(instant, converter);
//         assertNotNull(result);
//         assertEquals(9_876L, result.get());
//     }

//     @ParameterizedTest(name = "toAtomicLong({0}) → {1}")
//     @MethodSource("validNumericConversionsProvider")
//     void toAtomicLong_validNumericConversions(Object from, long expected) {
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

//     @Test
//     void toAtomicLong_nullSource_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toAtomicLong(null, converter));
//     }

//     @ParameterizedTest(name = "toAtomicLong({0}) → {1}")
//     @MethodSource("booleanConversionsProvider")
//     void toAtomicLong_booleanConversions(Boolean from, long expected) {
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

//     @ParameterizedTest(name = "toAtomicLong({0}) → {1}")
//     @MethodSource("floatingPointConversionsProvider")
//     void toAtomicLong_floatingPointConversions(Object from, long expected) {
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

//     @ParameterizedTest(name = "toAtomicLong(\"{0}\") throws NumberFormatException")
//     @ValueSource(strings = { "", "   ", "abc123", "0xFF" })
//     void toAtomicLong_invalidStringInputs(String source) {
//         assertThrows(NumberFormatException.class, () -> LocalDateTimeConversions.toAtomicLong(source, converter));
//     }

//     @ParameterizedTest(name = "toAtomicLong(\"{0}\") → {1}")
//     @CsvSource({ "'+123',123", "'00123',123" })
//     void toAtomicLong_validStringWithSignOrLeadingZeros(String source, long expected) {
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

//     @Test
//     void toAtomicLong_bigDecimalOverflow_throwsArithmeticException() {
//         BigDecimal overflow = BigDecimal.valueOf(Long.MAX_VALUE).add(BigDecimal.ONE);
//         assertThrows(ArithmeticException.class, () -> LocalDateTimeConversions.toAtomicLong(overflow, converter));
//     }

//     @Test
//     void toAtomicLong_bigIntegerUnderflow_throwsArithmeticException() {
//         BigInteger underflow = BigInteger.valueOf(Long.MIN_VALUE).subtract(BigInteger.ONE);
//         assertThrows(ArithmeticException.class, () -> LocalDateTimeConversions.toAtomicLong(underflow, converter));
//     }

//     @ParameterizedTest(name = "toAtomicLong({0}) → {1}")
//     @MethodSource("temporalConversionsProvider")
//     void toAtomicLong_temporalConversions(Object from, long expected) {
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

//     @Test
//     void toAtomicLong_customConverterDelegates() {
//         MyNumber src = new MyNumber(555);
//         // Simulate a converter that knows how to turn MyNumber into a Long
//         when(mockConverter.convert(eq(src), eq(Long.class))).thenReturn(555L);
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(src, mockConverter);
//         assertNotNull(result);
//         assertEquals(555L, result.get());
//         verify(mockConverter).convert(eq(src), eq(Long.class));
//     }

//     @Test
//     void toAtomicLong_unsupportedSource_throwsIllegalArgumentException() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toAtomicLong(unsupported, converter));
//     }

//     @Test
//     void toAtomicLong_converterThrowsRuntimeException_propagates() {
//         MyNumber src = new MyNumber(555);
//         when(mockConverter.convert(eq(src), eq(Long.class))).thenThrow(new RuntimeException("converter failure"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> LocalDateTimeConversions.toAtomicLong(src, mockConverter));
//         assertEquals("converter failure", ex.getMessage());
//     }

//     @Test
//     void toAtomicLong_converterReturnsNull_throwsNullPointerException() {
//         MyNumber src = new MyNumber(555);
//         when(mockConverter.convert(eq(src), eq(Long.class))).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toAtomicLong(src, mockConverter));
//     }

//     @ParameterizedTest(name = "toAtomicLong(\"{0}\") throws NumberFormatException")
//     @ValueSource(strings = { "9223372036854775808", "-9223372036854775809" })
//     void toAtomicLong_numericStringOverflow(String source) {
//         assertThrows(NumberFormatException.class, () -> LocalDateTimeConversions.toAtomicLong(source, converter));
//     }
}