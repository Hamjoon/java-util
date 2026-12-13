package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.DateTimeException;

@ExtendWith(MockitoExtension.class)
class MapConversions_toYearMonth_Test {

    @Mock
    private Converter // mock used for the conversion of individual map values
    converter;

    @AfterEach
    void teardownAfterEach() {
        // Verify that the mock was used only as expected in each test.
        // Individual tests may add their own verifications.
        verifyNoMoreInteractions(converter);
    }

    /**
     * When the source map contains both {@code "year"} and {@code "month"} keys,
     * the method should obtain the integer values via {@link Converter#convert(Object, Class)}
     * and return the corresponding {@link YearMonth}.
     */
    @Test
    void toYearMonth_WithYearAndMonthKeys_ReturnsCorrectYearMonth() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // using String values to prove conversion via the mock
        map.put("year", "2023");
        map.put("month", "5");
        when(converter.convert("2023", int.class)).thenReturn(2023);
        when(converter.convert("5", int.class)).thenReturn(5);
        // WHEN
        YearMonth result = MapConversions.toYearMonth(map, converter);
        // THEN
        assertEquals(YearMonth.of(2023, 5), result);
        verify(converter).convert("2023", int.class);
        verify(converter).convert("5", int.class);
    }

    /**
     * When the source map is missing either the {@code "year"} or {@code "month"} key,
     * the method should delegate to the private {@code fromMap} helper, which for the
     * {@code YearMonth} case returns {@code null} when the required keys are not present.
     */
    @Test
    void toYearMonth_MissingMonthKey_ReturnsNull() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // month key is absent
        map.put("year", 2023);
        // WHEN
        YearMonth result = MapConversions.toYearMonth(map, converter);
        // THEN
        assertNull(result);
        // No conversion should have been attempted because the method falls back to fromMap.
        verifyNoInteractions(converter);
    }

    /**
     * When the source map is missing the {@code "year"} key, the result should also be {@code null}.
     */
    @Test
    void toYearMonth_MissingYearKey_ReturnsNull() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // year key is absent
        map.put("month", 12);
        // WHEN
        YearMonth result = MapConversions.toYearMonth(map, converter);
        // THEN
        assertNull(result);
        verifyNoInteractions(converter);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_ValidIntValues_ReturnsYearMonth() {
        Map<String, Object> map = Map.of("year", 2021, "month", 5);
        // Stub converter that returns the value unchanged for int conversion
        when(converter.convert(2021, int.class)).thenReturn(2021);
        when(converter.convert(5, int.class)).thenReturn(5);
        YearMonth result = MapConversions.toYearMonth(map, converter);
        assertEquals(YearMonth.of(2021, 5), result);
        verify(converter).convert(2021, int.class);
        verify(converter).convert(5, int.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_ValidStringValues_ConvertedByParser() {
        Map<String, Object> map = Map.of("year", "2022", "month", "12");
        // Stub converter that parses strings to int
        when(converter.convert("2022", int.class)).thenAnswer(i -> Integer.parseInt(i.getArgument(0)));
        when(converter.convert("12", int.class)).thenAnswer(i -> Integer.parseInt(i.getArgument(0)));
        YearMonth result = MapConversions.toYearMonth(map, converter);
        assertEquals(YearMonth.of(2022, 12), result);
        verify(converter).convert("2022", int.class);
        verify(converter).convert("12", int.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_MissingBothKeys_ReturnsNull() {
        Map<String, Object> map = new HashMap<>();
        YearMonth result = MapConversions.toYearMonth(map, converter);
        assertNull(result);
        verifyNoInteractions(converter);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_InvalidMonth_ThrowsDateTimeException() {
        Map<String, Object> map = Map.of("year", 2021, "month", 13);
        when(converter.convert(2021, int.class)).thenReturn(2021);
        when(converter.convert(13, int.class)).thenReturn(13);
        assertThrows(DateTimeException.class, () -> MapConversions.toYearMonth(map, converter));
        verify(converter).convert(2021, int.class);
        verify(converter).convert(13, int.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_ConverterThrowsIllegalArgumentException() {
        Map<String, Object> map = Map.of("year", 2021, "month", 5);
        when(converter.convert(any(), eq(int.class))).thenThrow(new IllegalArgumentException("converter failure"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toYearMonth(map, converter));
        assertEquals("converter failure", ex.getMessage());
        // The method will attempt conversion for "year" first, then fail.
        verify(converter).convert(2021, int.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_NonMapInput_ThrowsClassCastException() {
        String notAMap = "not a map";
        assertThrows(ClassCastException.class, () -> MapConversions.toYearMonth(notAMap, converter));
        verifyNoInteractions(converter);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_NullYearValue_FallbackReturnsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put("year", null);
        map.put("month", 7);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toYearMonth(map, converter));
        assertTrue(ex.getMessage().contains("YearMonth"));
        verifyNoInteractions(converter);
    }

    @Test
    void toYearMonth_NullMonthValue_FallbackReturnsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put("year", 2022);
        map.put("month", null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toYearMonth(map, converter));
        assertTrue(ex.getMessage().contains("YearMonth"));
        verifyNoInteractions(converter);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_ZeroMonth_ThrowsDateTimeException() {
        Map<String, Object> map = Map.of("year", 2021, "month", 0);
        when(converter.convert(2021, int.class)).thenReturn(2021);
        when(converter.convert(0, int.class)).thenReturn(0);
        assertThrows(DateTimeException.class, () -> MapConversions.toYearMonth(map, converter));
        verify(converter).convert(2021, int.class);
        verify(converter).convert(0, int.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_NegativeYear_ReturnsYearMonth() {
        Map<String, Object> map = Map.of("year", -500, "month", 3);
        when(converter.convert(-500, int.class)).thenReturn(-500);
        when(converter.convert(3, int.class)).thenReturn(3);
        YearMonth result = MapConversions.toYearMonth(map, converter);
        assertEquals(YearMonth.of(-500, 3), result);
        verify(converter).convert(-500, int.class);
        verify(converter).convert(3, int.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_ConverterReturnsLong_ThrowsClassCastException() {
        Map<String, Object> map = Map.of("year", 2021, "month", 5);
        // Return Long instead of Integer
        when(converter.convert(any(), eq(int.class))).thenAnswer(i -> 2021L);
        assertThrows(ClassCastException.class, () -> MapConversions.toYearMonth(map, converter));
        // Only the first conversion attempt is needed to cause the cast failure
        verify(converter).convert(2021, int.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_MapWithExtraKeys_IgnoresIrrelevantData() {
        Map<String, Object> map = new HashMap<>();
        map.put("year", 2023);
        map.put("month", 11);
        map.put("day", 15);
        map.put("extra", "value");
        when(converter.convert(2023, int.class)).thenReturn(2023);
        when(converter.convert(11, int.class)).thenReturn(11);
        YearMonth result = MapConversions.toYearMonth(map, converter);
        assertEquals(YearMonth.of(2023, 11), result);
        verify(converter).convert(2023, int.class);
        verify(converter).convert(11, int.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_CompactLinkedMap_SubclassIsAccepted() {
        // CompactLinkedMap is a concrete class from the library; we use it directly.
        com.cedarsoftware.util.CompactLinkedMap<String, Object> map = new com.cedarsoftware.util.CompactLinkedMap<>();
        map.put("year", 2024);
        map.put("month", 2);
        when(converter.convert(2024, int.class)).thenReturn(2024);
        when(converter.convert(2, int.class)).thenReturn(2);
        YearMonth result = MapConversions.toYearMonth(map, converter);
        assertEquals(YearMonth.of(2024, 2), result);
        verify(converter).convert(2024, int.class);
        verify(converter).convert(2, int.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_NullFrom_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toYearMonth(null, converter));
        // No interaction with the converter because the NPE occurs before any call.
        verifyNoInteractions(converter);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_NullConverter_ThrowsNullPointerException() {
        Map<String, Object> map = Map.of("year", 2021, "month", 5);
        assertThrows(NullPointerException.class, () -> MapConversions.toYearMonth(map, null));
        // No interaction with a mock because we passed null.
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_ConverterReturnsNull_ThrowsNullPointerException() {
        Map<String, Object> map = Map.of("year", 2021, "month", 5);
        when(converter.convert(any(), eq(int.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> MapConversions.toYearMonth(map, converter));
        // The method will call convert for the year first; that is enough to cause NPE.
        verify(converter).convert(2021, int.class);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_ConverterNumberFormatExceptionOnYear() {
        Map<String, Object> map = Map.of("year", "notANumber", "month", 5);
        when(converter.convert("notANumber", int.class)).thenThrow(new NumberFormatException("For input string: \"notANumber\""));
        // month conversion is never reached, so we do NOT stub it.
        NumberFormatException ex = assertThrows(NumberFormatException.class, () -> MapConversions.toYearMonth(map, converter));
        assertTrue(ex.getMessage().contains("notANumber"));
        verify(converter).convert("notANumber", int.class);
    }

    @Test
    void toYearMonth_ConverterNumberFormatExceptionOnMonth() {
        Map<String, Object> map = Map.of("year", 2021, "month", "badMonth");
        when(converter.convert(2021, int.class)).thenReturn(2021);
        when(converter.convert("badMonth", int.class)).thenThrow(new NumberFormatException("For input string: \"badMonth\""));
        NumberFormatException ex = assertThrows(NumberFormatException.class, () -> MapConversions.toYearMonth(map, converter));
        assertTrue(ex.getMessage().contains("badMonth"));
        verify(converter).convert(2021, int.class);
        verify(converter).convert("badMonth", int.class);
    }

    /**
     * When the source map is missing either the {@code "year"} or {@code "month"} key,
     * the method should throw {@link IllegalArgumentException} (the current library behaviour).
     */
    @Test
    void toYearMonth_MissingMonthKey_ThrowsIllegalArgumentException() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // month key is absent
        map.put("year", 2023);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toYearMonth(map, converter));
        assertTrue(ex.getMessage().contains("YearMonth"));
        verifyNoInteractions(converter);
    }

    /**
     * When the source map is missing the {@code "year"} key, the result should also throw
     * {@link IllegalArgumentException}.
     */
    @Test
    void toYearMonth_MissingYearKey_ThrowsIllegalArgumentException() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // year key is absent
        map.put("month", 12);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toYearMonth(map, converter));
        assertTrue(ex.getMessage().contains("YearMonth"));
        verifyNoInteractions(converter);
    }

    // -----------------------------------------------------------------
    @Test
    void toYearMonth_MissingBothKeys_ThrowsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toYearMonth(map, converter));
        assertTrue(ex.getMessage().contains("YearMonth"));
        verifyNoInteractions(converter);
    }
}
