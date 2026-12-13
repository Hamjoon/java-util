package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toBigInteger_Test {

    private Converter converter;

    /**
     * Mock for the {@link OffsetDateTimeConversions} static methods.
     */
    private MockedStatic<OffsetDateTimeConversions> offsetMock;

    /**
     * Mock for the {@link InstantConversions} static methods.
     */
    private MockedStatic<InstantConversions> instantMock;

    /**
     * The normal, functional converter used for most test cases.
     */
    private Converter defaultConverter;

    /**
     * Converter that will cause a RuntimeException when the conversion chain reaches it.
     */
    private Converter exceptionThrowingConverter;

    /**
     * Converter that will cause {@code toInstant} to return {@code null}.
     */
    private Converter nullReturningConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Normal converter – the library’s default behaviour.
        defaultConverter = new Converter(new ConverterOptions() {
        });
        // (Re)initialise the special converters for each test – they are static but can be reassigned.
        exceptionThrowingConverter = mock(Converter.class);
        nullReturningConverter = mock(Converter.class);
        // Mock static methods but let all non‑stubbed calls execute the real code.
        offsetMock = mockStatic(OffsetDateTimeConversions.class, CALLS_REAL_METHODS);
        instantMock = mockStatic(InstantConversions.class, CALLS_REAL_METHODS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mocks to avoid leaking them into other tests.
        offsetMock.close();
        instantMock.close();
    }

    private static Stream<Arguments> provideValidConversions() {
        return Stream.of(// ---- Primary valid conversions -------------------------------------------------
        Arguments.of(OffsetDateTime.parse("2023-01-01T12:34:56.789Z"), "1672576496789000000", "OffsetDateTime → epoch nanoseconds"), Arguments.of(new Date(1672576496789L), "1672576496789000000", "java.util.Date (ms) → epoch nanoseconds"), Arguments.of(Timestamp.valueOf("2023-01-01 12:34:56.789"), "1672576496789000000", "java.sql.Timestamp → epoch nanoseconds"), Arguments.of(Long.valueOf(1672576496789L), "1672576496789000000", "Long (ms) → epoch nanoseconds"), Arguments.of("2023-01-01T12:34:56.789Z", "1672576496789000000", "ISO‑8601 String → epoch nanoseconds"), // ---- Additional valid conversions ---------------------------------------------
        Arguments.of(Instant.ofEpochSecond(1672576496L, 789_000_000L), "1672576496789000000", "Instant → epoch nanoseconds"), Arguments.of(OffsetDateTime.parse("2023-01-01T14:34:56.789+02:00"), "1672576496789000000", "OffsetDateTime with +02:00 offset → normalized to UTC"), Arguments.of(ZonedDateTime.of(2023, 1, 1, 7, 34, 56, 789_000_000, ZoneId.of("America/New_York")), "1672576496789000000", "ZonedDateTime (America/New_York) → same instant"), Arguments.of(LocalDateTime.of(2023, 1, 1, 12, 34, 56, 789_000_000), "1672576496789000000", "LocalDateTime interpreted as UTC → epoch nanoseconds"), Arguments.of(LocalDate.of(2023, 1, 1), "1672531200000000000", "LocalDate start‑of‑day UTC → epoch nanoseconds"), Arguments.of(createUtcCalendar(1672576496789L), "1672576496789000000", "Calendar (UTC) → epoch nanoseconds"), Arguments.of(new AtomicLong(1672576496789L), "1672576496789000000", "AtomicLong (ms) → epoch nanoseconds"), Arguments.of(Instant.ofEpochSecond(-1L, 0L), "-1000000000", "Negative Instant (one second before epoch)"), Arguments.of("2023-01-01T12:34:56.123456789Z", "1672576496123456789", "ISO‑8601 String with full 9‑digit nanosecond fraction"));
    }

    /**
     * Helper to create a UTC Calendar set to the given epoch‑millis.
     */
    private static Calendar createUtcCalendar(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

//     private static Stream<Arguments> provideExceptionCases() {
//         // Re‑use the same converter instances that the test class creates at runtime.
//         // They will be injected via the test instance fields (see the test method above).
//         return Stream.of(// Null source
//         Arguments.of(null, null, NullPointerException.class, "Null source object should cause NullPointerException"), // Null converter
//         Arguments.of(OffsetDateTime.parse("2023-01-01T12:34:56.789Z"), null, NullPointerException.class, "Null Converter argument should cause NullPointerException"), // Unsupported source type
//         Arguments.of(Boolean.TRUE, null, IllegalArgumentException.class, "Boolean source should trigger IllegalArgumentException"), // Empty string
//         Arguments.of("", null, IllegalArgumentException.class, "Empty string cannot be parsed – IllegalArgumentException"), // Malformed month
//         Arguments.of("2023-13-01T00:00:00Z", null, IllegalArgumentException.class, "Invalid month in string – IllegalArgumentException"), // Array source
//         Arguments.of(new int[] { 1, 2, 3 }, null, IllegalArgumentException.class, "Array source is unsupported – IllegalArgumentException"), // Unsupported temporal types
//         Arguments.of(LocalTime.of(12, 34, 56), null, IllegalArgumentException.class, "LocalTime lacks date – IllegalArgumentException"), Arguments.of(OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC), null, IllegalArgumentException.class, "OffsetTime lacks date – IllegalArgumentException"), Arguments.of(Year.of(2023), null, IllegalArgumentException.class, "Year alone is unsupported – IllegalArgumentException"), Arguments.of(YearMonth.of(2023, 1), null, IllegalArgumentException.class, "YearMonth lacks day – IllegalArgumentException"), Arguments.of(new Object(), null, IllegalArgumentException.class, "Generic Object is unsupported – IllegalArgumentException"), // Numeric string without ISO‑8601 format
//         Arguments.of("12345", null, IllegalArgumentException.class, "Numeric string without ISO‑8601 – IllegalArgumentException"), // Impossible date
//         Arguments.of("2023-02-30T12:00:00Z", null, IllegalArgumentException.class, "Impossible date (Feb 30) – IllegalArgumentException"), // Converter that throws RuntimeException
//         Arguments.of(OffsetDateTime.parse("2023-01-01T12:34:56.789Z"), exceptionThrowingConverter, RuntimeException.class, "Exception‑throwing Converter should propagate RuntimeException"), // Converter that leads to null Instant
//         Arguments.of(OffsetDateTime.parse("2023-01-01T12:34:56.789Z"), nullReturningConverter, NullPointerException.class, "Null‑returning Converter causes NullPointerException in InstantConversions"));
//     }

    @Test
    void toBigInteger_delegatesToInstantAndInstantConversions() {
        // GIVEN
        Object source = "any source object – value is irrelevant because we stub the call";
        Instant fakeInstant = Instant.parse("2023-01-02T03:04:05.006Z");
        BigInteger expected = new BigInteger("12345678901234567890");
        // Stub the internal call to OffsetDateTimeConversions.toInstant(...)
        offsetMock.when(() -> OffsetDateTimeConversions.toInstant(eq(source), eq(converter))).thenReturn(fakeInstant);
        // Stub the subsequent call to InstantConversions.toBigInteger(...)
        instantMock.when(() -> InstantConversions.toBigInteger(eq(fakeInstant), eq(converter))).thenReturn(expected);
        // WHEN
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(source, converter);
        // THEN
        assertEquals(expected, actual, "The result should be the value returned by InstantConversions.toBigInteger");
        // Verify that the static methods were invoked exactly once with the expected arguments.
        offsetMock.verify(() -> OffsetDateTimeConversions.toInstant(eq(source), eq(converter)), times(1));
        instantMock.verify(() -> InstantConversions.toBigInteger(eq(fakeInstant), eq(converter)), times(1));
    }

    @Test
    void toBigInteger_nullSourceHandledGracefully() {
        // GIVEN
        Object source = null;
        // any non‑null instant is fine for the stub
        Instant fakeInstant = Instant.EPOCH;
        BigInteger expected = BigInteger.ZERO;
        // Stub the internal conversion of a null source.
        offsetMock.when(() -> OffsetDateTimeConversions.toInstant(isNull(), eq(converter))).thenReturn(fakeInstant);
        // Stub the final conversion.
        instantMock.when(() -> InstantConversions.toBigInteger(eq(fakeInstant), eq(converter))).thenReturn(expected);
        // WHEN
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(source, converter);
        // THEN
        assertEquals(expected, actual, "Null source should be processed via the stubbed path and return the stubed value");
        offsetMock.verify(() -> OffsetDateTimeConversions.toInstant(isNull(), eq(converter)), times(1));
        instantMock.verify(() -> InstantConversions.toBigInteger(eq(fakeInstant), eq(converter)), times(1));
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideValidConversions")
    void testToBigInteger_ValidConversions(Object source, String expectedBigInt, String description) {
        // WHEN
        BigInteger result = OffsetDateTimeConversions.toBigInteger(source, defaultConverter);
        // THEN
        assertEquals(new BigInteger(expectedBigInt), result, () -> "Failed conversion for case: " + description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("provideExceptionCases")
    void testToBigInteger_Exceptions(Object source, Converter conv, Class<? extends Throwable> expectedException, String description) {
        // For the two special converters we need to stub the static call to toInstant.
        if (conv == exceptionThrowingConverter) {
            offsetMock.when(() -> OffsetDateTimeConversions.toInstant(eq(source), eq(exceptionThrowingConverter))).thenThrow(new RuntimeException("forced exception"));
        } else if (conv == nullReturningConverter) {
            offsetMock.when(() -> OffsetDateTimeConversions.toInstant(eq(source), eq(nullReturningConverter))).thenReturn(null);
        }
        // WHEN / THEN
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toBigInteger(source, conv), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}