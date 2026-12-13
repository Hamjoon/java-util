package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toDate_Test {

    /**
     * Converter used for the tests – the {@code toDate} method does not actually use it,
     *  but the signature requires it.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The default options are sufficient for these simple tests.
        converter = new Converter(new DefaultConverterOptions());
    }

    /**
     * Helper that creates a {@link Timestamp} from a ISO‑date string and time components.
     */
    private static Timestamp createTimestamp(String isoDate, int hour, int minute, int second, int nanos) {
        return Timestamp.from(LocalDate.parse(isoDate).atTime(hour, minute, second, nanos).atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * Provides valid conversion scenarios.
     *
     * <ul>
     *   <li>Epoch Timestamp (0 ms) → Date at epoch.</li>
     *   <li>Specific Timestamp with milliseconds → matching Date, using a {@code null} converter.</li>
     *   <li>Maximum long value Timestamp → Date representing that instant.</li>
     * </ul>
     */
    private static Stream<Arguments> validConversionProvider() {
        Timestamp epochTs = new Timestamp(0L);
        Date epochDate = new Date(0L);
        Timestamp specificTs = Timestamp.valueOf("2023-08-15 12:34:56.789");
        Date specificDate = Date.from(specificTs.toInstant());
        Timestamp maxTs = new Timestamp(Long.MAX_VALUE);
        Date maxDate = Date.from(maxTs.toInstant());
        return Stream.of(// case 1 – epoch
        Arguments.of(epochTs, new Converter(new DefaultConverterOptions()), epochDate), // case 2 – specific instant, null converter (converter argument is unused)
        Arguments.of(specificTs, null, specificDate), // case 3 – extreme value
        Arguments.of(maxTs, new Converter(new DefaultConverterOptions()), maxDate));
    }

    /**
     * Provides scenarios that must result in an exception.
     *
     * <ul>
     *   <li>String input → {@link ClassCastException}.</li>
     *   <li>Arbitrary Object → {@link ClassCastException}.</li>
     *   <li>Null input → {@link NullPointerException}.</li>
     * </ul>
     */
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// case 1 – String instead of Timestamp
        Arguments.of("not a timestamp", new Converter(new DefaultConverterOptions()), ClassCastException.class), // case 2 – generic Object
        Arguments.of(new Object(), null, ClassCastException.class), // case 3 – null source
        Arguments.of(null, new Converter(new DefaultConverterOptions()), NullPointerException.class));
    }

    @Test
    void testToDateSimple() {
        Timestamp ts = createTimestamp("2023-06-15", 12, 30, 45, 123_456_789);
        Date expected = Date.from(ts.toInstant());
        Date actual = TimestampConversions.toDate(ts, converter);
        assertEquals(expected, actual, "Converted Date should match the instant of the source Timestamp");
    }

    @Test
    void testToDateEpochBoundary() {
        // Timestamp representing the exact start of the Unix epoch (1970‑01‑01T00:00:00Z)
        Timestamp ts = new Timestamp(0L);
        Date expected = new Date(0L);
        Date actual = TimestampConversions.toDate(ts, converter);
        assertEquals(expected, actual, "Conversion of epoch Timestamp should yield epoch Date");
    }

    @Test
    void testToDateWithNanoseconds() {
        // Timestamp with a non‑zero nanosecond component – the Date only stores milliseconds,
        // so the nanoseconds are truncated to the nearest millisecond.
        Timestamp ts = createTimestamp("1999-12-31", 23, 59, 59, 987_654_321);
        // Date.from handles truncation internally
        Date expected = Date.from(ts.toInstant());
        Date actual = TimestampConversions.toDate(ts, converter);
        assertEquals(expected, actual, "Date should reflect the millisecond‑precision instant of the Timestamp");
    }

    @Test
    void testToDateFutureDate() {
        Timestamp ts = createTimestamp("2100-01-01", 0, 0, 0, 0);
        Date expected = Date.from(ts.toInstant());
        Date actual = TimestampConversions.toDate(ts, converter);
        assertEquals(expected, actual, "Future Timestamp should be converted correctly to Date");
    }

    @Test
    void testToDateNullInput() {
        // According to the contract of TimestampConversions, a null source would cause a
        // NullPointerException when the method attempts to call toInstant() on the null reference.
        Assertions.assertThrows(NullPointerException.class, () -> {
            TimestampConversions.toDate(null, converter);
        });
    }

    @ParameterizedTest(name = "[{index}] Valid conversion: {0} → {2}")
    @MethodSource("validConversionProvider")
    void testToDateValidConversions(Timestamp from, Converter conv, Date expected) {
        Date actual = TimestampConversions.toDate(from, conv);
        assertEquals(expected, actual, () -> "Expected Date " + expected + " but got " + actual + " for input Timestamp " + from);
    }

    @ParameterizedTest(name = "[{index}] Exception case: from={0}, converter={1}")
    @MethodSource("exceptionProvider")
    void testToDateExceptionCases(Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> TimestampConversions.toDate(from, conv), () -> "Expected " + expectedException.getSimpleName() + " when converting " + from);
    }
}
