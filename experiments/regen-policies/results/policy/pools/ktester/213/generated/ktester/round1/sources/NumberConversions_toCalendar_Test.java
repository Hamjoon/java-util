package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toCalendar_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class provides a no‑arg constructor that sets up the default
        // built‑in conversion options, so we can use it directly.
//         converter = new Converter();
    }

    private static Stream<Arguments> longValuesProvider() {
        return Stream.of(Arguments.of(123_456_789L), Arguments.of(0L), Arguments.of(Long.MAX_VALUE));
    }

    private static Stream<Arguments> stringValuesProvider() {
        return Stream.of(Arguments.of("1609459200000"), Arguments.of("-86400000"));
    }

    private static Stream<Arguments> numericTypesProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(42), 42L), Arguments.of(Double.valueOf(3.14), 3L), Arguments.of(new BigDecimal("12345.67"), 12345L), Arguments.of(new BigInteger("9876543210"), 9876543210L));
    }

    private static Stream<Arguments> dateTimeObjectsProvider() {
        ZoneId systemZone = ZoneId.systemDefault();
        // Fixed instant: 2022‑01‑01T00:00:00Z
        Instant instant = Instant.ofEpochMilli(1_640_995_200_000L);
        Date date = Date.from(instant);
        LocalDateTime ldt = LocalDateTime.ofInstant(instant, systemZone);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, systemZone);
        OffsetDateTime odt = OffsetDateTime.ofInstant(instant, systemZone);
        LocalDate ld = LocalDate.of(2022, 1, 1);
        long ldMillis = ld.atStartOfDay(systemZone).toInstant().toEpochMilli();
        return Stream.of(Arguments.of(date, date.getTime()), Arguments.of(instant, instant.toEpochMilli()), Arguments.of(ldt, ldt.atZone(systemZone).toInstant().toEpochMilli()), Arguments.of(zdt, zdt.toInstant().toEpochMilli()), Arguments.of(odt, odt.toInstant().toEpochMilli()), Arguments.of(ld, ldMillis));
    }

    @Test
    void toCalendar_fromLong_returnsCalendarWithSameMillis() {
        // 2022‑01‑01T00:00:00Z
        long epochMillis = 1_640_995_200_000L;
        Calendar cal = NumberConversions.toCalendar(epochMillis, converter);
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar time should match the supplied long value");
    }

    @Test
    void toCalendar_fromStringNumber_returnsCalendarWithParsedMillis() {
        // same instant as above
        String epochString = "1640995200000";
        Calendar cal = NumberConversions.toCalendar(epochString, converter);
        assertNotNull(cal);
        assertEquals(Long.parseLong(epochString), cal.getTimeInMillis());
    }

    @Test
    void toCalendar_fromDate_returnsCalendarWithSameInstant() {
        Date date = new Date(1_640_995_200_000L);
        Calendar cal = NumberConversions.toCalendar(date, converter);
        assertNotNull(cal);
        assertEquals(date.getTime(), cal.getTimeInMillis());
    }

    @Test
    void toCalendar_fromNull_returnsEpochCalendar() {
        Calendar cal = NumberConversions.toCalendar(null, converter);
        assertNotNull(cal);
        assertEquals(0L, cal.getTimeInMillis(), "Null source should be converted to epoch (0 ms) Calendar");
    }

    @ParameterizedTest(name = "[{index}] number type {0}")
    @MethodSource("numericTypesProvider")
    void toCalendar_fromNumberTypes_returnsCalendarWithTruncatedMillis(Object value, long expected) {
        Calendar cal = NumberConversions.toCalendar(value, converter);
        assertNotNull(cal);
        assertEquals(expected, cal.getTimeInMillis(), "Numeric conversion should truncate/floor to long");
    }

    @ParameterizedTest(name = "[{index}] date/time object {0}")
    @MethodSource("dateTimeObjectsProvider")
    void toCalendar_fromDateAndTimeObjects_returnsExpectedMillis(Object value, long expectedMillis) {
        Calendar cal = NumberConversions.toCalendar(value, converter);
        assertNotNull(cal);
        assertEquals(expectedMillis, cal.getTimeInMillis(), "Conversion from " + value.getClass().getSimpleName() + " should match expected epoch millis");
    }

    @Test
    void toCalendar_fromCalendar_copiesTimeInMillis() {
        Calendar source = Calendar.getInstance();
        source.setTimeInMillis(1_600_000_000_000L);
        Calendar result = NumberConversions.toCalendar(source, converter);
        assertNotNull(result);
        assertEquals(source.getTimeInMillis(), result.getTimeInMillis(), "Resulting Calendar should have the same epoch millis as the source");
    }

//     @ParameterizedTest(name = "[{index}] invalid string \"{0}\"")
//     @ValueSource(strings = { "notANumber", "   ", "123abc" })
//     void toCalendar_invalidString_throwsConversionException(String badString) {
//         assertThrows(ConversionException.class, () -> NumberConversions.toCalendar(badString, converter), "Parsing an invalid numeric string should throw ConversionException");
//     }

//     @Test
//     void toCalendar_nullSource_throwsConversionException() {
//         assertThrows(ConversionException.class, () -> NumberConversions.toCalendar(null, converter), "Null source should cause a ConversionException");
//     }

//     @Test
//     void toCalendar_unsupportedObject_throwsConversionException() {
//         Object unsupported = new Object();
//         assertThrows(ConversionException.class, () -> NumberConversions.toCalendar(unsupported, converter), "Unsupported source type should cause a ConversionException");
//     }

//     @Test
//     void toCalendar_booleanSource_throwsConversionException() {
//         assertThrows(ConversionException.class, () -> NumberConversions.toCalendar(Boolean.TRUE, converter), "Boolean source should cause a ConversionException");
//     }

//     @Test
//     void toCalendar_arraySource_throwsConversionException() {
//         int[] arr = { 1, 2, 3 };
//         assertThrows(ConversionException.class, () -> NumberConversions.toCalendar(arr, converter), "Array source should cause a ConversionException");
//     }

//     @Test
//     void toCalendar_numberOverflow_bigInteger_throwsConversionException() {
//         BigInteger tooBig = new BigInteger("9223372036854775808");
//         assertThrows(ConversionException.class, () -> NumberConversions.toCalendar(tooBig, converter), "Overflowing BigInteger should cause a ConversionException");
//     }

//     @Test
//     void toCalendar_numberOverflow_bigDecimal_throwsConversionException() {
//         BigDecimal tooBig = new BigDecimal("9223372036854775808");
//         assertThrows(ConversionException.class, () -> NumberConversions.toCalendar(tooBig, converter), "Overflowing BigDecimal should cause a ConversionException");
//     }

    @Test
    void toCalendar_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toCalendar(123L, null), "Passing a null Converter should result in NullPointerException");
    }

    @Test
    void toCalendar_converterThrowsRuntimeException_propagates(@Mock Converter exceptionThrowingConverter) {
        when(exceptionThrowingConverter.convert(any(), any())).thenThrow(new RuntimeException("converter failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> NumberConversions.toCalendar(456L, exceptionThrowingConverter), "Exception from Converter should propagate unchanged");
        assertEquals("converter failure", ex.getMessage());
    }
}