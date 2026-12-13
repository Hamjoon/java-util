package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DateTimeException;
import java.util.stream.Stream;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class MapConversions_toLocalDate_Test {

    /**
     * Real Converter used for the fallback‑path test.
     */
    private Converter realConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a real Converter with default options for tests that need the real implementation.
        // The library provides a no‑arg {@code ConverterOptions} constructor.
//         realConverter = new Converter(new ConverterOptions());
    }

    /**
     * Provides a mixture of numeric and string inputs for the explicit year/month/day
     * conversion test.
     */
//     private static Stream<Arguments> provideSuccessfulNumericAndStringInputs() {
//         // A real converter is required for the string‑to‑int conversion path.
//         Converter real = new Converter(new ConverterOptions());
//         return Stream.of(// integer values
//         Arguments.of(2023, 5, 10, real, LocalDate.of(2023, 5, 10)), // string values that represent numbers
//         Arguments.of("2023", "5", "10", real, LocalDate.of(2023, 5, 10)));
//     }

    /**
     * Verify that when the input map contains the keys {@code year}, {@code month} and {@code day},
     * {@code MapConversions.toLocalDate} uses the supplied {@link Converter} to convert each component
     * and returns the expected {@link LocalDate}.
     */
    @Test
    void testToLocalDate_WithYearMonthDay_ReturnsLocalDate(@Mock Converter mockConverter) {
        // GIVEN – a map with explicit year, month and day entries
        Map<String, Object> map = new HashMap<>();
        map.put("year", 2020);
        map.put("month", 12);
        map.put("day", 25);
        // AND – a mock converter that simply returns the supplied integer values
        when(mockConverter.convert(2020, int.class)).thenReturn(2020);
        when(mockConverter.convert(12, int.class)).thenReturn(12);
        when(mockConverter.convert(25, int.class)).thenReturn(25);
        // WHEN – the method under test is invoked
        LocalDate result = MapConversions.toLocalDate(map, mockConverter);
        // THEN – the result matches the expected LocalDate
        assertEquals(LocalDate.of(2020, 12, 25), result);
        // AND – the converter was called exactly three times with the correct arguments
        verify(mockConverter, times(1)).convert(2020, int.class);
        verify(mockConverter, times(1)).convert(12, int.class);
        verify(mockConverter, times(1)).convert(25, int.class);
        verifyNoMoreInteractions(mockConverter);
    }

    /**
     * Verify the fallback path: when the map does not contain {@code year}, {@code month} and {@code day},
     * the method delegates to {@code fromMap}. Supplying a map with a {@code date} entry that already holds a
     * {@link LocalDate} should result in that same instance being returned.
     */
    @Test
    void testToLocalDate_MissingYearMonthDay_DelegatesToFromMap() {
        // GIVEN – a map that only contains a "date" key with a LocalDate value
        LocalDate expected = LocalDate.of(2021, 5, 10);
        Map<String, Object> map = new HashMap<>();
        map.put("date", expected);
        // WHEN – the method under test is invoked with a real Converter
        LocalDate result = MapConversions.toLocalDate(map, realConverter);
        // THEN – the result is the LocalDate supplied in the map
        assertEquals(expected, result);
    }

    /**
     * Exception propagation from {@link Converter}: the converter throws a
     * {@link NumberFormatException} while converting the {@code year} value.
     */
    @Test
    void testExceptionPropagationFromConverter(@Mock Converter mockConverter) {
        Map<String, Object> map = new HashMap<>();
        map.put("year", "not-a-number");
        map.put("month", 5);
        map.put("day", 10);
        when(mockConverter.convert("not-a-number", int.class)).thenThrow(new NumberFormatException("For input string: \"not-a-number\""));
        assertThrows(NumberFormatException.class, () -> MapConversions.toLocalDate(map, mockConverter));
        verify(mockConverter, times(1)).convert("not-a-number", int.class);
        // The method never reaches month/day conversion.
        verifyNoMoreInteractions(mockConverter);
    }

    /**
     * Parameterised test for successful conversion when the map contains
     * numeric values (either as {@link Integer} or as numeric {@link String}s).
     */
    @ParameterizedTest(name = "[{index}] year={0}, month={1}, day={2} (as {3})")
    @MethodSource("provideSuccessfulNumericAndStringInputs")
    void testSuccessfulConversionExplicitYearMonthDay(Object year, Object month, Object day, Converter converter, LocalDate expected) {
        Map<String, Object> map = new HashMap<>();
        map.put("year", year);
        map.put("month", month);
        map.put("day", day);
        LocalDate result = MapConversions.toLocalDate(map, converter);
        assertEquals(expected, result);
    }

    /**
     * Successful conversion via the {@code date} key.  The map contains a
     * string that the real {@link Converter} can turn into a {@link LocalDate}.
     */
    @Test
    void testSuccessfulConversionViaDateKey() {
        Map<String, Object> map = new HashMap<>();
        // ISO‑8601 format
        map.put("date", "2022-12-31");
        LocalDate result = MapConversions.toLocalDate(map, realConverter);
        assertEquals(LocalDate.of(2022, 12, 31), result);
    }

    /**
     * Leap‑year handling – February 29th of a leap year must be accepted.
     */
    @Test
    void testLeapYearHandling() {
        Map<String, Object> map = new HashMap<>();
        map.put("year", 2020);
        map.put("month", 2);
        map.put("day", 29);
        LocalDate result = MapConversions.toLocalDate(map, realConverter);
        assertEquals(LocalDate.of(2020, 2, 29), result);
    }

    /**
     * Invalid month value (13) should cause {@link DateTimeException} to be
     * thrown by {@link LocalDate#of(int, int, int)} and propagated.
     */
    @Test
    void testInvalidMonthThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        map.put("year", 2023);
        map.put("month", 13);
        map.put("day", 1);
        assertThrows(DateTimeException.class, () -> MapConversions.toLocalDate(map, realConverter));
    }

    /**
     * Null map input – the method casts the argument to {@code Map} without a
     * null‑check, therefore a {@link NullPointerException} is expected.
     */
    @Test
    void testNullMapInputThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toLocalDate(null, realConverter));
    }

    /**
     * Empty map – neither {@code year/month/day} nor {@code date} are present,
     * so {@code fromMap} cannot find a matching key set and must throw
     * {@link IllegalArgumentException}.
     */
    @Test
    void testEmptyMapThrowsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalDate(map, realConverter));
    }

    /**
     * Class‑cast failure – the {@code from} argument is not a {@link Map}.
     * The method performs an unchecked cast, which results in a
     * {@link ClassCastException}.
     */
    @Test
    void testClassCastFailureWhenFromIsNotMap() {
        Object notAMap = new String[] { "not", "a", "map" };
        assertThrows(ClassCastException.class, () -> MapConversions.toLocalDate(notAMap, realConverter));
    }

    /**
     * Partial key set without {@code date} – only {@code year} is present.
     * The true branch is skipped and {@code fromMap} cannot match any key set,
     * leading to {@link IllegalArgumentException}.
     */
    @Test
    void testPartialKeySetWithoutDateThrowsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put("year", 2023);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalDate(map, realConverter));
    }

    /**
     * Invalid day value (0) – {@link LocalDate#of} throws {@link DateTimeException}.
     */
    @Test
    void testInvalidDayThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        map.put("year", 2023);
        map.put("month", 5);
        map.put("day", 0);
        assertThrows(DateTimeException.class, () -> MapConversions.toLocalDate(map, realConverter));
    }

    /**
     * Year out of the supported range – {@link LocalDate#of} throws
     * {@link DateTimeException}.
     */
    @Test
    void testYearOutOfSupportedRangeThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        // exceeds LocalDate max year
        map.put("year", 1_000_000_000);
        map.put("month", 1);
        map.put("day", 1);
        assertThrows(DateTimeException.class, () -> MapConversions.toLocalDate(map, realConverter));
    }

    /**
     * Invalid {@code date} string format – the fallback path attempts to parse
     * the string and a {@link DateTimeParseException} is expected.
     */
    @Test
    void testInvalidDateStringFormatThrowsDateTimeParseException() {
        Map<String, Object> map = new HashMap<>();
        // month 13 is illegal
        map.put("date", "2022-13-01");
        assertThrows(DateTimeParseException.class, () -> MapConversions.toLocalDate(map, realConverter));
    }

    /**
     * Null {@link Converter} argument – the method calls {@code converter.convert}
     * without a null‑check, so a {@link NullPointerException} is expected.
     */
    @Test
    void testNullConverterThrowsNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put("year", 2023);
        map.put("month", 5);
        map.put("day", 10);
        assertThrows(NullPointerException.class, () -> MapConversions.toLocalDate(map, null));
    }

    /**
     * Converter throws an unexpected {@link IllegalArgumentException} during
     * conversion – the exception must propagate unchanged.
     */
    @Test
    void testConverterThrowsIllegalArgumentException(@Mock Converter mockConverter) {
        Map<String, Object> map = new HashMap<>();
        map.put("year", 2023);
        map.put("month", 5);
        map.put("day", 10);
        when(mockConverter.convert(any(), eq(int.class))).thenThrow(new IllegalArgumentException("Converter failure"));
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalDate(map, mockConverter));
        verify(mockConverter, times(1)).convert(2023, int.class);
    }
}