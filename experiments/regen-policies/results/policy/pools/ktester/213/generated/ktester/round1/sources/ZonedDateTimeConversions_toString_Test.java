package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.format.DateTimeFormatter;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toString_Test {

    // to satisfy the method signature.
    @Mock
    private Converter mockConverter;

    private static ZonedDateTime sampleZonedDateTime;

    private static String expectedString;

    @BeforeAll
    static void setupBeforeAll() {
        // Create a deterministic ZonedDateTime instance for repeatable tests.
        sampleZonedDateTime = ZonedDateTime.of(// year
        2023, // month
        5, // day
        17, // hour
        14, // minute
        30, // second
        45, // nano
        123_456_789, ZoneId.of("UTC"));
        expectedString = sampleZonedDateTime.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
    }

    private static Stream<Arguments> provideToStringSuccessCases() {
        return Stream.of(// 1. Standard UTC ZonedDateTime
        Arguments.of(ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 123_456_789, ZoneId.of("UTC")), null, "2023-05-15T10:30:45.123456789Z"), // 2. Fixed offset (no region ID)
        Arguments.of(ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneOffset.ofHoursMinutes(5, 30)), null, "2023-05-15T10:30:45+05:30"), // 3. Leap day in Europe/Paris
        Arguments.of(ZonedDateTime.of(2020, 2, 29, 23, 59, 59, 999_999_999, ZoneId.of("Europe/Paris")), null, "2020-02-29T23:59:59.999999999+01:00[Europe/Paris]"), // 4. Minimum supported year (0001) in UTC
        Arguments.of(ZonedDateTime.of(1, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC")), null, "0001-01-01T00:00:00Z"), // 5. DST fallback in America/New_York (earlier offset -04:00)
        Arguments.of(ZonedDateTime.of(2023, 11, 5, 1, 30, 0, 0, ZoneId.of("America/New_York")), null, "2023-11-05T01:30:00-04:00[America/New_York]"), // 6. Non‑null Converter (ignored by the method)
        Arguments.of(ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 0, ZoneId.of("UTC")), Mockito.mock(Converter.class), "2023-05-15T10:30:45Z"));
    }

    private static Stream<Arguments> provideToStringExceptionCases() {
        return Stream.of(// Null source → NullPointerException (cast fails)
        Arguments.of(null, null, NullPointerException.class), // Wrong type (String) → ClassCastException when casting to ZonedDateTime
        Arguments.of("2023-05-15T10:30:45Z", null, ClassCastException.class));
    }

    @Test
    void toString_returnsIsoZonedDateTimeString() {
        // GIVEN – a valid ZonedDateTime and a (mocked) Converter
        Object from = sampleZonedDateTime;
        // WHEN – invoking the static conversion method
        String result = ZonedDateTimeConversions.toString(from, mockConverter);
        // THEN – the result must match the ISO‑8601 representation
        assertEquals(expectedString, result);
    }

    @Test
    void toString_nullInput_throwsNullPointerException() {
        // GIVEN – a null source object
        Object from = null;
        // WHEN / THEN – the method should throw NPE because it attempts to call
        //                format() on a null ZonedDateTime.
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toString(from, mockConverter));
    }

    /**
     * Parameterized tests for successful conversions **
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideToStringSuccessCases")
    void toString_successfulConversion(Object from, Converter converter, String expected) {
        // WHEN
        String actual = ZonedDateTimeConversions.toString(from, converter);
        // THEN
        assertEquals(expected, actual);
    }

    /**
     * Parameterized tests for exceptional scenarios **
     */
    @ParameterizedTest(name = "{index}: expects {2}")
    @MethodSource("provideToStringExceptionCases")
    void toString_exceptionalCases(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toString(from, converter));
    }
}
