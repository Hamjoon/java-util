package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toDate_Test {

    private static Converter converter;

    /**
     * Simple holder for a test case's inputs and expected outcome.
     */
    private static final class ArgumentsHolder {

        final Object from;

        // may be null
        final Converter customConverter;

        final Date expected;

        final String description;

        ArgumentsHolder(Object from, Converter customConverter, Date expected, String description) {
            this.from = from;
            this.customConverter = customConverter;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release shared resources if any (none for this test).
        converter = null;
    }

    /**
     * Provides arguments for the "Valid Conversions" parameterized test.
     */
    private static Stream<ArgumentsHolder> validConversionProvider() {
        return Stream.of(// java.util.Date – should be returned unchanged (same instant)
        new ArgumentsHolder(new Date(1672578896000L), null, new Date(1672578896000L), "Date instance"), // java.time.Instant – direct mapping
        new ArgumentsHolder(Instant.ofEpochMilli(1672578896000L), null, new Date(1672578896000L), "Instant instance"), // java.sql.Timestamp – same instant as the Timestamp
        new ArgumentsHolder(Timestamp.valueOf("2023-01-01 12:34:56.000"), null, new Date(1672578896000L), "Timestamp instance"), // LocalDateTime – interpreted in the system default zone
        new ArgumentsHolder(LocalDateTime.of(2023, 1, 1, 12, 34, 56), null, Date.from(LocalDateTime.of(2023, 1, 1, 12, 34, 56).atZone(ZoneId.systemDefault()).toInstant()), "LocalDateTime in default zone"), // ZonedDateTime with UTC – instant is unchanged
        new ArgumentsHolder(ZonedDateTime.of(2023, 1, 1, 12, 34, 56, 0, ZoneOffset.UTC), null, new Date(1672578896000L), "ZonedDateTime UTC"), // Long epoch‑millis – interpreted as an instant
        new ArgumentsHolder(Long.valueOf(1672578896000L), null, new Date(1672578896000L), "Long epoch millis"), // BigDecimal seconds with fraction – seconds + nanos
        new ArgumentsHolder(new BigDecimal("1672578896.123"), null, new Date(1672578896123L), "BigDecimal seconds with fraction"), // ISO‑8601 string – parsed to an Instant
        new ArgumentsHolder("2023-01-01T12:34:56Z", null, new Date(1672578896000L), "ISO‑8601 string with Z"));
    }

    /**
     * Provides arguments for the "Numeric Edge Cases" parameterized test.
     */
    private static Stream<ArgumentsHolder> numericEdgeProvider() {
        return Stream.of(// Zero epoch millis
        new ArgumentsHolder(Long.valueOf(0L), null, new Date(0L), "Zero epoch millis"), // Integral seconds as BigDecimal
        new ArgumentsHolder(new BigDecimal("1672578896"), null, new Date(1672578896000L), "BigDecimal integral seconds"), // Negative fractional seconds
        new ArgumentsHolder(new BigDecimal("-1.5"), null, new Date(-1500L), "Negative fractional seconds"), // BigInteger interpreted as epoch millis
        new ArgumentsHolder(new BigInteger("1672578896000"), null, new Date(1672578896000L), "BigInteger epoch millis"));
    }

    /**
     * Provides arguments for the "Temporal Types (non‑String, non‑numeric)" parameterized test.
     */
    private static Stream<ArgumentsHolder> temporalTypesProvider() {
        return Stream.of(// ZonedDateTime in America/New_York (UTC‑05:00)
        new ArgumentsHolder(ZonedDateTime.of(2023, 1, 1, 12, 34, 56, 0, ZoneId.of("America/New_York")), null, new Date(1672596896000L), "ZonedDateTime America/New_York"), // OffsetDateTime +02:00
        new ArgumentsHolder(OffsetDateTime.parse("2023-01-01T12:34:56+02:00"), null, new Date(1672571696000L), "OffsetDateTime +02:00"), // LocalDate – midnight in default zone
        new ArgumentsHolder(LocalDate.of(2023, 1, 1), null, Date.from(LocalDate.of(2023, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()), "LocalDate midnight default zone"), // LocalTime – today at given time in default zone
        new ArgumentsHolder(LocalTime.of(12, 34, 56), null, Date.from(LocalDate.now().atTime(12, 34, 56).atZone(ZoneId.systemDefault()).toInstant()), "LocalTime combined with today default zone"), // Calendar instance
        new ArgumentsHolder(createCalendar(1672578896000L), null, new Date(1672578896000L), "Calendar instance"));
    }

    /**
     * Provides arguments for the "String Formats" parameterized test.
     */
    private static Stream<ArgumentsHolder> stringFormatsProvider() {
        return Stream.of(// Date‑only ISO string
        new ArgumentsHolder("2023-01-01", null, Date.from(LocalDate.of(2023, 1, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()), "Date‑only string"), // Full ISO‑8601 with offset and fractional seconds
        new ArgumentsHolder("2023-01-01T12:34:56.123+01:00", null, // 2023‑01‑01T11:34:56.123Z
        new Date(1672575296123L), "ISO‑8601 with offset and fraction"));
    }

    /**
     * Helper to create a Calendar set to a specific epoch‑millis.
     */
    private static Calendar createCalendar(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    @Test
    void toDate_fromZeroBigDecimal_returnsEpoch() {
        // given
        BigDecimal zero = BigDecimal.ZERO;
        // when
        Date result = BigDecimalConversions.toDate(zero, converter);
        // then
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(0L, result.getTime(), "Zero BigDecimal should map to the epoch (1970‑01‑01T00:00:00Z)");
    }

    @Test
    void toDate_fromFractionalBigDecimal_returnsCorrectMillis() {
        // given
        // 1.5 seconds = 1500 milliseconds since epoch
        BigDecimal oneAndHalf = BigDecimal.valueOf(1.5);
        // when
        Date result = BigDecimalConversions.toDate(oneAndHalf, converter);
        // then
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(1500L, result.getTime(), "1.5 seconds should be converted to 1500 milliseconds since epoch");
    }

    @Test
    void toDate_fromNegativeBigDecimal_returnsPreEpochDate() {
        // given
        // -2.25 seconds = -2250 milliseconds relative to epoch
        BigDecimal negative = BigDecimal.valueOf(-2.25);
        // when
        Date result = BigDecimalConversions.toDate(negative, converter);
        // then
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(-2250L, result.getTime(), "Negative BigDecimal should produce a Date before the epoch");
    }

    @Test
    void toDate_fromNull_returnsNull() {
        // given
        Object from = null;
        // when
        Date result = BigDecimalConversions.toDate(from, converter);
        // then
        assertNull(result, "Converting null should return null");
    }

    @Test
    void toDate_fromBigDecimalWithNanosecondPrecision() {
        // given
        // 0.000000123 seconds = 123 nanoseconds = 0 milliseconds (Date has millisecond precision)
        BigDecimal nanosOnly = new BigDecimal("0.000000123");
        // when
        Date result = BigDecimalConversions.toDate(nanosOnly, converter);
        // then
        assertNotNull(result, "Resulting Date should not be null");
        // Date rounds/truncates to milliseconds, so expected time is 0.
        assertEquals(0L, result.getTime(), "Sub‑millisecond values should be truncated to 0 milliseconds");
    }

    @ParameterizedTest(name = "[{index}] Valid conversion – {0.description}")
    @MethodSource("validConversionProvider")
    void toDate_validConversions(ArgumentsHolder holder) {
        Date actual = BigDecimalConversions.toDate(holder.from, converter);
        assertNotNull(actual, holder.description);
        assertEquals(holder.expected.getTime(), actual.getTime(), holder.description);
    }

    @ParameterizedTest(name = "[{index}] Numeric edge – {0.description}")
    @MethodSource("numericEdgeProvider")
    void toDate_numericEdgeCases(ArgumentsHolder holder) {
        Date actual = BigDecimalConversions.toDate(holder.from, converter);
        assertNotNull(actual, holder.description);
        assertEquals(holder.expected.getTime(), actual.getTime(), holder.description);
    }

    @ParameterizedTest(name = "[{index}] Temporal type – {0.description}")
    @MethodSource("temporalTypesProvider")
    void toDate_temporalTypes(ArgumentsHolder holder) {
        Date actual = BigDecimalConversions.toDate(holder.from, converter);
        assertNotNull(actual, holder.description);
        assertEquals(holder.expected.getTime(), actual.getTime(), holder.description);
    }

    @ParameterizedTest(name = "[{index}] String format – {0.description}")
    @MethodSource("stringFormatsProvider")
    void toDate_stringFormats(ArgumentsHolder holder) {
        Date actual = BigDecimalConversions.toDate(holder.from, converter);
        assertNotNull(actual, holder.description);
        assertEquals(holder.expected.getTime(), actual.getTime(), holder.description);
    }

    @Test
    void toDate_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toDate(null, converter), "Passing a null source object should result in NullPointerException");
    }

    @Test
    void toDate_unsupportedBoolean_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toDate(Boolean.TRUE, converter), "Boolean is not a supported temporal source");
    }

    @Test
    void toDate_unsupportedDuration_throwsIllegalArgumentException() {
        Duration duration = Duration.ofSeconds(10);
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toDate(duration, converter), "Duration objects are not convertible to an instant");
    }

    @Test
    void toDate_malformedString_throwsDateTimeParseException() {
        String bad = "invalid-date-string";
        assertThrows(DateTimeParseException.class, () -> BigDecimalConversions.toDate(bad, converter), "Malformed ISO‑8601 string should propagate DateTimeParseException");
    }

    @Test
    void toDate_unsupportedObject_throwsIllegalArgumentException() {
        Object obj = new Object();
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toDate(obj, converter), "Unsupported object type should cause IllegalArgumentException");
    }

    @Test
    void toDate_withCustomConverter_delegatesAndUsesReturnedInstant() {
        // Arrange: mock a Converter that returns a fixed Instant for any input.
        Converter mockConverter = Mockito.mock(Converter.class);
        Instant fixedInstant = Instant.ofEpochMilli(1_234_567_890L);
        // Stub the convert method to return the fixed instant.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Instant.class))).thenReturn(fixedInstant);
        // Act
        Date result = BigDecimalConversions.toDate("any-value", mockConverter);
        // Assert
        assertNotNull(result, "Result should not be null when using a custom converter");
        assertEquals(fixedInstant.toEpochMilli(), result.getTime(), "Date should reflect the Instant returned by the custom converter");
        // Verify that the converter was indeed consulted.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(Mockito.any(), Mockito.eq(Instant.class));
    }
}