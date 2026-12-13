package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toString_Test {

    /**
     * Mocked Converter – the method does not use it, but it must be supplied.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Converter for each test (unless a test explicitly provides its own instance).
        converter = mock(Converter.class);
    }

    private static Stream<Arguments> validInputProvider() {
        return Stream.of(Arguments.of("Standard LocalDateTime with milliseconds – should be formatted using ISO_LOCAL_DATE_TIME.", LocalDateTime.of(2023, 3, 15, 10, 30, 45, 123_000_000), "2023-03-15T10:30:45.123"), Arguments.of("Leap‑day midnight with zero nanoseconds – verifies that trailing fraction is omitted when nanos are zero.", LocalDateTime.of(2020, 2, 29, 0, 0, 0, 0), "2020-02-29T00:00:00"), Arguments.of("Maximum nanosecond precision – ensures the formatter includes the full 9‑digit fraction.", LocalDateTime.of(1999, 12, 31, 23, 59, 59, 999_999_999), "1999-12-31T23:59:59.999999999"));
    }

    private static Stream<Arguments> yearEdgeCaseProvider() {
        return Stream.of(Arguments.of("Very early year (single‑digit) should be zero‑padded to four digits.", LocalDateTime.of(5, 1, 2, 3, 4, 5, 0), "0005-01-02T03:04:05"), Arguments.of("Negative (BC) year should be formatted with a leading minus sign and four‑digit absolute year.", LocalDateTime.of(-1, 12, 31, 23, 59, 59, 0), "-0001-12-31T23:59:59"), Arguments.of("Three‑digit year padded to four digits; nanosecond of 1 should produce a nine‑digit fraction with leading zeros.", LocalDateTime.of(999, 12, 31, 23, 59, 59, 1), "0999-12-31T23:59:59.000000001"));
    }

    @Test
    void toString_formatsLocalDateTimeUsingIsoLocalDateTime() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 14, 30, 45, 123_000_000);
        String expected = ldt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        // WHEN
        String actual = LocalDateTimeConversions.toString(ldt, converter);
        // THEN
        assertEquals(expected, actual, "The ISO_LOCAL_DATE_TIME string should match the expected format");
    }

    @Test
    void toString_nullInput_throwsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toString(nullObj, converter), "Passing null should result in a NullPointerException");
    }

    /* -------------------------------------------------
     *  Valid inputs – normal formatting scenarios
     * ------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validInputProvider")
    void toString_validInputs(String description, LocalDateTime input, String expected) {
        // GIVEN the mock converter (ignored by the method)
        // WHEN
        String actual = LocalDateTimeConversions.toString(input, converter);
        // THEN
        assertEquals(expected, actual, description);
    }

    /* -------------------------------------------------
     *  Edge‑case year formatting
     * ------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("yearEdgeCaseProvider")
    void toString_yearFormattingEdgeCases(String description, LocalDateTime input, String expected) {
        // GIVEN a mock converter (ignored)
        // WHEN
        String actual = LocalDateTimeConversions.toString(input, converter);
        // THEN
        assertEquals(expected, actual, description);
    }

    /* -------------------------------------------------
     *  Null `from` parameter
     * ------------------------------------------------- */
    @Test
    void toString_nullFrom_throwsNullPointerException() {
        // GIVEN a null source object
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toString(nullObj, converter), "Passing null should result in a NullPointerException");
    }

    /* -------------------------------------------------
     *  Non‑LocalDateTime input – expect ClassCastException
     * ------------------------------------------------- */
    @Test
    void toString_nonLocalDateTimeInput_throwsClassCastException() {
        // GIVEN an object that is not a LocalDateTime
        Integer notALocalDateTime = Integer.valueOf(42);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateTimeConversions.toString(notALocalDateTime, converter), "Providing a non‑LocalDateTime should trigger a ClassCastException");
    }

    /* -------------------------------------------------
     *  Non‑null converter argument – should be ignored
     * ------------------------------------------------- */
    @Test
    void toString_nonNullConverterIgnored() {
        // GIVEN a real (non‑mock) Converter instance; the method does not use it.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        Converter realConverter = new Converter(new ConverterOptions() {
        });
        LocalDateTime ldt = LocalDateTime.of(2022, 8, 15, 12, 0, 0, 0);
        String expected = "2022-08-15T12:00:00";
        // WHEN
        String actual = LocalDateTimeConversions.toString(ldt, realConverter);
        // THEN
        assertEquals(expected, actual, "The converter argument is ignored; output must match ISO formatting");
    }
}
