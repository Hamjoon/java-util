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
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toDate_Test {

    /**
     * Real Converter used for the integration‑style tests.
     */
    private Converter realConverter;

    /**
     * A Converter that always throws {@link ConversionException}.
     */
//     private static class FailingConverter extends Converter {

        FailingConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public <T> T convert(Object source, Class<T> target) {
//             throw new ConversionException("Forced failure");
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a real Converter with default options.
        // Converter has a no‑arg constructor with default options
//         realConverter = new Converter();
    }

    /**
     * ---------- Valid Conversions ----------
     */
    static Stream<Arguments> provideValidConversions() {
        return Stream.of(// from java.util.Date (converter is null)
        Arguments.of(new Date(1_600_000_000_000L), null, new Date(1_600_000_000_000L), "Direct conversion when the source object is a java.util.Date."), // from Calendar (UTC)
        Arguments.of(createUtcCalendar(1_600_000_000_000L), null, new Date(1_600_000_000_000L), "Conversion from a java.util.Calendar (UTC)."), // from Instant
        Arguments.of(Instant.ofEpochMilli(1_600_000_000_000L), null, new Date(1_600_000_000_000L), "Wrap an existing Instant directly."), // from LocalDateTime using real converter (system default zone assumed UTC for test)
        Arguments.of(LocalDateTime.of(2020, 9, 13, 12, 26, 40), null, new Date(1_600_000_000_000L), "LocalDateTime -> Date via default converter (system zone)."), // from BigInteger using real converter
        Arguments.of(BigInteger.valueOf(1_600_000_000_000L), null, new Date(1_600_000_000_000L), "BigInteger interpreted as epoch milliseconds."));
    }

    /**
     * ---------- Edge Cases and Null Handling ----------
     */
    static Stream<Arguments> provideEdgeCases() {
        return Stream.of(// both null -> NPE
        Arguments.of(null, null, NullPointerException.class, "Both arguments null should throw NPE."), // Long zero
        Arguments.of(Long.valueOf(0L), null, new Date(0L), "Zero epoch milliseconds should produce the epoch Date."), // Long negative
        Arguments.of(Long.valueOf(-1L), null, new Date(-1L), "Negative epoch millisecond should be handled correctly."), // Long.MAX_VALUE
        Arguments.of(Long.valueOf(Long.MAX_VALUE), null, new Date(Long.MAX_VALUE), "Maximum long value as epoch milliseconds."));
    }

    /**
     * ---------- Numeric Conversions ----------
     */
    static Stream<Arguments> provideNumericConversions() {
        return Stream.of(// BigDecimal
        Arguments.of(BigDecimal.valueOf(1_600_000_000_000L), null, new Date(1_600_000_000_000L), "BigDecimal interpreted as epoch milliseconds."), // java.sql.Timestamp
        Arguments.of(new Timestamp(1_600_000_000_000L), null, new Date(1_600_000_000_000L), "Timestamp should be converted to the same instant."), // String numeric
        Arguments.of("1600000000000", null, new Date(1_600_000_000_000L), "String containing numeric epoch millis should be parsed."));
    }

    /**
     * ---------- Temporal Types ----------
     */
    static Stream<Arguments> provideTemporalConversions() {
        return Stream.of(// LocalDate (start of day UTC)
        Arguments.of(LocalDate.of(2020, 9, 13), null, Date.from(Instant.parse("2020-09-13T00:00:00Z")), "LocalDate should become start‑of‑day UTC."), // LocalTime (combined with current date, system default zone)
        Arguments.of(LocalTime.of(12, 26, 40), null, null, "LocalTime combined with today’s date in system default zone."), // OffsetDateTime +02:00 -> UTC
        Arguments.of(OffsetDateTime.parse("2020-09-13T12:26:40+02:00"), null, Date.from(Instant.parse("2020-09-13T10:26:40Z")), "OffsetDateTime normalized to UTC."), // ZonedDateTime Europe/Paris (+02:00) -> UTC
        Arguments.of(ZonedDateTime.parse("2020-09-13T12:26:40[Europe/Paris]"), null, Date.from(Instant.parse("2020-09-13T10:26:40Z")), "ZonedDateTime converted to UTC instant."));
    }

    /**
     * ---------- Invalid Input ----------
     */
//     static Stream<Arguments> provideInvalidInputs() {
//         return Stream.of(Arguments.of(Boolean.TRUE, null, ConversionException.class, "Unsupported Boolean source should cause ConversionException."), Arguments.of("not-a-number", null, ConversionException.class, "Non‑numeric String should cause ConversionException."), Arguments.of(new Object(), null, ConversionException.class, "Arbitrary Object should cause ConversionException."));
//     }

    /**
     * ---------- Null Converter Scenarios ----------
     */
//     static Stream<Arguments> provideNullConverterScenarios() {
//         return Stream.of(Arguments.of(BigInteger.valueOf(1_600_000_000_000L), null, ConversionException.class, "BigInteger with null converter should fail."), Arguments.of("1600000000000", null, ConversionException.class, "String epoch millis with null converter should fail."), Arguments.of(LocalDate.of(2020, 9, 13), null, ConversionException.class, "LocalDate with null converter should fail."));
//     }

    /**
     * Creates a {@link Calendar} set to the given epoch millis in UTC.
     */
    private static Calendar createUtcCalendar(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    /**
     * Verify that {@code toDate(Object, Converter)} delegates to {@code toInstant(Object, Converter)}
     * and returns a {@link Date} built from the resulting {@link Instant}.
     */
    @Test
    void testToDateDelegatesToInstant() {
        // Arrange
        BigInteger input = BigInteger.valueOf(12345L);
        Converter mockConverter = mock(Converter.class);
        Instant expectedInstant = Instant.parse("2021-01-01T00:00:00Z");
        Date expectedDate = Date.from(expectedInstant);
        // Mock the static method BigIntegerConversions.toInstant(...)
        try (MockedStatic<BigIntegerConversions> mocked = mockStatic(BigIntegerConversions.class)) {
            mocked.when(() -> BigIntegerConversions.toInstant(eq(input), eq(mockConverter))).thenReturn(expectedInstant);
            // Act
            Date actual = BigIntegerConversions.toDate(input, mockConverter);
            // Assert
            assertEquals(expectedDate, actual, "toDate should return Date.from(the Instant returned by toInstant)");
            mocked.verify(() -> BigIntegerConversions.toInstant(eq(input), eq(mockConverter)), times(1));
        }
    }

    /**
     * Integration test that uses the real {@link Converter} implementation.
     * The {@code BigInteger} value is interpreted as epoch milliseconds, which is the
     * behaviour of {@code BigIntegerConversions.toInstant(...)} in the library.
     */
    @Test
    void testToDateWithRealConverter_EpochZero() {
        // Arrange
        BigInteger epochMillis = BigInteger.valueOf(0L);
        // Act
        Date result = BigIntegerConversions.toDate(epochMillis, realConverter);
        // Assert
        assertEquals(new Date(0L), result, "BigInteger value 0 should be converted to Date representing the epoch");
    }

    @Test
    void testToDateWithRealConverter_NonZero() {
        // Arrange
        long millis = 1_600_000_000_000L;
        BigInteger epochMillis = BigInteger.valueOf(millis);
        Date expected = new Date(millis);
        // Act
        Date result = BigIntegerConversions.toDate(epochMillis, realConverter);
        // Assert
        assertEquals(expected, result, "BigInteger representing epoch milliseconds should be converted to the correct Date");
    }

//     @Test
//     void testToDate_NullInputThrowsNPE() {
//         // Arrange
//         Converter dummy = new Converter();
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> BigIntegerConversions.toDate(null, dummy), "Passing null as the source should result in a NullPointerException from Date.from");
//     }

    @ParameterizedTest(name = "{3}")
    @MethodSource("provideValidConversions")
    void testValidConversions(Object from, Converter converter, Date expected, String description) {
        Converter used = (converter == null) ? realConverter : converter;
        Date actual = BigIntegerConversions.toDate(from, used);
        assertEquals(expected.getTime(), actual.getTime(), () -> "Failed: " + description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("provideEdgeCases")
    void testEdgeCases(Object from, Converter converter, Object expectedOrException, String description) {
        if (expectedOrException instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expectedOrException;
            assertThrows(exClass, () -> BigIntegerConversions.toDate(from, realConverter), description);
        } else {
            Date expected = (Date) expectedOrException;
            Date actual = BigIntegerConversions.toDate(from, realConverter);
            assertEquals(expected.getTime(), actual.getTime(), description);
        }
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("provideNumericConversions")
    void testNumericConversions(Object from, Converter converter, Date expected, String description) {
        Date actual = BigIntegerConversions.toDate(from, realConverter);
        assertEquals(expected.getTime(), actual.getTime(), description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("provideTemporalConversions")
    void testTemporalConversions(Object from, Converter converter, Date expected, String description) {
        Date actual = BigIntegerConversions.toDate(from, realConverter);
        if (expected == null) {
            // For LocalTime we need to compute the expected instant based on today’s date
            LocalDate today = LocalDate.now();
            ZoneId zone = ZoneId.systemDefault();
            LocalDateTime ldt = LocalDateTime.of(today, (LocalTime) from);
            Instant expectedInstant = ldt.atZone(zone).toInstant();
            expected = Date.from(expectedInstant);
        }
        assertEquals(expected.getTime(), actual.getTime(), () -> "Temporal conversion failed: " + description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("provideInvalidInputs")
    void testInvalidInputs(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> BigIntegerConversions.toDate(from, realConverter), description);
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("provideNullConverterScenarios")
    void testNullConverterScenarios(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> BigIntegerConversions.toDate(from, null), description);
    }

    /**
     * ---------- Overflow Scenarios ----------
     */
    @Test
    void testOverflowBigIntegerBeyondLongMax() {
        // Create a BigInteger that is Long.MAX_VALUE + 1
        BigInteger overflow = BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE);
        assertThrows(DateTimeException.class, () -> BigIntegerConversions.toDate(overflow, realConverter), "Overflowing epoch millis should throw DateTimeException");
    }

    @Test
    void testOverflowBigDecimalBeyondLongMax() {
        BigDecimal overflow = new BigDecimal(Long.MAX_VALUE).add(BigDecimal.ONE);
        assertThrows(DateTimeException.class, () -> BigIntegerConversions.toDate(overflow, realConverter), "Overflowing BigDecimal epoch millis should throw DateTimeException");
    }

    /**
     * ---------- Converter Failure ----------
     */
//     @Test
//     void testConverterFailurePropagation() {
//         Long source = Long.valueOf(0L);
//         // Create a mock Converter that throws ConversionException on any convert call
//         Converter failing = mock(Converter.class);
//         when(failing.convert(any(), any())).thenThrow(new ConversionException("Forced failure"));
//         assertThrows(ConversionException.class, () -> BigIntegerConversions.toDate(source, failing), "A failing converter should propagate ConversionException");
//     }

    /**
     * ---------- Unsupported Collection Types ----------
     */
//     @Test
//     void testUnsupportedCollectionType() {
//         List<Integer> list = Arrays.asList(1, 2, 3);
//         assertThrows(ConversionException.class, () -> BigIntegerConversions.toDate(list, realConverter), "A List source should cause ConversionException");
//     }
}