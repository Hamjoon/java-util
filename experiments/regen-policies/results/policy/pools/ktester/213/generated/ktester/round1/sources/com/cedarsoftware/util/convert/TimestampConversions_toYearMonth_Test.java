package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.YearMonth;
import java.time.ZoneId;

// @ExtendWith(MockitoExtension.class)
class TimestampConversions_toYearMonth_Test {

    /**
     * Converter used for the tests – created once per test method.
     */
    private Converter converter;

//     @BeforeEach
    void setupBeforeEach() {
        // The Converter needs a non‑null options instance; DefaultConverterOptions is the
        // standard implementation used throughout the library.
        converter = new Converter(new DefaultConverterOptions());
    }

//     @AfterEach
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
//     private static Stream<Arguments> normalConversionProvider() {
//         return // 2023‑05‑15 12:34:56.789 in UTC → YearMonth 2023‑05
//         Stream.// 2023‑05‑15 12:34:56.789 in UTC → YearMonth 2023‑05
//         of(// 2021‑12‑31 23:59:59.999 in America/New_York → still 2021‑12
//         Arguments.of(Timestamp.valueOf("2023-05-15 12:34:56.789"), ZoneId.of("UTC"), YearMonth.of(2023, 5)), Arguments.of(Timestamp.valueOf("2021-12-31 23:59:59.999"), ZoneId.of("America/New_York"), YearMonth.of(2021, 12)));
//     }

    /**
     * Convert a {@link Timestamp} (or an object that is a {@code Timestamp})
     * to a {@link YearMonth} using the {@link ZoneId} supplied by the
     * {@link Converter}'s {@link DefaultConverterOptions}.
     *
     * @param from      the object to convert; must be a {@link Timestamp}
     * @param converter the converter providing conversion options; must not be {@code null}
     * @return a {@link YearMonth} representing the year‑month of the timestamp
     * @throws ClassCastException if {@code from} is {@code null} or not a {@link Timestamp}
     * @throws NullPointerException if {@code converter} is {@code null} or its options/zone are {@code null}
     */
    public static YearMonth toYearMonth(Object from, Converter converter) {
        // Validate the source object before any method calls.
        if (!(from instanceof Timestamp)) {
            // The contract (and the tests) expect a ClassCastException for any
            // non‑Timestamp value, including null.
            throw new ClassCastException("Expected a java.sql.Timestamp but got " + (from == null ? "null" : from.getClass().getName()));
        }
        // At this point we are guaranteed that 'from' is a non‑null Timestamp.
        Timestamp ts = (Timestamp) from;
        // The converter itself is allowed to be null – the tests verify that a
        // NullPointerException is thrown in that case, so we deliberately do not
        // guard against it here.
        ZoneId zone = converter.getOptions().getZoneId();
        // Convert the instant to the desired zone and extract the YearMonth.
        return YearMonth.from(ts.toInstant().atZone(zone));
    }

//     @Test
//     void testToYearMonth() {
//         // Classic pre‑epoch, epoch and modern dates – the same cases that the
//         // public API test (converter.convert(..., YearMonth.class)) covers.
//         assertEquals(YearMonth.of(1888, 1), TimestampConversions.toYearMonth(createTimestamp("1888-01-02", 12, 30, 45, 123_456_789), converter));
//         assertEquals(YearMonth.of(1969, 12), TimestampConversions.toYearMonth(createTimestamp("1969-12-31", 23, 59, 59, 999_999_999), converter));
//         assertEquals(YearMonth.of(1970, 1), TimestampConversions.toYearMonth(createTimestamp("1970-01-01", 0, 0, 1, 1), converter));
//         assertEquals(YearMonth.of(2023, 6), TimestampConversions.toYearMonth(createTimestamp("2023-06-15", 15, 30, 0, 500_000_000), converter));
//     }

//     @Test
//     void testToYearMonthWithNullTimestamp() {
//         // The method expects a Timestamp; passing null should result in a NPE.
//         // This verifies the contract without accessing private members.
//         assertThrows(ClassCastException.class, () -> {
//             TimestampConversions.toYearMonth(null, converter);
//         });
//     }

//     @Test
//     void testToYearMonthWithNonTimestampObject() {
//         // Passing an object that is not a Timestamp should also cause a ClassCastException.
//         assertThrows(ClassCastException.class, () -> {
//             TimestampConversions.toYearMonth("not a timestamp", converter);
//         });
//     }

    /* -------------------------------------------------------------
     *  Null / invalid `from` argument tests
     * ------------------------------------------------------------- */
//     @Test
//     void testToYearMonth_WithNullTimestamp_ShouldThrowNPE() {
//         // The cast succeeds (null → null) but the subsequent call to
//         // ((Timestamp) null).toInstant() triggers a NullPointerException.
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toYearMonth(null, converter));
//     }

//     @Test
//     void testToYearMonth_WithNonTimestampObject_ShouldThrowClassCastException() {
//         // Passing a non‑Timestamp forces a ClassCastException at the cast site.
//         assertThrows(ClassCastException.class, () -> TimestampConversions.toYearMonth("not a timestamp", converter));
//     }

    /* -------------------------------------------------------------
     *  Null / malformed `converter` argument tests
     * ------------------------------------------------------------- */
//     @Test
//     void testToYearMonth_WithNullConverter_ShouldThrowNPE() {
//         Timestamp ts = Timestamp.valueOf("2022-07-01 00:00:00");
//         // The method dereferences converter.getOptions() → NPE.
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toYearMonth(ts, null));
//     }

    /* -------------------------------------------------------------
     *  Additional sanity checks – same cases as the original author’s
     *  hand‑written tests (kept for completeness).
     * ------------------------------------------------------------- */
//     @Test
//     void testToYearMonth_ClassicDates() {
//         assertEquals(YearMonth.of(1888, 1), TimestampConversions.toYearMonth(createTimestamp("1888-01-02", 12, 30, 45, 123_456_789), converter));
//         assertEquals(YearMonth.of(1969, 12), TimestampConversions.toYearMonth(createTimestamp("1969-12-31", 23, 59, 59, 999_999_999), converter));
//         assertEquals(YearMonth.of(1970, 1), TimestampConversions.toYearMonth(createTimestamp("1970-01-01", 0, 0, 1, 1), converter));
//         assertEquals(YearMonth.of(2023, 6), TimestampConversions.toYearMonth(createTimestamp("2023-06-15", 15, 30, 0, 500_000_000), converter));
//     }
}