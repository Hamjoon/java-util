package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link BigIntegerConversions#toOffsetDateTime(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toOffsetDateTime_Test {

    /**
     * Mocked static scope for {@link BigIntegerConversions}
     */
    private MockedStatic<BigIntegerConversions> mockedStatic;

    /**
     * Mocked {@link Converter} – the real implementation isn’t needed for this test
     */
    @Mock
    private Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Force the JVM default zone to UTC so that “system default zone” assumptions in the test data hold.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    void setupBeforeEach() {
        mockedStatic = mockStatic(BigIntegerConversions.class);
    }

    @AfterEach
    void teardownAfterEach() {
        if (mockedStatic != null) {
            mockedStatic.close();
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Data providers                                                       */
    /* --------------------------------------------------------------------- */

//     private static Stream<Arguments> successfulConversionProvider() {
//         return Stream.of(
//                 Arguments.of(ZonedDateTime.parse("2023-03-15T10:15:30+02:00[Europe/Paris]"),
//                         "2023-03-15T10:15:30+02:00",
//                         "ZonedDateTime input should keep the same instant and offset"),
//                 Arguments.of(OffsetDateTime.parse("2022-12-01T08:45:00-05:00"),
//                         "2022-12-01T08:45:00-05:00",
//                         "OffsetDateTime input should be unchanged"),
//                 Arguments.of(Instant.parse("2021-07-20T12:00:00Z"),
//                         "2021-07-20T12:00:00Z",
//                         "Instant should be converted to UTC OffsetDateTime"),
//                 Arguments.of(new Date(Instant.parse("2020-01-01T00:00:00Z").toEpochMilli()),
//                         "2020-01-01T00:00:00Z",
//                         "java.util.Date interpreted as UTC"),
//                 Arguments.of(LocalDateTime.parse("2024-05-10T14:30:00"),
//                         "2024-05-10T14:30:00Z",
//                         "LocalDateTime treated as UTC in test environment"),
//                 Arguments.of("2023-08-25T16:45:00+03:00",
//                         "2023-08-25T16:45:00+03:00",
//                         "ISO‑8601 string with offset should be parsed unchanged"),
//                 Arguments.of(Timestamp.valueOf("2022-11-30 09:15:00"),
//                         "2022-11-30T09:15:00Z",
//                         "SQL Timestamp converted via UTC"),
//                 Arguments.of(calendarOf(2025, Calendar.JANUARY, 1, 0, 0, 0,
//                         TimeZone.getTimeZone("America/New_York")),
//                         "2025-01-01T00:00:00-05:00",
//                         "Calendar in New York should preserve -05:00 offset"),
//                 Arguments.of(LocalDate.parse("2022-12-31"),
//                         "2022-12-31T00:00:00Z",
//                         "LocalDate interpreted as start of day UTC"),
//                 Arguments.of(java.sql.Date.valueOf("2021-04-15"),
//                         "2021-04-15T00:00:00Z",
//                         "java.sql.Date treated as midnight UTC"),
//                 Arguments.of(ZonedDateTime.parse("2023-06-01T12:00:00-07:00[America/Los_Angeles]"),
//                         "2023-06-01T12:00:00-07:00",
//                         "ZonedDateTime with specific zone preserves offset"),
//                 Arguments.of(OffsetDateTime.parse("2023-01-01T10:15:30.123456789+02:00"),
//                         "2023-01-01T10:15:30.123456789+02:00",
//                         "OffsetDateTime with nanosecond precision unchanged"),
//                 Arguments.of(calendarOf(2024, Calendar.FEBRUARY, 29, 23, 59, 59,
//                         TimeZone.getTimeZone("UTC")),
//                         "2024-02-29T23:59:59Z",
//                         "UTC Calendar on leap day"),
//                 Arguments.of(Instant.ofEpochSecond(-86400),
//                         "1969-12-31T00:00:00Z",
//                         "Instant before Unix epoch"),
//                 Arguments.of("2023-04-05T10:00:00+05:30[Asia/Kolkata]",
//                         "2023-04-05T10:00:00+05:30",
//                         "Full ISO‑8601 string with zone ID – zone part ignored")
//         );
//     }

    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(
                Arguments.of(null, NullPointerException.class,
                        "Null source should trigger NullPointerException"),
                Arguments.of(BigInteger.valueOf(12345), IllegalArgumentException.class,
                        "Unsupported BigInteger type should trigger IllegalArgumentException"),
                Arguments.of("not-a-date", DateTimeParseException.class,
                        "Malformed date string should cause DateTimeParseException"),
                Arguments.of(LocalTime.parse("13:45:20"), IllegalArgumentException.class,
                        "LocalTime without date should cause IllegalArgumentException"),
                Arguments.of(Duration.ofHours(5), IllegalArgumentException.class,
                        "Duration cannot be converted to a date‑time"),
                Arguments.of(UUID.randomUUID(), IllegalArgumentException.class,
                        "UUID is not a temporal type"),
                Arguments.of(ZoneId.of("Europe/Paris"), IllegalArgumentException.class,
                        "ZoneId is unsupported for date‑time conversion"),
                Arguments.of(OffsetTime.parse("10:15:30+02:00"), IllegalArgumentException.class,
                        "OffsetTime lacks a date component"),
                Arguments.of(Period.ofDays(5), IllegalArgumentException.class,
                        "Period is not a temporal instant"),
                Arguments.of(Long.valueOf(1627846260000L), IllegalArgumentException.class,
                        "Plain Long epoch‑millis is unsupported"),
                Arguments.of("2023-02-30T10:00:00Z", DateTimeParseException.class,
                        "Invalid calendar date should cause DateTimeParseException"),
                Arguments.of("", DateTimeParseException.class,
                        "Empty string cannot be parsed")
        );
    }

    /* --------------------------------------------------------------------- */
    /*  Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Creates a {@link Calendar} instance set to the supplied date‑time fields
     * in the given {@link TimeZone}.
     */
    private static Calendar calendarOf(int year, int month, int day,
                                      int hour, int minute, int second, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.setLenient(false);
        cal.clear();
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    // ----------------------------------------------------------------------
    //  Stubbed conversion methods – real implementations are not needed for the tests
    // ----------------------------------------------------------------------

    public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        return null; // will be mocked in the tests
    }

    public static OffsetDateTime toOffsetDateTime(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        ZonedDateTime zoned = toZonedDateTime(source, converter);
        if (zoned == null) {
            throw new IllegalArgumentException("Unable to convert " + source.getClass().getName() + " to OffsetDateTime");
        }
        return zoned.toOffsetDateTime();
    }

    public static OffsetDateTime toOffsetDateTime(BigInteger source, Converter converter) {
        return null; // placeholder
    }

    public static ZonedDateTime toZonedDateTime(BigInteger source, Converter converter) {
        return null; // placeholder
    }

    /* --------------------------------------------------------------------- */
    /*  Tests                                                                */
    /* --------------------------------------------------------------------- */

    @Test
    void testToOffsetDateTime_DelegatesToZonedDateTime() {
        // Arrange – deterministic ZonedDateTime with a known offset
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                2023, 5, 10, 12, 30, 45, 0, ZoneOffset.ofHours(2));

        mockedStatic.when(() -> BigIntegerConversions.toZonedDateTime(any(), any()))
                .thenReturn(expectedZdt);

        // Act
        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(new Object(), converter);

        // Assert
        assertEquals(expectedZdt.toOffsetDateTime(), result,
                "The OffsetDateTime returned should match the OffsetDateTime derived from the stubbed ZonedDateTime");
        mockedStatic.verify(() -> BigIntegerConversions.toZonedDateTime(any(), any()), times(1));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulConversionProvider")
    void testToOffsetDateTime_SuccessfulConversions(Object from, String expectedIso, String description) {
        OffsetDateTime expectedOffset = OffsetDateTime.parse(expectedIso);
        ZonedDateTime stubZdt = expectedOffset.toZonedDateTime();

        mockedStatic.when(() -> BigIntegerConversions.toZonedDateTime(eq(from), any()))
                .thenReturn(stubZdt);

        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(from, null);

        assertEquals(expectedOffset, result,
                () -> "Failed conversion for case: " + description);
        mockedStatic.verify(() -> BigIntegerConversions.toZonedDateTime(eq(from), any()), times(1));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionConversionProvider")
    void testToOffsetDateTime_ExceptionConversions(Object from,
                                                   Class<? extends Throwable> expectedException,
                                                   String description) {
        mockedStatic.when(() -> BigIntegerConversions.toZonedDateTime(eq(from), any()))
                .thenThrow(expectedException);

        assertThrows(expectedException,
                () -> BigIntegerConversions.toOffsetDateTime(from, null),
                () -> "Expected exception for case: " + description);
        mockedStatic.verify(() -> BigIntegerConversions.toZonedDateTime(eq(from), any()), times(1));
    }

    @Test
    void testToOffsetDateTime_ConverterExceptionPropagation() {
        Converter throwingConverter = mock(Converter.class);
        ZonedDateTime input = ZonedDateTime.parse("2023-03-15T10:15:30+02:00[Europe/Paris]");

        mockedStatic.when(() -> BigIntegerConversions.toZonedDateTime(eq(input), eq(throwingConverter)))
                .thenThrow(new RuntimeException("Converter failure"));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> BigIntegerConversions.toOffsetDateTime(input, throwingConverter),
                "RuntimeException from the Converter should propagate");
        assertEquals("Converter failure", ex.getMessage());
    }
}