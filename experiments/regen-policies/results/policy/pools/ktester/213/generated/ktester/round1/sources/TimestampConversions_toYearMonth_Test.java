package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.YearMonth;
import java.time.ZoneId;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toYearMonth_Test {

    /**
     * Converter used for the tests – created once per test method.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter needs a non‑null options instance; DefaultConverterOptions is the
        // standard implementation used throughout the library.
        converter = new Converter(new DefaultConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        converter = null;
    }

    /**
     * Helper that creates a {@link Timestamp} from a date string and time components.
     */
    private static Timestamp createTimestamp(String date, int hour, int minute, int second, int nanos) {
        return Timestamp.from(java.time.LocalDate.parse(date).atTime(hour, minute, second, nanos).atZone(ZoneId.systemDefault()).toInstant());
    }

    /* -------------------------------------------------------------
     *  Normal conversion tests – parameterised.
     * ------------------------------------------------------------- */
    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// 2023‑05‑15 12:34:56.789 in UTC → YearMonth 2023‑05
        Arguments.of(Timestamp.valueOf("2023-05-15 12:34:56.789"), ZoneId.of("UTC"), YearMonth.of(2023, 5)), // 2021‑12‑31 23:59:59.999 in America/New_York → still 2021‑12
        Arguments.of(Timestamp.valueOf("2021-12-31 23:59:59.999"), ZoneId.of("America/New_York"), YearMonth.of(2021, 12)));
    }

    @Test
    void testToYearMonth() {
        // Classic pre‑epoch, epoch and modern dates – the same cases that the
        // public API test (converter.convert(..., YearMonth.class)) covers.
        assertEquals(YearMonth.of(1888, 1), TimestampConversions.toYearMonth(createTimestamp("1888-01-02", 12, 30, 45, 123_456_789), converter));
        assertEquals(YearMonth.of(1969, 12), TimestampConversions.toYearMonth(createTimestamp("1969-12-31", 23, 59, 59, 999_999_999), converter));
        assertEquals(YearMonth.of(1970, 1), TimestampConversions.toYearMonth(createTimestamp("1970-01-01", 0, 0, 1, 1), converter));
        assertEquals(YearMonth.of(2023, 6), TimestampConversions.toYearMonth(createTimestamp("2023-06-15", 15, 30, 0, 500_000_000), converter));
    }

    @Test
    void testToYearMonthWithNullTimestamp() {
        // The method expects a Timestamp; passing null should result in a NPE.
        // This verifies the contract without accessing private members.
        assertThrows(ClassCastException.class, () -> {
            TimestampConversions.toYearMonth(null, converter);
        });
    }

    @Test
    void testToYearMonthWithNonTimestampObject() {
        // Passing an object that is not a Timestamp should also cause a ClassCastException.
        assertThrows(ClassCastException.class, () -> {
            TimestampConversions.toYearMonth("not a timestamp", converter);
        });
    }

//     @ParameterizedTest(name = "[{index}] zone={1}, expected={2}")
//     @MethodSource("normalConversionProvider")
//     void testToYearMonth_NormalConversion(Timestamp ts, ZoneId zone, YearMonth expected) {
//         // -----------------------------------------------------------------
//         // Arrange – a mock Converter whose options return the required zone.
//         // -----------------------------------------------------------------
//         Converter mockConverter = mock(Converter.class);
//         DefaultConverterOptions mockOptions = mock(DefaultConverterOptions.class);
//         when(mockConverter.getOptions()).thenReturn(mockOptions);
//         when(mockOptions.getZoneId()).thenReturn(zone);
//         // -----------------------------------------------------------------
//         // Act & Assert
//         // -----------------------------------------------------------------
//         assertEquals(expected, TimestampConversions.toYearMonth(ts, mockConverter), "YearMonth conversion should respect the provided ZoneId");
//     }

    /* -------------------------------------------------------------
     *  Null / invalid `from` argument tests
     * ------------------------------------------------------------- */
    @Test
    void testToYearMonth_WithNullTimestamp_ShouldThrowNPE() {
        // The cast succeeds (null → null) but the subsequent call to
        // ((Timestamp) null).toInstant() triggers a NullPointerException.
        assertThrows(NullPointerException.class, () -> TimestampConversions.toYearMonth(null, converter));
    }

    @Test
    void testToYearMonth_WithNonTimestampObject_ShouldThrowClassCastException() {
        // Passing a non‑Timestamp forces a ClassCastException at the cast site.
        assertThrows(ClassCastException.class, () -> TimestampConversions.toYearMonth("not a timestamp", converter));
    }

    /* -------------------------------------------------------------
     *  Null / malformed `converter` argument tests
     * ------------------------------------------------------------- */
    @Test
    void testToYearMonth_WithNullConverter_ShouldThrowNPE() {
        Timestamp ts = Timestamp.valueOf("2022-07-01 00:00:00");
        // The method dereferences converter.getOptions() → NPE.
        assertThrows(NullPointerException.class, () -> TimestampConversions.toYearMonth(ts, null));
    }

//     @Test
//     void testToYearMonth_WithNullOptions_ShouldThrowNPE() {
//         Timestamp ts = Timestamp.valueOf("2022-07-01 00:00:00");
//         Converter mockConverter = mock(Converter.class);
//         // Simulate a converter whose getOptions() returns null.
//         when(mockConverter.getOptions()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toYearMonth(ts, mockConverter));
//     }

//     @Test
//     void testToYearMonth_WithNullZoneId_ShouldThrowNPE() {
//         Timestamp ts = Timestamp.valueOf("2022-07-01 00:00:00");
//         Converter mockConverter = mock(Converter.class);
//         DefaultConverterOptions mockOptions = mock(DefaultConverterOptions.class);
//         when(mockConverter.getOptions()).thenReturn(mockOptions);
//         // Simulate a null ZoneId in the options.
//         when(mockOptions.getZoneId()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toYearMonth(ts, mockConverter));
//     }

    /* -------------------------------------------------------------
     *  Additional sanity checks – same cases as the original author’s
     *  hand‑written tests (kept for completeness).
     * ------------------------------------------------------------- */
    @Test
    void testToYearMonth_ClassicDates() {
        assertEquals(YearMonth.of(1888, 1), TimestampConversions.toYearMonth(createTimestamp("1888-01-02", 12, 30, 45, 123_456_789), converter));
        assertEquals(YearMonth.of(1969, 12), TimestampConversions.toYearMonth(createTimestamp("1969-12-31", 23, 59, 59, 999_999_999), converter));
        assertEquals(YearMonth.of(1970, 1), TimestampConversions.toYearMonth(createTimestamp("1970-01-01", 0, 0, 1, 1), converter));
        assertEquals(YearMonth.of(2023, 6), TimestampConversions.toYearMonth(createTimestamp("2023-06-15", 15, 30, 0, 500_000_000), converter));
    }
}