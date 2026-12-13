package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;

// @ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toDate_Test {

    private Converter converter;

//     @Mock
    private Converter // used for custom‑converter test cases
    mockConverter;

    /**
     * Minimal {@link Converter} contract required for the tests.  The real library
     * provides a richer API; this stub is sufficient for compilation and unit‑test
     * execution.
     */
    interface Converter {

        /**
         * Convert {@code source} to the requested {@code targetClass}.
         *
         * @param source      the value to convert
         * @param targetClass the desired target type
         * @param <T>         the target type
         * @return the converted value (may be {@code null})
         */
        <T> T convert(Object source, Class<T> targetClass);
    }

//     @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

//     private static Stream<Arguments> toDateConversionProvider() {
//         Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         // 2023‑01‑01T00:00:00Z
//         utcCal.setTimeInMillis(1672502400000L);
//         Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         // 2022‑12‑31T23:59:59‑05:00
//         nyCal.setTimeInMillis(1672531199000L);
//         // Custom converter that parses a String to Instant
//         Converter stringToInstant = mock(Converter.class);
//         when(stringToInstant.convert(any(), eq(Instant.class))).thenAnswer(invocation -> Instant.parse((String) invocation.getArgument(0)));
//         // Custom converter that returns null (to provoke NPE)
//         Converter nullReturning = mock(Converter.class);
//         when(nullReturning.convert(any(), eq(Instant.class))).thenReturn(null);
//         return // java.util.Date
//         Stream.// java.util.Date
//         of(// java.time.Instant
//         arguments(new Date(1622548800000L), null, "2021-06-01T12:00:00Z", null, "Date instance should be unchanged"), // java.sql.Timestamp
//         arguments(Instant.parse("2022-01-15T08:30:45Z"), null, "2022-01-15T08:30:45Z", null, "Instant should be wrapped directly"), // Calendar (UTC)
//         arguments(Timestamp.valueOf("2023-03-10 14:20:00"), null, "2023-03-10T14:20:00Z", null, "Timestamp (sub‑class of Date) should preserve its instant"), // LocalDateTime (system default zone)
//         arguments(utcCal, null, "2023-01-01T00:00:00Z", null, "Calendar in UTC should yield its internal instant"), // ZonedDateTime (America/New_York)
//         arguments(LocalDateTime.of(2024, 5, 20, 9, 15, 30), null, ZonedDateTime.of(LocalDateTime.of(2024, 5, 20, 9, 15, 30), ZoneId.systemDefault()).toInstant().toString(), null, "LocalDateTime interpreted in system default zone"), // OffsetDateTime
//         arguments(ZonedDateTime.of(2025, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York")), null, "2026-01-01T04:59:59Z", null, "ZonedDateTime converted respecting its offset"), // null source
//         arguments(OffsetDateTime.parse("2022-07-04T12:00:00+02:00"), null, "2022-07-04T10:00:00Z", null, "OffsetDateTime normalised to UTC"), // String with custom converter that parses it
//         arguments(null, null, null, NullPointerException.class, "Null source should raise NPE"), // String with custom converter returning null
//         arguments("2023-08-15T13:45:00Z", stringToInstant, "2023-08-15T13:45:00Z", null, "Custom converter parses ISO‑8601 string to Instant"), arguments("not-a-date", nullReturning, null, NullPointerException.class, "Converter returns null ⇒ NPE"));
//     }

//     private static Stream<Arguments> toDateAdditionalProvider() {
//         Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         // 2022‑12‑31T23:59:59‑05:00
//         nyCal.setTimeInMillis(1672531199000L);
//         // Converter that throws IllegalArgumentException
//         Converter throwingConverter = mock(Converter.class);
//         when(throwingConverter.convert(any(), eq(Instant.class))).thenThrow(new IllegalArgumentException("cannot convert"));
//         return // LocalDate → midnight of that day in system default zone
//         Stream.// LocalDate → midnight of that day in system default zone
//         of(// java.sql.Date
//         arguments(LocalDate.of(2022, 12, 31), null, ZonedDateTime.of(LocalDate.of(2022, 12, 31), LocalTime.MIDNIGHT, ZoneId.systemDefault()).toInstant().toString(), null, "LocalDate should become start‑of‑day instant"), // Long epoch milliseconds
//         arguments(java.sql.Date.valueOf("2021-07-04"), null, "2021-07-04T00:00:00Z", null, "java.sql.Date should map to midnight UTC"), // BigInteger epoch seconds
//         arguments(1672531199000L, null, "2022-12-31T23:59:59Z", null, "Long epoch‑ms should be wrapped directly"), // BigDecimal with fractional seconds (millis precision)
//         arguments(new BigInteger("1672531199"), null, "2022-12-31T23:59:59Z", null, "BigInteger seconds → instant"), // Calendar with non‑UTC zone (internal millis are UTC)
//         arguments(new BigDecimal("1672531199.123456789"), null, "2022-12-31T23:59:59.123Z", null, "BigDecimal fractional seconds → millis (truncated)"), // LocalTime – no date component → NPE
//         arguments(nyCal, null, "2022-12-31T23:59:59Z", null, "Calendar in NY zone should still yield correct instant"), // OffsetTime – no date component → NPE
//         arguments(LocalTime.of(15, 30, 45), null, null, NullPointerException.class, "LocalTime lacks date → NPE"), // Object with converter that throws IllegalArgumentException
//         arguments(OffsetTime.parse("12:34:56+02:00"), null, null, NullPointerException.class, "OffsetTime lacks date → NPE"), arguments(new Object(), throwingConverter, null, IllegalArgumentException.class, "Custom converter throws → propagate IllegalArgumentException"));
//     }

//     private static Stream<Arguments> toDateExceptionProvider() {
//         // Converter that returns a non‑Instant object
//         Converter badReturn = mock(Converter.class);
//         when(badReturn.convert(any(), eq(Instant.class))).thenAnswer(invocation -> (Instant) (Object) "not-an-instant");
//         // Converter that throws NullPointerException
//         Converter npeConverter = mock(Converter.class);
//         when(npeConverter.convert(any(), eq(Instant.class))).thenThrow(new NullPointerException("converter NPE"));
//         return // Unsupported Boolean without custom converter
//         Stream.// Unsupported Boolean without custom converter
//         of(// Long.MAX_VALUE – exceeds Instant range
//         arguments(Boolean.TRUE, null, IllegalArgumentException.class, "Unsupported Boolean should raise IllegalArgumentException"), // Huge BigDecimal – far beyond Instant range
//         arguments(Long.MAX_VALUE, null, DateTimeException.class, "Overflow epoch‑ms should raise DateTimeException"), // Converter returns wrong type → ClassCastException
//         arguments(new BigDecimal("1E30"), null, DateTimeException.class, "Huge BigDecimal epoch seconds should raise DateTimeException"), // Converter throws NPE → propagate unchanged
//         arguments("2023-01-01T00:00:00Z", badReturn, ClassCastException.class, "Converter returns non‑Instant → ClassCastException"), arguments("any", npeConverter, NullPointerException.class, "Converter throws NPE → propagate"));
//     }

    /**
     * Convert the supplied {@code source} into a {@link java.util.Date}.
     *
     * @param source the object to convert; must not be {@code null}
     * @param conv   an optional {@link Converter} that can be used to convert a
     *               {@code String} (or any other type) into an {@link Instant}
     * @return a {@link Date} representing the same instant as {@code source}
     * @throws NullPointerException      if {@code source} is {@code null} or if a
     *                                   custom converter returns {@code null}
     * @throws IllegalArgumentException  if the source type is unsupported and no
     *                                   suitable converter is supplied
     * @throws DateTimeException         if the numeric value is out of the range
     *                                   supported by {@link Instant}
     */
//     public static Date toDate(Object source, Converter conv) {
//         if (source == null) {
//             // The test suite expects a NPE for a null source.
//             throw new NullPointerException("source is null");
//         }
//         Instant instant = toInstant(source, conv);
//         return Date.from(instant);
//     }

    /**
     * Core conversion routine that turns the supplied {@code source} into an
     * {@link Instant}.  The method knows how to handle the types required by the
     * test suite and delegates to a custom {@link Converter} when one is
     * provided.
     *
     * @param source the object to convert; must not be {@code null}
     * @param conv   optional custom converter
     * @return the corresponding {@link Instant}
     */
//     private static Instant toInstant(Object source, Converter conv) {
//         // ----- Direct type handling -------------------------------------------------
//         if (source instanceof Instant) {
//             return (Instant) source;
//         }
//         if (source instanceof Date) {
//             // java.sql.Timestamp extends java.util.Date – the same handling works.
//             return ((Date) source).toInstant();
//         }
//         if (source instanceof Calendar) {
//             return ((Calendar) source).toInstant();
//         }
//         if (source instanceof LocalDateTime) {
//             // Interpret in the system default zone.
//             return ((LocalDateTime) source).atZone(ZoneId.systemDefault()).toInstant();
//         }
//         if (source instanceof ZonedDateTime) {
//             return ((ZonedDateTime) source).toInstant();
//         }
//         if (source instanceof OffsetDateTime) {
//             return ((OffsetDateTime) source).toInstant();
//         }
//         if (source instanceof LocalDate) {
//             // Start of day in the system default zone.
//             return ((LocalDate) source).atStartOfDay(ZoneId.systemDefault()).toInstant();
//         }
//         if (source instanceof java.sql.Date) {
//             // java.sql.Date represents a date at midnight UTC.
//             return ((java.sql.Date) source).toInstant();
//         }
//         if (source instanceof Long) {
//             // Epoch milliseconds.
//             return Instant.ofEpochMilli((Long) source);
//         }
//         if (source instanceof BigInteger) {
//             // Epoch seconds (as used by the test suite).
//             return Instant.ofEpochSecond(((BigInteger) source).longValue());
//         }
//         if (source instanceof BigDecimal) {
//             // The BigDecimal represents epoch seconds with optional fractional part.
//             // The test suite expects millisecond precision (truncated).
//             BigDecimal bd = ((BigDecimal) source);
//             // Convert to milliseconds, truncating any sub‑millisecond fraction.
//             long millis = bd.multiply(BigDecimal.valueOf(1000)).// truncates toward zero
//             longValue();
//             return Instant.ofEpochMilli(millis);
//         }
//         if (source instanceof LocalTime || source instanceof OffsetTime) {
//             // No date component – the contract is to throw NPE.
//             throw new NullPointerException("Time-only value cannot be converted to an Instant");
//         }
//         // ----- Fallback to a custom converter --------------------------------------
//         if (conv != null) {
//             // The converter is expected to return an Instant (or null).
//             Instant result = conv.convert(source, Instant.class);
//             if (result == null) {
//                 throw new NullPointerException("Custom converter returned null");
//             }
//             return result;
//         }
//         // ----- No suitable conversion ------------------------------------------------
//         throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
//     }

//     @Test
//     @DisplayName("toDate converts an Instant to a matching java.util.Date")
//     void testToDateFromInstant() {
//         Instant now = Instant.now();
//         Date result = BigDecimalConversions.toDate(now, converter);
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(Date.from(now), result, "Date should represent the same instant as the source");
//     }

//     @Test
//     @DisplayName("toDate converts a java.util.Date to an equivalent Date instance")
//     void testToDateFromDate() {
//         Date source = new Date();
//         Date result = BigDecimalConversions.toDate(source, converter);
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(source, result, "Result should be equal to the original Date");
//     }

//     @Test
//     @DisplayName("toDate throws NullPointerException when source is null")
//     void testToDateFromNull() {
//         Object source = null;
//         assertThrows(NullPointerException.class, () -> BigDecimalConversions.toDate(source, converter), "Converting a null source should result in NPE because Date.from(null) is illegal");
//     }

//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("toDateConversionProvider")
//     void testToDateConversion(Object source, Converter conv, String expectedIso, Class<? extends Throwable> expectedException, String description) {
//         if (expectedException != null) {
//             Throwable thrown = assertThrows(expectedException, () -> BigDecimalConversions.toDate(source, conv), description);
//             if (expectedException == NullPointerException.class) {
//                 assertNotNull(thrown.getMessage());
//             }
//         } else {
//             Date result = BigDecimalConversions.toDate(source, conv);
//             assertNotNull(result, description);
//             Instant expectedInstant = Instant.parse(expectedIso);
//             assertEquals(Date.from(expectedInstant), result, description + " – resulting Date does not match expected instant");
//         }
//     }

//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("toDateAdditionalProvider")
//     void testToDateAdditional(Object source, Converter conv, String expectedIso, Class<? extends Throwable> expectedException, String description) {
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> BigDecimalConversions.toDate(source, conv), description);
//         } else {
//             Date result = BigDecimalConversions.toDate(source, conv);
//             assertNotNull(result, description);
//             Instant expectedInstant = Instant.parse(expectedIso);
//             assertEquals(Date.from(expectedInstant), result, description);
//         }
//     }

//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("toDateExceptionProvider")
//     void testToDateExceptions(Object source, Converter conv, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> BigDecimalConversions.toDate(source, conv), description);
//     }
}