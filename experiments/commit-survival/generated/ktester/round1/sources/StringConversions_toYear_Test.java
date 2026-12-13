package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Method;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;

class StringConversions_toYear_Test {

    /**
     * Shared Converter used for all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The no‑arg constructor no longer exists; use the default options.
//         converter = new Converter(new ConverterOptions());
    }

    static Stream<Arguments> validStringParsingProvider() {
        return Stream.of(Arguments.of("2023", Year.of(2023)), Arguments.of("   1999   ", Year.of(1999)), Arguments.of("+2020", Year.of(2020)), Arguments.of("-44", Year.of(-44)), Arguments.of("0005", Year.of(5)));
    }

    static Stream<String> blankStringProvider() {
        return Stream.of(null, "   ");
    }

    static Stream<String> invalidNumericStringProvider() {
        return Stream.of(// non‑numeric characters
        "20a3", // overflow beyond Integer.MAX_VALUE
        "2147483648", // pure garbage
        "notayear");
    }

    static Stream<Arguments> fallbackConversionProvider() {
        // Calendar set to UTC and year 1995
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(1995, Calendar.JANUARY, 1);
        return Stream.of(// epoch
        Arguments.of(new Date(0L), Year.of(1970)), Arguments.of(LocalDate.of(2025, 3, 15), Year.of(2025)), Arguments.of(cal, Year.of(1995)));
    }

    @Test
    void toYear_parsesSimpleFourDigitString() {
        Object input = "2023";
        Year result = StringConversions.toYear(input, converter);
        assertNotNull(result);
        assertEquals(2023, result.getValue());
    }

    @Test
    void toYear_trimsWhitespaceAndParses() {
        Object input = "   1999   ";
        Year result = StringConversions.toYear(input, converter);
        assertNotNull(result);
        assertEquals(1999, result.getValue());
    }

    @Test
    void toYear_blankStringReturnsNull() {
        Object input = "   ";
        Year result = StringConversions.toYear(input, converter);
        assertNull(result, "Blank/whitespace‑only strings should yield null");
    }

    @Test
    void toYear_invalidNumericStringReturnsNull() {
        Object input = "abcd";
        Year result = StringConversions.toYear(input, converter);
        assertNull(result, "Unparseable strings should yield null");
    }

    @Test
    void toYear_stringRepresentingZonedDateTimeIsConvertedViaZonedDateTime() {
        // ISO‑8601 format that the built‑in Converter can turn into a ZonedDateTime
        Object input = "2022-05-10T15:30:00Z";
        Year result = StringConversions.toYear(input, converter);
        assertNotNull(result);
        assertEquals(2022, result.getValue());
    }

    @Test
    void toYear_nullInputReturnsNull() {
        Object input = null;
        Year result = StringConversions.toYear(input, converter);
        assertNull(result, "A null input should result in a null Year");
    }

    @Test
    void toYear_nonStringObjectThrowsClassCastException() {
        Object notAString = Integer.valueOf(2021);
        assertThrows(ClassCastException.class, () -> StringConversions.toYear(notAString, converter));
    }

    /**
     * Simple numeric strings – positive, padded, with surrounding whitespace.
     */
    @ParameterizedTest(name = "[{index}] input={0}")
    @MethodSource("validStringParsingProvider")
    void toYear_parsesValidStrings(String input, Year expected) {
        Year result = StringConversions.toYear(input, converter);
        assertNotNull(result);
        assertEquals(expected, result);
    }

    /**
     * Blank or whitespace‑only strings – should result in {@code null}.
     */
    @ParameterizedTest(name = "[{index}] input={0}")
    @MethodSource("blankStringProvider")
    void toYear_blankOrNullStringsReturnNull(String input) {
        Year result = StringConversions.toYear(input, converter);
        assertNull(result, "Blank or null strings must yield null");
    }

    /**
     * Strings that cannot be parsed as a number and are not convertible to a {@code ZonedDateTime}.
     */
    @ParameterizedTest(name = "[{index}] input={0}")
    @MethodSource("invalidNumericStringProvider")
    void toYear_invalidNumericStringsThrowIllegalArgumentException(String input) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYear(input, converter));
        // The cause should be a NumberFormatException (or a subclass thereof).
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof NumberFormatException, "Cause must be NumberFormatException, but was " + ex.getCause());
    }

    /**
     * Fallback conversion via {@code ZonedDateTime} for supported types.
     */
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("fallbackConversionProvider")
    void toYear_fallbackConversionToZonedDateTime(Object from, Year expected) {
        Year result = StringConversions.toYear(from, converter);
        assertNotNull(result);
        assertEquals(expected, result);
    }

    @Test
    void toYear_unconvertibleStringReturnsNull() {
        // "abcd" cannot be parsed as a number and cannot be turned into a ZonedDateTime.
        String input = "abcd";
        Year result = StringConversions.toYear(input, converter);
        assertNull(result);
    }

//     @Test
//     void toYear_fallbackReturnsNullWhenConverterCannotProduceZonedDateTime() throws Exception {
//         // Mock the static method Converter.toZonedDateTime to return null.
//         try (MockedStatic<Converter> mocked = mockStatic(Converter.class)) {
//             mocked.when(() -> Converter.toZonedDateTime(any(), any())).thenReturn(null);
//             String input = "xyz";
//             Year result = StringConversions.toYear(input, converter);
//             assertNull(result, "When toZonedDateTime returns null the method must return null");
//         }
//     }

    @Test
    void toYear_exceptionMessageContainsOriginalInput() {
        String input = "notayear";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toYear(input, converter));
        assertTrue(ex.getMessage().contains(input), "Exception message should contain the original input value");
    }

    /**
     * Reflection helper used only for the rare case where we need to stub the
     * {@code toZonedDateTime} static method on a {@code Converter} spy.
     * This method is not part of the public API and therefore accessed via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T invokeStatic(Class<?> clazz, String methodName, Object... args) throws Exception {
        Method m = clazz.getDeclaredMethod(methodName, Object.class, Converter.class);
        m.setAccessible(true);
        return (T) m.invoke(null, args);
    }
}