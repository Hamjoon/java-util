package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class StringConversions_toSqlDate_Test {

    /**
     * The Converter instance used for all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter needs a ConverterOptions instance.  We mock it because
        // the conversion logic exercised here does not depend on any overrides.
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        converter = new Converter(mockOptions);
    }

    static Stream<Arguments> validConversionProvider() {
        return Stream.of(// instant with UTC zone
        Arguments.of("2023-03-25T10:15:30Z", 1679748930000L), // timestamp with milliseconds
        Arguments.of("2022-12-31T23:59:59.123Z", 1672531199123L), // plain instant (epoch zero)
        Arguments.of("1970-01-01T00:00:00Z", 0L), // leap‑year date‑time
        Arguments.of("2000-02-29T12:00:00Z", 951825600000L), // local date‑time interpreted as UTC (the library treats the string as an instant)
        Arguments.of("2021-07-04T15:30:45Z", 1625412645000L), // date‑only (treated as start of day UTC)
        Arguments.of("2020-01-01", 1577836800000L), // zoned date‑time with offset
        Arguments.of("2023-05-01T08:00:00-04:00[America/New_York]", ZonedDateTime.parse("2023-05-01T08:00:00-04:00[America/New_York]").toInstant().toEpochMilli()), // offset date‑time
        Arguments.of("2023-05-01T08:00:00+02:00", OffsetDateTime.parse("2023-05-01T08:00:00+02:00").toInstant().toEpochMilli()), // ISO‑8601 instant without explicit 'Z' (treated as UTC)
        Arguments.of("2021-12-31T23:59:59Z", 1640995199000L));
    }

    static Stream<Arguments> nullResultProvider() {
        return Stream.of(Arguments.of((Object) null));
    }

    static Stream<Arguments> exceptionProvider() {
        return Stream.of(// malformed ISO‑8601 strings
        Arguments.of("2021-13-40T25:61:61Z", IllegalArgumentException.class), Arguments.of("just some random text", IllegalArgumentException.class), // unsupported timezone offset
        Arguments.of("2021-12-31T23:59:59+25:00", IllegalArgumentException.class), // arbitrary non‑String objects
        Arguments.of(new Object(), IllegalArgumentException.class), Arguments.of(Arrays.asList(1, 2, 3), IllegalArgumentException.class));
    }

    /**
     * Verify that a java.util.Date is correctly converted to a java.sql.Date
     * (represented here as java.util.Date because the method returns java.util.Date).
     */
    @Test
    void toSqlDate_fromDate_returnsEquivalentDate() {
        long now = System.currentTimeMillis();
        Date source = new Date(now);
        Date result = StringConversions.toSqlDate(source, converter);
        assertNotNull(result, "Result should not be null for a non‑null source");
        assertEquals(now, result.getTime(), "The resulting Date should have the same epoch millisecond as the source");
        assertNotSame(source, result, "Result should be a new Date instance, not the original");
    }

    /**
     * Verify that an {@link java.time.Instant} is correctly converted to a Date.
     */
    @Test
    void toSqlDate_fromInstant_returnsEquivalentDate() {
        Instant instant = Instant.now();
        long epochMilli = instant.toEpochMilli();
        Date result = StringConversions.toSqlDate(instant, converter);
        assertNotNull(result, "Result should not be null for a non‑null Instant");
        assertEquals(epochMilli, result.getTime(), "The resulting Date should represent the same instant in milliseconds");
    }

    /**
     * Verify that a null source yields a null result.
     */
    @Test
    void toSqlDate_nullInput_returnsNull() {
        Date result = StringConversions.toSqlDate(null, converter);
        assertNull(result, "Result should be null when the source value is null");
    }

    /**
     * Verify that an unsupported type (e.g., a plain String that cannot be parsed)
     * results in a null Date, because {@code toInstant} returns null for it.
     */
    @Test
    void toSqlDate_unsupportedType_returnsNull() {
        // given
        String unsupported = "not-a-date";
        // when
        Date result = StringConversions.toSqlDate(unsupported, converter);
        // then
        // The conversion library returns null for unparseable strings.
        assertNull(result, "Result should be null for an unsupported conversion source");
    }

    /**
     * Successful conversions where the expected result is a non‑null Date
     * with a specific epoch‑millisecond value.
     */
    @ParameterizedTest(name = "{index}: from={0} ⇒ epoch={1}")
    @MethodSource("validConversionProvider")
    void toSqlDate_validConversions(Object from, long expectedEpoch) {
        Date result = StringConversions.toSqlDate(from, converter);
        assertNotNull(result, "Result should not be null for valid input");
        assertEquals(expectedEpoch, result.getTime(), () -> "Unexpected epoch milliseconds for input: " + from);
    }

    /**
     * Inputs that should result in a {@code null} return value.
     */
    @ParameterizedTest(name = "{index}: from={0} ⇒ null")
    @MethodSource("nullResultProvider")
    void toSqlDate_nullResult(Object from) {
        Date result = StringConversions.toSqlDate(from, converter);
        assertNull(result, "Result should be null for input: " + from);
    }

    /**
     * Inputs that are expected to cause a specific exception to be thrown.
     */
    @ParameterizedTest(name = "{index}: from={0} throws {1}")
    @MethodSource("exceptionProvider")
    void toSqlDate_expectedExceptions(Object from, Class<? extends Throwable> expected) {
        assertThrows(expected, () -> StringConversions.toSqlDate(from, converter), () -> "Expected " + expected.getSimpleName() + " for input: " + from);
    }

    /**
     * Verify that a Converter that throws a {@code RuntimeException}
     * during conversion propagates the exception out of {@code toSqlDate}.
     */
    @Test
    void toSqlDate_converterThrowsRuntimeException_propagates() {
        Converter faulty = mock(Converter.class);
        // Use lenient stubbing so Mockito does not complain about “unnecessary stubbing”.
        lenient().doThrow(new RuntimeException("converter failure")).when(faulty).convert(any(), any());
        assertThrows(RuntimeException.class, () -> StringConversions.toSqlDate("2021-12-31T23:59:59Z", faulty), "RuntimeException from the faulty Converter should propagate");
    }

    /**
     * Verify that an unsupported {@link String} returns {@code null}.
     */
    @Test
    void toSqlDate_unsupportedString_returnsNull() {
        Date result = StringConversions.toSqlDate("not-a-date", converter);
        assertNull(result, "Result should be null for an unparseable string");
    }
}
