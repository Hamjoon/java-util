package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OffsetTimeConversions_toString_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    private static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(Arguments.of(OffsetTime.of(13, 45, 30, 123_000_000, ZoneOffset.ofHours(2)), null, "13:45:30.123+02:00", "Standard OffsetTime with hour, minute, second, nanosecond and positive offset"), Arguments.of(OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), null, "00:00:00Z", "OffsetTime at midnight UTC (zero offset)"), Arguments.of(OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.ofHoursMinutes(-5, -30)), null, "23:59:59.999999999-05:30", "Maximum time values with a negative offset, preserving nanosecond precision"));
    }

    @Test
    void toString_formatsOffsetTimeWithPositiveOffset() {
        // given
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 0, ZoneOffset.ofHoursMinutes(2, 0));
        String expected = "13:45:30+02:00";
        // when
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);
        // then
        assertEquals(expected, result);
    }

    @Test
    void toString_formatsOffsetTimeWithZeroOffset() {
        // given
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 0, ZoneOffset.UTC);
        String expected = "13:45:30Z";
        // when
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);
        // then
        assertEquals(expected, result);
    }

    @Test
    void toString_nullInput_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> OffsetTimeConversions.toString(nullObj, mockConverter));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalBehaviorProvider")
    void toString_normalBehavior_formatsCorrectly(OffsetTime offsetTime, Converter converter, String expected, String description) {
        // when
        String result = OffsetTimeConversions.toString(offsetTime, converter);
        // then
        assertEquals(expected, result, description);
    }

    @Test
    void toString_invalidType_throwsClassCastException() {
        // given
        Object notAnOffsetTime = "13:45";
        // when / then
        assertThrows(ClassCastException.class, () -> OffsetTimeConversions.toString(notAnOffsetTime, mockConverter));
    }

    @Test
    void toString_converterArgumentIgnored_nonNullConverter() {
        // given
        OffsetTime offsetTime = OffsetTime.of(10, 20, 30, 0, ZoneOffset.ofHours(-3));
        // dummy mock, not used
        Converter nonNullConverter = Mockito.mock(Converter.class);
        // when
        String result = OffsetTimeConversions.toString(offsetTime, nonNullConverter);
        // then
        assertEquals("10:20:30-03:00", result);
    }

    @Test
    void toString_maximumPositiveOffset_formatsCorrectly() {
        // given
        OffsetTime offsetTime = OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHours(14));
        // when
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);
        // then
        assertEquals("12:00:00+14:00", result);
    }

    @Test
    void toString_maximumNegativeOffset_formatsCorrectly() {
        // given
        OffsetTime offsetTime = OffsetTime.of(23, 59, 59, 0, ZoneOffset.ofHours(-12));
        // when
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);
        // then
        assertEquals("23:59:59-12:00", result);
    }

    @Test
    void toString_minuteOnlyPositiveOffset_formatsCorrectly() {
        // given
        OffsetTime offsetTime = OffsetTime.of(1, 2, 3, 0, ZoneOffset.ofHoursMinutes(0, 45));
        // when
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);
        // then
        assertEquals("01:02:03+00:45", result);
    }

    @Test
    void toString_minuteOnlyNegativeOffset_formatsCorrectly() {
        // given
        OffsetTime offsetTime = OffsetTime.of(4, 5, 6, 0, ZoneOffset.ofHoursMinutes(0, -30));
        // when
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);
        // then
        assertEquals("04:05:06-00:30", result);
    }

    @Test
    void toString_noFractionalSeconds_omitsDecimalPoint() {
        // given
        OffsetTime offsetTime = OffsetTime.of(9, 15, 0, 0, ZoneOffset.ofHours(2));
        // when
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);
        // then
        assertEquals("09:15:00+02:00", result);
    }

    @Test
    void toString_halfSecondFraction_formatsSingleDecimalDigit() {
        // given
        OffsetTime offsetTime = OffsetTime.of(11, 22, 33, 500_000_000, ZoneOffset.ofHours(1));
        // when
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);
        // then
        assertEquals("11:22:33.5+01:00", result);
    }
}
