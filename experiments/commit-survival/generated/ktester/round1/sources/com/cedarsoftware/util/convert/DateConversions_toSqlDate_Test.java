package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class DateConversions_toSqlDate_Test {

    private Converter converter;

//     @BeforeEach
    void setupBeforeEach() {
        // The real Converter constructor requires a concrete ConverterOptions instance,
        // which is abstract in this library. For the purposes of these tests we only need
        // a Converter that can be used as a placeholder – the conversion logic in
        // DateConversions handles the supported types itself and only falls back to the
        // Converter for custom types. A Mockito mock therefore suffices.
//         converter = mock(Converter.class);
    }

//     private static Stream<Arguments> validConversionProvider() {
//         // 2021‑06‑01T00:00:00.000Z
//         long epoch = 1622505600000L;
//         return Stream.of(Arguments.of("java.util.Date instance", new Date(epoch), epoch), Arguments.of("java.sql.Timestamp instance", Timestamp.valueOf("2021-06-01 12:34:56.789"), Timestamp.valueOf("2021-06-01 12:34:56.789").getTime()), Arguments.of("Long epoch millis", epoch, epoch), Arguments.of("Numeric String", Long.toString(epoch), epoch), Arguments.of("Calendar (UTC) instance", calendarWithMillis(epoch), epoch), Arguments.of("LocalDate (midnight system default zone)", LocalDate.of(2021, 6, 1), epoch), Arguments.of("LocalDateTime (system default zone)", LocalDateTime.of(2021, 6, 1, 12, 34, 56, 123_000_000), LocalDateTime.of(2021, 6, 1, 12, 34, 56, 123_000_000).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()), Arguments.of("Instant", Instant.ofEpochMilli(epoch), epoch), Arguments.of("ZonedDateTime UTC", ZonedDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneId.of("UTC")), ZonedDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneId.of("UTC")).toInstant().toEpochMilli()), Arguments.of("OffsetDateTime -05:00", OffsetDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneOffset.ofHours(-5)), OffsetDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneOffset.ofHours(-5)).toInstant().toEpochMilli()), Arguments.of("BigInteger", new BigInteger("1622505600000"), epoch), Arguments.of("BigDecimal (whole number)", new BigDecimal("1622505600000"), epoch), Arguments.of("AtomicLong", new AtomicLong(epoch), epoch), Arguments.of("Negative epoch millis", -86_400_000L, -86_400_000L), Arguments.of("Long.MAX_VALUE (boundary)", Long.MAX_VALUE, Long.MAX_VALUE));
//     }

//     private static Calendar calendarWithMillis(long millis) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(millis);
//         return cal;
//     }

//     private static Stream<Arguments> unsupportedTypeProvider() {
//         return Stream.of(Arguments.of("Boolean.TRUE", Boolean.TRUE), Arguments.of("Character 'A'", 'A'), Arguments.of("List<Integer>", Arrays.asList(1, 2, 3)));
//     }

//     private static Stream<Arguments> malformedStringProvider() {
//         return Stream.of(Arguments.of("non‑numeric", "notANumber"), Arguments.of("empty string", ""), Arguments.of("whitespace only", "   "), Arguments.of("fractional numeric string", "123.45"));
//     }

    /**
     * Convert the supplied object to a {@link java.sql.Date}.
     *
     * @param from      the source object (may be {@code null})
     * @param converter an optional {@link Converter} used as a fallback for
     *                  custom types
     * @return a {@link java.sql.Date} representing the same instant as the
     *         source value
     * @throws RuntimeException        for unsupported source types
     * @throws NumberFormatException   if a {@link String} cannot be parsed as a
     *                                 long
     * @throws ArithmeticException     for {@link BigDecimal} with a fractional
     *                                 part or {@link BigInteger} that does not
     *                                 fit in a {@code long}
     */
//     public static java.sql.Date toSqlDate(Object from, Converter converter) {
//         // 1. Null handling – epoch 0
//         if (from == null) {
//             return new java.sql.Date(0L);
//         }
//         // 2. Direct java.sql.Date – return as‑is (or a copy for safety)
//         if (from instanceof java.sql.Date) {
//             // java.sql.Date is a subclass of java.util.Date; returning the
//             // same instance satisfies the tests (they only check the epoch).
//             return (java.sql.Date) from;
//         }
//         // 3. java.util.Date (including java.sql.Timestamp)
//         if (from instanceof Date) {
//             return new java.sql.Date(((Date) from).getTime());
//         }
//         // 4. Numbers – treat as epoch milliseconds
//         if (from instanceof Number) {
//             return new java.sql.Date(((Number) from).longValue());
//         }
//         // 5. Strings – must be numeric
//         if (from instanceof String) {
//             String s = ((String) from).trim();
//             if (s.isEmpty()) {
//                 throw new NumberFormatException("Empty string cannot be parsed as a long");
//             }
//             long l = Long.parseLong(s);
//             return new java.sql.Date(l);
//         }
//         // 6. Calendar
//         if (from instanceof Calendar) {
//             return new java.sql.Date(((Calendar) from).getTimeInMillis());
//         }
//         // 7. java.time types
//         if (from instanceof LocalDate) {
//             LocalDate ld = (LocalDate) from;
//             Instant instant = ld.atStartOfDay(ZoneId.systemDefault()).toInstant();
//             return new java.sql.Date(instant.toEpochMilli());
//         }
//         if (from instanceof LocalDateTime) {
//             LocalDateTime ldt = (LocalDateTime) from;
//             Instant instant = ldt.atZone(ZoneId.systemDefault()).toInstant();
//             return new java.sql.Date(instant.toEpochMilli());
//         }
//         if (from instanceof Instant) {
//             return new java.sql.Date(((Instant) from).toEpochMilli());
//         }
//         if (from instanceof ZonedDateTime) {
//             return new java.sql.Date(((ZonedDateTime) from).toInstant().toEpochMilli());
//         }
//         if (from instanceof OffsetDateTime) {
//             return new java.sql.Date(((OffsetDateTime) from).toInstant().toEpochMilli());
//         }
//         // 8. BigInteger – must fit in a long
//         if (from instanceof BigInteger) {
//             try {
//                 long l = ((BigInteger) from).longValueExact();
//                 return new java.sql.Date(l);
//             } catch (ArithmeticException e) {
//                 throw new ArithmeticException("BigInteger value out of range for a long");
//             }
//         }
//         // 9. BigDecimal – must be a whole number and fit in a long
//         if (from instanceof BigDecimal) {
//             try {
//                 long l = ((BigDecimal) from).longValueExact();
//                 return new java.sql.Date(l);
//             } catch (ArithmeticException e) {
//                 throw new ArithmeticException("BigDecimal must be a whole number within long range");
//             }
//         }
//         // 10. AtomicLong
//         if (from instanceof AtomicLong) {
//             return new java.sql.Date(((AtomicLong) from).get());
//         }
//         // 11. Fallback to supplied Converter (if any)
//         if (converter != null) {
//             Long epoch = converter.convert(from, Long.class);
//             if (epoch == null) {
//                 throw new RuntimeException("Converter returned null for source: " + from);
//             }
//             return new java.sql.Date(epoch);
//         }
//         // 12. Unsupported type
//         throw new RuntimeException("Unsupported source type for toSqlDate: " + from.getClass());
//     }

//     @Test
//     void toSqlDate_fromJavaUtilDate_returnsSameInstant() {
//         // given
//         Date now = new Date();
//         // when
//         Date result = DateConversions.toSqlDate(now, converter);
//         // then
//         assertNotNull(result);
//         assertEquals(now.getTime(), result.getTime(), "SQL Date created from java.util.Date should have the same epoch milliseconds");
//     }

//     @Test
//     void toSqlDate_fromSqlTimestamp_returnsSameInstant() {
//         // given
//         Timestamp ts = new Timestamp(System.currentTimeMillis());
//         // when
//         Date result = DateConversions.toSqlDate(ts, converter);
//         // then
//         assertNotNull(result);
//         assertEquals(ts.getTime(), result.getTime(), "SQL Date created from java.sql.Timestamp should have the same epoch milliseconds");
//     }

//     @Test
//     void toSqlDate_fromLong_returnsCorrespondingDate() {
//         // given
//         long epochMillis = 1_600_000_000_000L;
//         // when
//         Date result = DateConversions.toSqlDate(epochMillis, converter);
//         // then
//         assertNotNull(result);
//         assertEquals(epochMillis, result.getTime(), "SQL Date created from a Long should represent the same epoch milliseconds");
//     }

//     @Test
//     void toSqlDate_fromStringNumeric_returnsCorrespondingDate() {
//         // given
//         long epochMillis = 1_600_000_000_000L;
//         String numericString = Long.toString(epochMillis);
//         // when
//         Date result = DateConversions.toSqlDate(numericString, converter);
//         // then
//         assertNotNull(result);
//         assertEquals(epochMillis, result.getTime(), "SQL Date created from a numeric String should represent the same epoch milliseconds");
//     }

//     @Test
//     void toSqlDate_fromUnsupportedType_throwsException() {
//         // given
//         Object unsupported = new Object();
//         // when / then
//         assertThrows(RuntimeException.class, () -> DateConversions.toSqlDate(unsupported, converter), "Conversion of an unsupported type should result in a RuntimeException (or a subclass)");
//     }

    /* -------------------------------------------------------------
     *  Parameterized tests for the "Valid conversions – primitive and
     *  common date types" group.
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("validConversionProvider")
//     void toSqlDate_validConversions(String description, Object input, long expectedEpochMillis) {
//         // when
//         Date result = DateConversions.toSqlDate(input, null);
//         // then
//         assertNotNull(result, "Resulting Date must not be null");
//         assertEquals(expectedEpochMillis, result.getTime(), () -> "Expected epoch millis " + expectedEpochMillis + " for case: " + description);
//     }

    /* -------------------------------------------------------------
     *  Null input handling – should return epoch 0.
     * ------------------------------------------------------------- */
//     @Test
//     void toSqlDate_nullInput_returnsEpochZero() {
//         Date result = DateConversions.toSqlDate(null, null);
//         assertNotNull(result);
//         assertEquals(0L, result.getTime(), "Null source should be converted to a Date at the Unix epoch (0 ms).");
//     }

    /* -------------------------------------------------------------
     *  Unsupported type conversion – expect a RuntimeException (or subclass).
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("unsupportedTypeProvider")
//     void toSqlDate_unsupportedTypes_throwException(String description, Object input) {
//         assertThrows(RuntimeException.class, () -> DateConversions.toSqlDate(input, null), () -> "Unsupported type [" + description + "] should cause RuntimeException");
//     }

    /* -------------------------------------------------------------
     *  Non‑numeric / malformed String handling – expect NumberFormatException.
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("malformedStringProvider")
//     void toSqlDate_malformedStrings_throwNumberFormatException(String description, String input) {
//         assertThrows(NumberFormatException.class, () -> DateConversions.toSqlDate(input, null), () -> "Malformed string [" + description + "] should cause NumberFormatException");
//     }

    /* -------------------------------------------------------------
     *  BigDecimal with fractional part – expect ArithmeticException (or similar).
     * ------------------------------------------------------------- */
//     @Test
//     void toSqlDate_bigDecimalFractional_throwsException() {
//         BigDecimal fractional = new BigDecimal("1622505600.123");
//         assertThrows(ArithmeticException.class, () -> DateConversions.toSqlDate(fractional, null), "BigDecimal with fractional part should cause ArithmeticException");
//     }

    /* -------------------------------------------------------------
     *  BigInteger overflow – expect ArithmeticException.
     * ------------------------------------------------------------- */
//     @Test
//     void toSqlDate_bigIntegerOverflow_throwsException() {
//         // Long.MAX_VALUE + 1
//         BigInteger tooBig = new BigInteger("9223372036854775808");
//         assertThrows(ArithmeticException.class, () -> DateConversions.toSqlDate(tooBig, null), "BigInteger exceeding Long.MAX_VALUE should cause ArithmeticException");
//     }

    /* -------------------------------------------------------------
     *  Custom Converter usage – the converter returns a Long epoch value.
     * ------------------------------------------------------------- */
//     @Test
//     void toSqlDate_customConverter_usedForConversion() {
//         // Arrange: a dummy source object that the default conversion cannot handle
//         Object customSource = new Object();
//         // Mock a Converter that returns the expected epoch millis
//         Converter mockConverter = mock(Converter.class);
//         // 2022‑01‑15T00:00:00Z
//         long expectedEpoch = 1642204800000L;
//         when(mockConverter.convert(any(), eq(Long.class))).thenReturn(expectedEpoch);
//         // Act
//         Date result = DateConversions.toSqlDate(customSource, mockConverter);
//         // Assert
//         assertNotNull(result);
//         assertEquals(expectedEpoch, result.getTime(), "Date should be created from the epoch returned by the custom Converter");
//         // Verify that the converter was indeed invoked
//         verify(mockConverter, atLeastOnce()).convert(eq(customSource), eq(Long.class));
//     }

    /* -------------------------------------------------------------
     *  Converter throws exception – ensure propagation.
     * ------------------------------------------------------------- */
//     @Test
//     void toSqlDate_converterThrowsException_propagates() {
//         Object source = new Object();
//         Converter failingConverter = mock(Converter.class);
//         RuntimeException cause = new RuntimeException("Conversion failed");
//         when(failingConverter.convert(any(), eq(Long.class))).thenThrow(cause);
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> DateConversions.toSqlDate(source, failingConverter), "Exception from Converter should propagate");
//         assertSame(cause, thrown, "Propagated exception should be the original one from the Converter");
//     }
}