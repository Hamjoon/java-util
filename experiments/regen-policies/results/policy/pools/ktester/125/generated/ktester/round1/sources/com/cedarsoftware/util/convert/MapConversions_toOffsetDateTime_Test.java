package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toOffsetDateTime_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; create an anonymous subclass for testing.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    @Test
    void toOffsetDateTime_WithTimeAndOffsetOnly_ReturnsOffsetDateTimeFromLocalDateTime() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MAY, 10, 15, 30, 45);
        ZoneOffset offset = ZoneOffset.ofHours(2);
        map.put(MapConversions.TIME, ldt);
        map.put(MapConversions.OFFSET, offset);
        // WHEN
        OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(OffsetDateTime.of(ldt, offset), result);
    }

    @Test
    void toOffsetDateTime_WithDateTimeAndOffset_ReturnsOffsetDateTimeFromLocalDateAndLocalTime() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        LocalDate date = LocalDate.of(2023, Month.MAY, 10);
        LocalTime time = LocalTime.of(15, 30, 45);
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 0);
        map.put(MapConversions.DATE, date);
        map.put(MapConversions.TIME, time);
        map.put(MapConversions.OFFSET, offset);
        // WHEN
        OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(OffsetDateTime.of(date, time, offset), result);
    }

    @Test
    void toOffsetDateTime_WithMissingKeys_DelegatesToFromMapAndReturnsNull() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // No TIME or OFFSET keys – this forces the fallback path.
        map.put("someOtherKey", "value");
        // WHEN
        OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
        // THEN
        // The library’s fallback (fromMap) returns null when it cannot build the target.
        assertNull(result, "Result should be null when required keys are missing");
    }

    @Test
    void toOffsetDateTime_NullMapArgument_ThrowsNullPointerException() {
        // GROUP: Null map argument – expect NullPointerException
        assertThrows(NullPointerException.class, () -> MapConversions.toOffsetDateTime(null, converter));
    }

    @Test
    void toOffsetDateTime_NonMapFromArgument_ThrowsClassCastException() {
        // GROUP: Non‑map `from` argument – expect ClassCastException
        String notAMap = "Just a plain string, not a Map";
        assertThrows(ClassCastException.class, () -> MapConversions.toOffsetDateTime(notAMap, converter));
    }

    @Test
    void toOffsetDateTime_WithMissingKeys_ThrowsIllegalArgumentException() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // No TIME or OFFSET keys – this forces the fallback path.
        map.put("someOtherKey", "value");
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toOffsetDateTime(map, converter), "An IllegalArgumentException should be thrown when required keys are missing");
    }
}
