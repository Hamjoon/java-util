package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DateConversions_toCalendar_Test {

    /**
     * Shared {@link Converter} used by all test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the default converter instance – this mirrors the behaviour of DefaultConverter.INSTANCE.
//         converter = DefaultConverter.INSTANCE;
    }

    /**
     * Parameter provider for the {@code toCalendar_fromDate} group.
     */
    private static Stream<Arguments> dateProvider() {
        return Stream.of(Arguments.of(new Date(0L), 0L, "epoch (0 ms)"), Arguments.of(new Date(Long.MAX_VALUE), Long.MAX_VALUE, "maximum long value"), Arguments.of(new Date(-1L), -1L, "one millisecond before the epoch"));
    }

    /**
     * Verify that a {@link Long} value (epoch milliseconds) is correctly turned into a {@link Calendar}.
     */
    @Test
    void toCalendar_fromLong_returnsCalendarWithSameTime() {
        // given
        // 2022‑01‑01T00:00:00Z
        long epochMillis = 1_640_995_200_000L;
        // when
        Calendar cal = DateConversions.toCalendar(epochMillis, converter);
        // then
        assertNotNull(cal, "Resulting Calendar should not be null");
        assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar should contain the same epoch milliseconds as the source Long");
    }

    /**
     * Verify that a {@link Date} instance is correctly turned into a {@link Calendar}.
     */
    @Test
    void toCalendar_fromDate_returnsCalendarWithSameTime() {
        // given
        // same instant as above
        Date date = new Date(1_640_995_200_000L);
        // when
        Calendar cal = DateConversions.toCalendar(date, converter);
        // then
        assertNotNull(cal);
        assertEquals(date.getTime(), cal.getTimeInMillis(), "Calendar should contain the same epoch milliseconds as the source Date");
    }

    /**
     * Verify that an {@link Integer} is converted to a {@link Calendar} using its long value.
     */
    @Test
    void toCalendar_fromInteger_returnsCalendarWithConvertedLong() {
        // given
        // seconds, not ms – but Converter will treat as long value
        Integer intMillis = Integer.valueOf(1_640_995_200);
        long expected = intMillis.longValue();
        // when
        Calendar cal = DateConversions.toCalendar(intMillis, converter);
        // then
        assertNotNull(cal);
        assertEquals(expected, cal.getTimeInMillis(), "Calendar should contain the long value derived from the source Integer");
    }

    /**
     * Verify that a {@code null} source yields a Calendar representing the epoch (0 ms).
     * The conversion framework returns 0 for null numeric targets.
     */
    @Test
    void toCalendar_fromNull_returnsEpochCalendar() {
        // given
        Object source = null;
        // when
        Calendar cal = DateConversions.toCalendar(source, converter);
        // then
        assertNotNull(cal);
        assertEquals(0L, cal.getTimeInMillis(), "Calendar created from null should represent the epoch (0 ms)");
    }

//     @ParameterizedTest(name = "Convert Date {2} → Calendar")
//     @MethodSource("dateProvider")
//     void toCalendar_fromDate_variations(Date inputDate, long expectedMillis, String description) {
//         // when
//         Calendar cal = DateConversions.toCalendar(inputDate, DefaultConverter.INSTANCE);
//         // then
//         assertNotNull(cal, "Calendar should not be null for " + description);
//         assertEquals(expectedMillis, cal.getTimeInMillis(), "Calendar timeInMillis should match the Date value for " + description);
//     }

//     @Test
//     void toCalendar_nullFrom_throwsNullPointerException() {
//         // given
//         Object from = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> DateConversions.toCalendar(from, DefaultConverter.INSTANCE), "Passing a null 'from' argument should cause NullPointerException");
//     }

    @Test
    void toCalendar_nullConverter_throwsNullPointerException() {
        // given
        Date from = new Date(0L);
        // when / then
        assertThrows(NullPointerException.class, () -> DateConversions.toCalendar(from, null), "Providing a null Converter should trigger NullPointerException");
    }

//     @Test
//     void toCalendar_unsupportedType_throwsIllegalArgumentException() {
//         // given
//         Boolean from = Boolean.TRUE;
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(from, DefaultConverter.INSTANCE), "Unsupported source type should result in IllegalArgumentException");
//     }

//     @Test
//     void toCalendar_invalidString_throwsNumberFormatException() {
//         // given
//         String from = "not-a-number";
//         // when / then
//         assertThrows(NumberFormatException.class, () -> DateConversions.toCalendar(from, DefaultConverter.INSTANCE), "Non‑numeric string should cause NumberFormatException");
//     }

//     @Test
//     void toCalendar_stringOutOfRange_throwsNumberFormatException() {
//         // given a numeric string larger than Long.MAX_VALUE
//         // Long.MAX_VALUE + 1
//         String from = "9223372036854775808";
//         // when / then
//         assertThrows(NumberFormatException.class, () -> DateConversions.toCalendar(from, DefaultConverter.INSTANCE), "Out‑of‑range numeric string should cause NumberFormatException");
//     }

//     @Test
//     void toCalendar_nanNumber_throwsIllegalArgumentException() {
//         // given
//         Double from = Double.NaN;
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toCalendar(from, DefaultConverter.INSTANCE), "Converting Double.NaN to a long should raise IllegalArgumentException");
//     }
}