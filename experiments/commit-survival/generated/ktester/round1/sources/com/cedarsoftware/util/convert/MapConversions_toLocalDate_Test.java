package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toLocalDate_Test {

    /**
     * The mock Converter used for all tests.
     */
    @Mock
    private Converter converterMock;

    /**
     * Common test data – a map that will be reused (cleared) between tests.
     */
    private Map<String, Object> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test to avoid cross‑test contamination.
        map = new HashMap<>();
        // Reset the mock to a clean state before each test.
        Mockito.reset(converterMock);
    }

    /**
     * When the source map contains the keys {@code year}, {@code month} and {@code day},
     * {@code MapConversions.toLocalDate(..)} must build the {@link LocalDate} directly
     * using those values.  The {@link Converter} should be asked to convert each
     * component to {@code int} and never be asked to convert a {@code LocalDate}
     * itself.
     */
    @Test
    void toLocalDate_WithYearMonthDay_ReturnsLocalDateFromComponents() {
        // GIVEN
        map.put(MapConversions.YEAR, "2022");
        map.put(MapConversions.MONTH, "12");
        map.put(MapConversions.DAY, "31");
        // Stub the converter to turn the String values into ints.
        when(converterMock.convert("2022", int.class)).thenReturn(2022);
        when(converterMock.convert("12", int.class)).thenReturn(12);
        when(converterMock.convert("31", int.class)).thenReturn(31);
        // WHEN
        LocalDate result = MapConversions.toLocalDate(map, converterMock);
        // THEN
        assertEquals(LocalDate.of(2022, 12, 31), result, "The method should construct the date from the three components.");
        // Verify the exact interactions with the mock.
        verify(converterMock).convert("2022", int.class);
        verify(converterMock).convert("12", int.class);
        verify(converterMock).convert("31", int.class);
        // No conversion to LocalDate should have happened.
        verify(converterMock, never()).convert(any(), eq(LocalDate.class));
    }

    /**
     * When the source map does **not** contain {@code year}/{@code month}/{@code day}
     * but does contain a {@code date} entry, the method should delegate to the
     * generic {@code fromMap} logic which ultimately calls {@code converter.convert}
     * with the target type {@link LocalDate}.
     */
    @Test
    void toLocalDate_WithDateKey_FallsBackToFromMap() {
        // GIVEN
        // any representation – the mock decides what to return
        map.put(MapConversions.DATE, "2023-04-05");
        // Stub the conversion of the "date" value to a LocalDate.
        LocalDate expected = LocalDate.of(2023, 4, 5);
        when(converterMock.convert("2023-04-05", LocalDate.class)).thenReturn(expected);
        // WHEN
        LocalDate result = MapConversions.toLocalDate(map, converterMock);
        // THEN
        assertEquals(expected, result, "When YEAR/MONTH/DAY are missing the method should use the DATE key conversion.");
        // Verify that the converter was asked only for a LocalDate conversion.
        verify(converterMock, times(1)).convert("2023-04-05", LocalDate.class);
        verify(converterMock, never()).convert(any(), eq(int.class));
    }

    /**
     * Direct construction when YEAR, MONTH, DAY are present as **integers**.
     */
    @Test
    void toLocalDate_WithIntegerComponents_ReturnsLocalDate() {
        // GIVEN
        map.put(MapConversions.YEAR, 2023);
        map.put(MapConversions.MONTH, 4);
        map.put(MapConversions.DAY, 1);
        when(converterMock.convert(2023, int.class)).thenReturn(2023);
        when(converterMock.convert(4, int.class)).thenReturn(4);
        when(converterMock.convert(1, int.class)).thenReturn(1);
        // WHEN
        LocalDate result = MapConversions.toLocalDate(map, converterMock);
        // THEN
        assertEquals(LocalDate.of(2023, 4, 1), result);
        verify(converterMock).convert(2023, int.class);
        verify(converterMock).convert(4, int.class);
        verify(converterMock).convert(1, int.class);
    }

    /**
     * Direct construction when YEAR, MONTH, DAY are present as **strings**.
     */
    @Test
    void toLocalDate_WithStringComponents_ReturnsLocalDate() {
        // GIVEN
        map.put(MapConversions.YEAR, "2022");
        map.put(MapConversions.MONTH, "12");
        map.put(MapConversions.DAY, "31");
        when(converterMock.convert("2022", int.class)).thenReturn(2022);
        when(converterMock.convert("12", int.class)).thenReturn(12);
        when(converterMock.convert("31", int.class)).thenReturn(31);
        // WHEN
        LocalDate result = MapConversions.toLocalDate(map, converterMock);
        // THEN
        assertEquals(LocalDate.of(2022, 12, 31), result);
        verify(converterMock).convert("2022", int.class);
        verify(converterMock).convert("12", int.class);
        verify(converterMock).convert("31", int.class);
    }

    /**
     * Missing DAY component – the method should fall back to the {@code date}
     * key and delegate to {@code fromMap}.
     */
    @Test
    void toLocalDate_MissingDay_FallbackToDateKey() {
        // GIVEN
        map.put(MapConversions.YEAR, 2021);
        map.put(MapConversions.MONTH, 5);
        map.put(MapConversions.DATE, "2021-05-15");
        LocalDate expected = LocalDate.of(2021, 5, 15);
        when(converterMock.convert("2021-05-15", LocalDate.class)).thenReturn(expected);
        // The integer conversions should NOT be called because the true‑branch condition fails.
        // (No stubbing needed – verification will ensure they were never invoked.)
        // WHEN
        LocalDate result = MapConversions.toLocalDate(map, converterMock);
        // THEN
        assertEquals(expected, result);
        verify(converterMock, never()).convert(any(), eq(int.class));
        verify(converterMock).convert("2021-05-15", LocalDate.class);
    }

    /**
     * DATE key with a {@link java.util.Date} instance.
     */
    @Test
    void toLocalDate_DateKeyWithUtilDate_FallbackToFromMap() {
        // GIVEN
        // 2020-02-29T00:00:00Z
        Date utilDate = new Date(1582934400000L);
        map.put(MapConversions.DATE, utilDate);
        LocalDate expected = LocalDate.of(2020, 2, 29);
        when(converterMock.convert(utilDate, LocalDate.class)).thenReturn(expected);
        // WHEN
        LocalDate result = MapConversions.toLocalDate(map, converterMock);
        // THEN
        assertEquals(expected, result);
        verify(converterMock).convert(utilDate, LocalDate.class);
    }

    /**
     * Empty map – the underlying {@code fromMap} should throw an
     * {@link IllegalArgumentException}.
     */
    @Test
    void toLocalDate_EmptyMap_ThrowsIllegalArgumentException() {
        // GIVEN – map is already empty
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalDate(map, converterMock), "An empty map should cause an IllegalArgumentException from fromMap.");
    }

    /**
     * YEAR, MONTH, DAY keys exist but their values are {@code null}.
     * The method must treat this as missing and use the {@code date} entry.
     */
    @Test
    void toLocalDate_NullComponentValues_FallbackToDateKey() {
        // GIVEN
        map.put(MapConversions.YEAR, null);
        map.put(MapConversions.MONTH, null);
        map.put(MapConversions.DAY, null);
        map.put(MapConversions.DATE, "2023-07-04");
        LocalDate expected = LocalDate.of(2023, 7, 4);
        when(converterMock.convert("2023-07-04", LocalDate.class)).thenReturn(expected);
        // WHEN
        LocalDate result = MapConversions.toLocalDate(map, converterMock);
        // THEN
        assertEquals(expected, result);
        verify(converterMock).convert("2023-07-04", LocalDate.class);
        verify(converterMock, never()).convert(any(), eq(int.class));
    }

    /**
     * Presence of unrelated keys must not affect direct construction.
     */
    @Test
    void toLocalDate_WithExtraUnrelatedKeys_StillConstructsCorrectly() {
        // GIVEN
        map.put(MapConversions.YEAR, 1999);
        map.put(MapConversions.MONTH, 12);
        map.put(MapConversions.DAY, 31);
        map.put("extra", "ignore me");
        map.put("another", 42);
        when(converterMock.convert(1999, int.class)).thenReturn(1999);
        when(converterMock.convert(12, int.class)).thenReturn(12);
        when(converterMock.convert(31, int.class)).thenReturn(31);
        // WHEN
        LocalDate result = MapConversions.toLocalDate(map, converterMock);
        // THEN
        assertEquals(LocalDate.of(1999, 12, 31), result);
        verify(converterMock).convert(1999, int.class);
        verify(converterMock).convert(12, int.class);
        verify(converterMock).convert(31, int.class);
    }

    /**
     * Converter throws {@link NumberFormatException} while converting YEAR.
     * The exception must propagate unchanged.
     */
    @Test
    void toLocalDate_ConverterThrowsDuringIntConversion_PropagatesException() {
        // GIVEN
        map.put(MapConversions.YEAR, "not-a-number");
        map.put(MapConversions.MONTH, 1);
        map.put(MapConversions.DAY, 1);
        when(converterMock.convert("not-a-number", int.class)).thenThrow(new NumberFormatException("Invalid number"));
        // WHEN / THEN
        NumberFormatException ex = assertThrows(NumberFormatException.class, () -> MapConversions.toLocalDate(map, converterMock), "Converter exception should propagate.");
        assertEquals("Invalid number", ex.getMessage());
        verify(converterMock).convert("not-a-number", int.class);
        // No further conversions should happen after the exception.
        verify(converterMock, never()).convert(1, int.class);
        verify(converterMock, never()).convert(1, int.class);
    }

    /**
     * Null {@code from} argument – the method attempts to cast and then dereference,
     * resulting in a {@link NullPointerException}.
     */
    @Test
    void toLocalDate_NullFrom_ThrowsNullPointerException() {
        // GIVEN
        Object nullFrom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toLocalDate(nullFrom, converterMock), "Passing null as the source map should cause a NullPointerException.");
    }
}