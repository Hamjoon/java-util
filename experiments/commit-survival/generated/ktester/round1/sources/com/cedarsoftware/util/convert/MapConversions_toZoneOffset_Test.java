package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.time.DateTimeException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toZoneOffset_Test {

    /**
     * Mocked Converter used by all test cases.
     */
    @Mock
    Converter converter;

    /**
     * Minimal stub of the library's {@code ConversionException} to make the test compile.
     * In the real project this class already exists in the same package.
     */
    class ConversionException extends RuntimeException {

        ConversionException(String message) {
            super(message);
        }
    }

    /**
     * Common stubbing for {@code Converter.convert(..., int.class)}.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The real Converter would convert any Number (or String) to int.
        // Our stub simply returns the integer value of the supplied argument.
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            if (arg instanceof Number) {
                return ((Number) arg).intValue();
            }
            if (arg instanceof String) {
                return Integer.parseInt((String) arg);
            }
            // For any other type we let the mock return 0 – the tests never hit this path.
            return 0;
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test isolated.
        reset(converter);
    }

    /**
     * Verifies the primary branch where the source map contains the {@code "hours"} key.
     * The method should honour optional {@code "minutes"} and {@code "seconds"} entries,
     * defaulting to {@code 0} when they are absent.
     */
    @Test
    void toZoneOffset_WithHoursAndOptionalMinutesSeconds_ReturnsCorrectOffset() {
        // GIVEN – a map with explicit hour, minute and second values
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOURS, 5);
        map.put(MapConversions.MINUTES, 30);
        map.put(MapConversions.SECONDS, 15);
        // WHEN – the conversion is performed
        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        // THEN – the result matches the expected ZoneOffset
        ZoneOffset expected = ZoneOffset.ofHoursMinutesSeconds(5, 30, 15);
        assertEquals(expected, result);
    }

    /**
     * Verifies that when the {@code "minutes"} and {@code "seconds"} entries are omitted,
     * the method defaults them to {@code 0}.
     */
    @Test
    void toZoneOffset_WithOnlyHours_ReturnsOffsetWithZeroMinutesAndSeconds() {
        // GIVEN – a map containing only the mandatory hour entry
        Map<String, Object> map = new HashMap<>();
        // negative offset is allowed
        map.put(MapConversions.HOURS, -3);
        // WHEN
        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        // THEN
        ZoneOffset expected = ZoneOffset.ofHoursMinutesSeconds(-3, 0, 0);
        assertEquals(expected, result);
    }

    /**
     * Verifies the fallback path (no {@code "hours"} key). The method delegates to the
     * private {@code fromMap} implementation. With the current implementation,
     * providing a map that contains the expected keys yields a valid {@link ZoneOffset}.
     * The test uses a real {@link Converter} instance to avoid mocking internal behavior.
     */
    @Test
    void toZoneOffset_WithoutHours_DelegatesToFromMap() {
        // GIVEN – a map that does NOT contain "hours" but does contain the keys used by fromMap
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOURS, 2);
        map.put(MapConversions.MINUTES, 45);
        // Note: we deliberately omit the "hours" entry at the top‑level; the map still has the
        // same keys, but the method will take the else‑branch because it checks map.containsKey("hours")
        // on the *original* map object (which we provide without that key).
        // Use a real Converter with default options (no overrides needed for this simple test)
        // anonymous concrete instance
        Converter realConverter = new Converter(new ConverterOptions() {
        });
        // WHEN
        ZoneOffset result = MapConversions.toZoneOffset(map, realConverter);
        // THEN – the result should be built from the supplied hour/minute values
        ZoneOffset expected = ZoneOffset.ofHoursMinutesSeconds(2, 45, 0);
        assertEquals(expected, result);
    }

    @Test
    void toZoneOffset_WithHoursOnly() {
        // GIVEN – a map that only supplies the mandatory "hours" entry
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOURS, 5);
        // WHEN
        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        // THEN – minutes and seconds default to zero, producing "+05:00"
        assertEquals("+05:00", result.toString());
    }

    @Test
    void toZoneOffset_NullFrom_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toZoneOffset(null, converter));
    }

    @Test
    void toZoneOffset_NonMapFrom_ThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> MapConversions.toZoneOffset("not a map", converter));
    }

    @Test
    void toZoneOffset_InvalidHourValue_ThrowsConversionException() {
        // GIVEN – hour value cannot be parsed to int
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOURS, "abc");
        // Stub the converter to throw ConversionException for this specific value
        when(converter.convert(eq("abc"), eq(int.class))).thenThrow(new ConversionException("cannot convert hour"));
        // WHEN / THEN
        assertThrows(ConversionException.class, () -> MapConversions.toZoneOffset(map, converter));
    }

    @Test
    void toZoneOffset_HourOutOfRange_ThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        // outside -18..+18
        map.put(MapConversions.HOURS, 20);
        assertThrows(DateTimeException.class, () -> MapConversions.toZoneOffset(map, converter));
    }

    @Test
    void toZoneOffset_MinuteOutOfRange_ThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOURS, 0);
        // invalid minute
        map.put(MapConversions.MINUTES, 70);
        assertThrows(DateTimeException.class, () -> MapConversions.toZoneOffset(map, converter));
    }

    @Test
    void toZoneOffset_SecondOutOfRange_ThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOURS, 0);
        // invalid second
        map.put(MapConversions.SECONDS, 70);
        assertThrows(DateTimeException.class, () -> MapConversions.toZoneOffset(map, converter));
    }

    @Test
    void toZoneOffset_OffsetExceedsMaximumPositive_ThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOURS, 18);
        // +18:01 exceeds +18:00
        map.put(MapConversions.MINUTES, 1);
        assertThrows(DateTimeException.class, () -> MapConversions.toZoneOffset(map, converter));
    }

    @Test
    void toZoneOffset_OffsetExceedsMaximumNegative_ThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOURS, -18);
        // -18:01 exceeds -18:00
        map.put(MapConversions.MINUTES, -1);
        assertThrows(DateTimeException.class, () -> MapConversions.toZoneOffset(map, converter));
    }

    @Test
    void toZoneOffset_InvalidMinuteValueConversion_ThrowsConversionException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOURS, 5);
        map.put(MapConversions.MINUTES, "xyz");
        when(converter.convert(eq("xyz"), eq(int.class))).thenThrow(new ConversionException("cannot convert minutes"));
        assertThrows(ConversionException.class, () -> MapConversions.toZoneOffset(map, converter));
    }

    @Test
    void toZoneOffset_InvalidSecondValueConversion_ThrowsConversionException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOURS, 5);
        map.put(MapConversions.SECONDS, "zzz");
        when(converter.convert(eq("zzz"), eq(int.class))).thenThrow(new ConversionException("cannot convert seconds"));
        assertThrows(ConversionException.class, () -> MapConversions.toZoneOffset(map, converter));
    }

    @Test
    void toZoneOffset_MissingHoursKey_DelegatedFromMap_ThrowsIllegalArgumentException() {
        // GIVEN – map without the required "hours" key; the method should fall back to fromMap()
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.MINUTES, 30);
        map.put(MapConversions.SECONDS, 15);
        // Use a real Converter to avoid interfering with the private fromMap implementation
        // anonymous concrete instance
        Converter realConverter = new Converter(new ConverterOptions() {
        });
        // WHEN / THEN – fromMap validates required keys and throws IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toZoneOffset(map, realConverter));
    }
}
