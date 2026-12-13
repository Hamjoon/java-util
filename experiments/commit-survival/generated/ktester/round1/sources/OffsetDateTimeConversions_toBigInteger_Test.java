package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link OffsetDateTimeConversions#toBigInteger(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toBigInteger_Test {

    /**
     * Mocked static scope for {@link InstantConversions}.
     */
    private MockedStatic<InstantConversions> instantConversionsMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for the static InstantConversions class before each test.
        instantConversionsMock = Mockito.mockStatic(InstantConversions.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid leakage between tests.
        instantConversionsMock.close();
    }

    /**
     * Convert an {@link Instant} to the nanosecond‑since‑epoch {@link BigInteger}.
     */
    private static BigInteger instantToBigInteger(Instant instant) {
        return BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
    }

    /**
     * Provides a stream of valid source objects together with a short description.
     * The expected {@link BigInteger} value is calculated inside the test method.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(
                // OffsetDateTime – UTC
                arguments(OffsetDateTime.of(2023, 5, 15, 12, 30, 45, 123_456_789, ZoneOffset.UTC), "OffsetDateTime (UTC)"),
                // java.util.Date (millisecond precision)
                arguments(new Date(1_684_151_445_123L), "java.util.Date"),
                // Long representing nanoseconds since epoch
                arguments(Long.valueOf(1_684_151_445_123_456_789L), "Long nanoseconds"),
                // ISO‑8601 UTC string
                arguments("2023-05-15T12:30:45.123456789Z", "ISO‑8601 UTC string"),
                // OffsetDateTime with non‑UTC offset (+02:30)
                arguments(OffsetDateTime.of(2023, 5, 15, 12, 30, 45, 0, ZoneOffset.ofHoursMinutes(2, 30)), "OffsetDateTime (+02:30)"),
                // Calendar in UTC with the same epoch‑millis as the Date above
                arguments(createUtcCalendar(1_684_151_445_123L), "java.util.Calendar (UTC)"),
                // java.sql.Timestamp with nanosecond precision
                arguments(Timestamp.from(Instant.ofEpochSecond(1_684_151_445L, 123_456_789L)), "java.sql.Timestamp"),
                // LocalDateTime (system default zone is forced to UTC)
                arguments(LocalDateTime.of(2023, 5, 15, 12, 30, 45, 123_456_789), "LocalDateTime (system default zone = UTC)"),
                // OffsetTime – date defaults to epoch day (1970‑01‑01)
                arguments(OffsetTime.of(12, 30, 45, 123_456_789, ZoneOffset.ofHours(2)), "OffsetTime (epoch day)"),
                // ZonedDateTime in America/New_York
                arguments(ZonedDateTime.of(2023, 5, 15, 12, 30, 45, 123_456_789, ZoneId.of("America/New_York")), "ZonedDateTime (America/New_York)"),
                // BigInteger source – should be returned unchanged
                arguments(new BigInteger("9876543210987654321"), "BigInteger source"),
                // AtomicLong source – converted to BigInteger
                arguments(new AtomicLong(987_654_321_098_765_432L), "AtomicLong source"),
                // Negative‑epoch ISO‑8601 string
                arguments("1969-12-31T23:59:59.999999999Z", "Negative‑epoch string")
        );
    }

    /**
     * Creates a {@link Calendar} instance set to UTC with the supplied epoch‑millis.
     */
    private static Calendar createUtcCalendar(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /**
     * Verify that an {@link Instant} input is passed straight through to
     * {@code InstantConversions.toBigInteger} and the result is returned unchanged.
     */
    @Test
    void testToBigIntegerFromInstant() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T00:00:00Z");
        BigInteger expected = new BigInteger("123456789");
        Converter mockConverter = mock(Converter.class);
        // Mock the static conversion method.
        instantConversionsMock.when(() -> InstantConversions.toBigInteger(eq(instant), any(Converter.class)))
                .thenReturn(expected);
        // WHEN
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(instant, mockConverter);
        // THEN
        assertEquals(expected, actual, "The returned BigInteger should be the one supplied by InstantConversions");
        instantConversionsMock.verify(() -> InstantConversions.toBigInteger(eq(instant), eq(mockConverter)));
    }

    /**
     * Verify that an {@link OffsetDateTime} is first converted to an {@link Instant}
     * (using the real {@code toInstant} implementation) and then delegated to
     * {@code InstantConversions.toBigInteger}.
     */
    @Test
    void testToBigIntegerFromOffsetDateTime() {
        // GIVEN
        OffsetDateTime offsetDateTime = OffsetDateTime.parse("2023-01-01T12:34:56+02:00");
        // the instant that should be produced by toInstant
        Instant expectedInstant = offsetDateTime.toInstant();
        BigInteger expected = new BigInteger("987654321");
        Converter mockConverter = mock(Converter.class);
        // Mock the static conversion method for the instant derived from the OffsetDateTime.
        instantConversionsMock.when(() -> InstantConversions.toBigInteger(eq(expectedInstant), any(Converter.class)))
                .thenReturn(expected);
        // WHEN
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(offsetDateTime, mockConverter);
        // THEN
        assertEquals(expected, actual, "The returned BigInteger should match the mocked value for the derived Instant");
        instantConversionsMock.verify(() -> InstantConversions.toBigInteger(eq(expectedInstant), eq(mockConverter)));
    }

//     @ParameterizedTest(name = "{index}: {1}")
//     @MethodSource("validConversionProvider")
//     void testValidConversions(Object source, String description) {
//         // GIVEN
//         Converter converter = new DefaultConverter();
//         // Determine the expected BigInteger value.
//         BigInteger expectedBigInt;
//         Instant expectedInstant = null;
// 
//         if (source instanceof BigInteger) {
//             expectedBigInt = (BigInteger) source;
//         } else if (source instanceof AtomicLong) {
//             expectedBigInt = BigInteger.valueOf(((AtomicLong) source).get());
//         } else if (source instanceof Instant) {
//             expectedInstant = (Instant) source;
//             expectedBigInt = instantToBigInteger(expectedInstant);
//         } else if (source instanceof OffsetDateTime) {
//             expectedInstant = ((OffsetDateTime) source).toInstant();
//             expectedBigInt = instantToBigInteger(expectedInstant);
//         } else if (source instanceof Date) {
//             expectedInstant = ((Date) source).toInstant();
//             expectedBigInt = instantToBigInteger(expectedInstant);
//         } else if (source instanceof Long) {
//             expectedBigInt = BigInteger.valueOf((Long) source);
//         } else if (source instanceof String) {
//             expectedInstant = Instant.parse((String) source);
//             expectedBigInt = instantToBigInteger(expectedInstant);
//         } else if (source instanceof Calendar) {
//             expectedInstant = ((Calendar) source).toInstant();
//             expectedBigInt = instantToBigInteger(expectedInstant);
//         } else if (source instanceof Timestamp) {
//             expectedInstant = ((Timestamp) source).toInstant();
//             expectedBigInt = instantToBigInteger(expectedInstant);
//         } else if (source instanceof LocalDateTime) {
//             // system default zone forced to UTC by static block
//             expectedInstant = ((LocalDateTime) source).atZone(ZoneId.systemDefault()).toInstant();
//             expectedBigInt = instantToBigInteger(expectedInstant);
//         } else if (source instanceof OffsetTime) {
//             OffsetTime ot = (OffsetTime) source;
//             // epoch day = 1970‑01‑01
//             expectedInstant = ot.atDate(LocalDate.ofEpochDay(0)).toInstant();
//             expectedBigInt = instantToBigInteger(expectedInstant);
//         } else if (source instanceof ZonedDateTime) {
//             expectedInstant = ((ZonedDateTime) source).toInstant();
//             expectedBigInt = instantToBigInteger(expectedInstant);
//         } else {
//             fail("Test data contains an unexpected source type: " + source.getClass());
//             return;
//         }
// 
//         // Stub the static conversion for the exact Instant (if any) to return the expected value.
//         if (expectedInstant != null) {
//             instantConversionsMock.when(() -> InstantConversions.toBigInteger(eq(expectedInstant), any(Converter.class)))
//                     .thenReturn(expectedBigInt);
//         } else {
//             // For cases that bypass Instant (e.g., BigInteger, AtomicLong, Long) we still stub a generic
//             // matcher to avoid accidental calls during the test.
//             instantConversionsMock.when(() -> InstantConversions.toBigInteger(any(Instant.class), any(Converter.class)))
//                     .thenReturn(expectedBigInt);
//         }
// 
//         // WHEN
//         BigInteger actual = OffsetDateTimeConversions.toBigInteger(source, converter);
// 
//         // THEN
//         assertEquals(expectedBigInt, actual, () -> "Unexpected BigInteger result for source: " + description);
// 
//         // Verify that the static method was called with the correct Instant when applicable.
//         if (expectedInstant != null) {
//             instantConversionsMock.verify(() -> InstantConversions.toBigInteger(eq(expectedInstant), eq(converter)));
//         }
//     }

//     @Test
//     void testNullSourceThrowsNPE() {
//         Converter converter = new DefaultConverter();
//         assertThrows(NullPointerException.class,
//                 () -> OffsetDateTimeConversions.toBigInteger(null, converter),
//                 "Null source should trigger NullPointerException");
//     }

    @Test
    void testNullConverterThrowsNPE() {
        OffsetDateTime now = OffsetDateTime.now();
        assertThrows(NullPointerException.class,
                () -> OffsetDateTimeConversions.toBigInteger(now, null),
                "Null converter should trigger NullPointerException");
    }

//     @Test
//     void testUnsupportedBooleanThrowsConversionException() {
//         Converter converter = new DefaultConverter();
//         assertThrows(ConversionException.class,
//                 () -> OffsetDateTimeConversions.toBigInteger(Boolean.TRUE, converter),
//                 "Unsupported Boolean source should cause ConversionException");
//     }

//     @Test
//     void testUnsupportedObjectThrowsConversionException() {
//         Converter converter = new DefaultConverter();
//         assertThrows(ConversionException.class,
//                 () -> OffsetDateTimeConversions.toBigInteger(new Object(), converter),
//                 "Unsupported custom object should cause ConversionException");
//     }

//     @Test
//     void testMalformedStringThrowsConversionException() {
//         Converter converter = new DefaultConverter();
//         assertThrows(ConversionException.class,
//                 () -> OffsetDateTimeConversions.toBigInteger("not-a-date-time", converter),
//                 "Malformed ISO‑8601 string should cause ConversionException");
//     }

//     @Test
//     void testNumericValueOutsideInstantRangeThrowsConversionException() {
//         Converter converter = new DefaultConverter();
//         // A value far beyond Instant.MAX (approx 2^63‑1 nanoseconds)
//         BigInteger huge = new BigInteger("9223372036854775808000000000");
//         assertThrows(ConversionException.class,
//                 () -> OffsetDateTimeConversions.toBigInteger(huge, converter),
//                 "Out‑of‑range numeric value should cause ConversionException");
//     }
}