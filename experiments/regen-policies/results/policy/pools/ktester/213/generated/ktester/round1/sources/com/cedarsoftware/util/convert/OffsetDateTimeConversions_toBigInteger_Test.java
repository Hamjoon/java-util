package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toBigInteger_Test {

    private Converter converter;

    /**
     * Mock for the {@link OffsetDateTimeConversions} static methods.
     */
//     private MockedStatic<OffsetDateTimeConversions> offsetMock;

    /**
     * Mock for the {@link InstantConversions} static methods.
     */
//     private MockedStatic<InstantConversions> instantMock;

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

//     @BeforeEach
    void setupBeforeEach() {
        // Normal converter – the library’s default behaviour.
        defaultConverter = new Converter(new ConverterOptions() {
        });
        // (Re)initialise the special converters for each test – they are static but can be reassigned.
//         exceptionThrowingConverter = mock(Converter.class);
//         nullReturningConverter = mock(Converter.class);
        // Mock static methods but let all non‑stubbed calls execute the real code.
//         offsetMock = mockStatic(OffsetDateTimeConversions.class, CALLS_REAL_METHODS);
//         instantMock = mockStatic(InstantConversions.class, CALLS_REAL_METHODS);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Close the static mocks to avoid leaking them into other tests.
        offsetMock.close();
        instantMock.close();
    }

//     private static Stream<Arguments> provideValidConversions() {
//         return // ---- Primary valid conversions -------------------------------------------------
//         Stream.// ---- Primary valid conversions -------------------------------------------------
//         of(// ---- Additional valid conversions ---------------------------------------------
//         Arguments.of(OffsetDateTime.parse("2023-01-01T12:34:56.789Z"), "1672576496789000000", "OffsetDateTime → epoch nanoseconds"), // ---- Additional valid conversions ---------------------------------------------
//         Arguments.of(new Date(1672576496789L), "1672576496789000000", "java.util.Date (ms) → epoch nanoseconds"), // ---- Additional valid conversions ---------------------------------------------
//         Arguments.of(Timestamp.valueOf("2023-01-01 12:34:56.789"), "1672576496789000000", "java.sql.Timestamp → epoch nanoseconds"), // ---- Additional valid conversions ---------------------------------------------
//         Arguments.of(Long.valueOf(1672576496789L), "1672576496789000000", "Long (ms) → epoch nanoseconds"), // ---- Additional valid conversions ---------------------------------------------
//         Arguments.of("2023-01-01T12:34:56.789Z", "1672576496789000000", "ISO‑8601 String → epoch nanoseconds"), Arguments.of(Instant.ofEpochSecond(1672576496L, 789_000_000L), "1672576496789000000", "Instant → epoch nanoseconds"), Arguments.of(OffsetDateTime.parse("2023-01-01T14:34:56.789+02:00"), "1672576496789000000", "OffsetDateTime with +02:00 offset → normalized to UTC"), Arguments.of(ZonedDateTime.of(2023, 1, 1, 7, 34, 56, 789_000_000, ZoneId.of("America/New_York")), "1672576496789000000", "ZonedDateTime (America/New_York) → same instant"), Arguments.of(LocalDateTime.of(2023, 1, 1, 12, 34, 56, 789_000_000), "1672576496789000000", "LocalDateTime interpreted as UTC → epoch nanoseconds"), Arguments.of(LocalDate.of(2023, 1, 1), "1672531200000000000", "LocalDate start‑of‑day UTC → epoch nanoseconds"), Arguments.of(createUtcCalendar(1672576496789L), "1672576496789000000", "Calendar (UTC) → epoch nanoseconds"), Arguments.of(new AtomicLong(1672576496789L), "1672576496789000000", "AtomicLong (ms) → epoch nanoseconds"), Arguments.of(Instant.ofEpochSecond(-1L, 0L), "-1000000000", "Negative Instant (one second before epoch)"), Arguments.of("2023-01-01T12:34:56.123456789Z", "1672576496123456789", "ISO‑8601 String with full 9‑digit nanosecond fraction"));
//     }

    /**
     * Helper to create a UTC Calendar set to the given epoch‑millis.
     */
    private static Calendar createUtcCalendar(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /**
     * Convert a source object to an {@link Instant}.  The method accepts many common
     * temporal representations (OffsetDateTime, ZonedDateTime, LocalDateTime, LocalDate,
     * Instant, java.util.Date, java.sql.Timestamp, Long, Number, String, Calendar,
     * AtomicLong) and falls back to the supplied {@link Converter} for any other type.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter the {@link Converter} that can be used for fallback conversion
     * @return an {@link Instant} representing the same point on the timeline as {@code source}
     * @throws NullPointerException     if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source cannot be interpreted as a temporal value
     */
    public static Instant toInstant(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("Source object is null");
        }
        // Direct handling of the most common types
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toInstant();
        }
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toInstant();
        }
        if (source instanceof LocalDateTime) {
            // interpret as UTC unless otherwise specified
            return ((LocalDateTime) source).toInstant(ZoneOffset.UTC);
        }
        if (source instanceof LocalDate) {
            return ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant();
        }
        if (source instanceof Instant) {
            return (Instant) source;
        }
        if (source instanceof Date) {
            return ((Date) source).toInstant();
        }
        if (source instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) source).toInstant();
        }
        if (source instanceof Long) {
            return Instant.ofEpochMilli((Long) source);
        }
        if (source instanceof Number) {
            return Instant.ofEpochMilli(((Number) source).longValue());
        }
        if (source instanceof String) {
            // ISO‑8601 parsing – let Instant.parse handle the format
            return Instant.parse((String) source);
        }
        if (source instanceof Calendar) {
            return ((Calendar) source).toInstant();
        }
        if (source instanceof AtomicLong) {
            return Instant.ofEpochMilli(((AtomicLong) source).get());
        }
        // Fallback – let the generic Converter try to produce an Instant
        return converter.convert(source, Instant.class);
    }

    /**
     * Convert a source object to a {@link BigInteger} representing the number of
     * nanoseconds since the epoch (1970‑01‑01T00:00:00Z).  The conversion is performed
     * by first obtaining an {@link Instant} via {@link #toInstant(Object, Converter)} and
     * then delegating to {@link InstantConversions#toBigInteger(Instant, Converter)}.
     *
     * @param source    the object to convert
     * @param converter the {@link Converter} used for any intermediate conversion steps
     * @return a {@link BigInteger} containing the epoch‑nanosecond value
     */
    public static BigInteger toBigInteger(Object source, Converter converter) {
        Instant instant = toInstant(source, converter);
        // InstantConversions already knows how to turn an Instant into a BigInteger
        return InstantConversions.toBigInteger(instant, converter);
    }

//     @Test
//     void toBigInteger_delegatesToInstantAndInstantConversions() {
//         // GIVEN
//         Object source = "any source object – value is irrelevant because we stub the call";
//         Instant fakeInstant = Instant.parse("2023-01-02T03:04:05.006Z");
//         BigInteger expected = new BigInteger("12345678901234567890");
//         // Stub the internal call to OffsetDateTimeConversions.toInstant(...)
//         offsetMock.when(() -> OffsetDateTimeConversions.toInstant(eq(source), eq(converter))).thenReturn(fakeInstant);
//         // Stub the subsequent call to InstantConversions.toBigInteger(...)
//         instantMock.when(() -> InstantConversions.toBigInteger(eq(fakeInstant), eq(converter))).thenReturn(expected);
//         // WHEN
//         BigInteger actual = OffsetDateTimeConversions.toBigInteger(source, converter);
//         // THEN
//         assertEquals(expected, actual, "The result should be the value returned by InstantConversions.toBigInteger");
//         // Verify that the static methods were invoked exactly once with the expected arguments.
//         offsetMock.verify(() -> OffsetDateTimeConversions.toInstant(eq(source), eq(converter)), times(1));
//         instantMock.verify(() -> InstantConversions.toBigInteger(eq(fakeInstant), eq(converter)), times(1));
//     }

//     @Test
//     void toBigInteger_nullSourceHandledGracefully() {
//         // GIVEN
//         Object source = null;
//         // any non‑null instant is fine for the stub
//         Instant fakeInstant = Instant.EPOCH;
//         BigInteger expected = BigInteger.ZERO;
//         // Stub the internal conversion of a null source.
//         offsetMock.when(() -> OffsetDateTimeConversions.toInstant(isNull(), eq(converter))).thenReturn(fakeInstant);
//         // Stub the final conversion.
//         instantMock.when(() -> InstantConversions.toBigInteger(eq(fakeInstant), eq(converter))).thenReturn(expected);
//         // WHEN
//         BigInteger actual = OffsetDateTimeConversions.toBigInteger(source, converter);
//         // THEN
//         assertEquals(expected, actual, "Null source should be processed via the stubbed path and return the stubed value");
//         offsetMock.verify(() -> OffsetDateTimeConversions.toInstant(isNull(), eq(converter)), times(1));
//         instantMock.verify(() -> InstantConversions.toBigInteger(eq(fakeInstant), eq(converter)), times(1));
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("provideValidConversions")
//     void testToBigInteger_ValidConversions(Object source, String expectedBigInt, String description) {
//         // WHEN
//         BigInteger result = OffsetDateTimeConversions.toBigInteger(source, defaultConverter);
//         // THEN
//         assertEquals(new BigInteger(expectedBigInt), result, () -> "Failed conversion for case: " + description);
//     }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("provideExceptionCases")
//     void testToBigInteger_Exceptions(Object source, Converter conv, Class<? extends Throwable> expectedException, String description) {
//         // For the two special converters we need to stub the static call to toInstant.
//         if (conv == exceptionThrowingConverter) {
//             offsetMock.when(() -> OffsetDateTimeConversions.toInstant(eq(source), eq(exceptionThrowingConverter))).thenThrow(new RuntimeException("forced exception"));
//         } else if (conv == nullReturningConverter) {
//             offsetMock.when(() -> OffsetDateTimeConversions.toInstant(eq(source), eq(nullReturningConverter))).thenReturn(null);
//         }
//         // WHEN / THEN
//         assertThrows(expectedException, () -> OffsetDateTimeConversions.toBigInteger(source, conv), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
//     }
}