package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class OffsetTimeConversionsTest {

    /** Helper to create a default Converter – the class under test does not use it,
     *  but the method signature requires it. */
    private static Converter newConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toString_WithStandardOffsetTime_ReturnsIsoString() {
        OffsetTime ot = OffsetTime.of(13, 45, 30, 123_456_789, ZoneOffset.ofHoursMinutes(2, 30));
        String result = OffsetTimeConversions.toString(ot, newConverter());

        String expected = ot.format(DateTimeFormatter.ISO_OFFSET_TIME);
        assertEquals("ISO formatted string should match", expected, result);
    }

    @Test
    public void toString_WithZeroOffsetAndNoNanos_ReturnsZNotation() {
        OffsetTime ot = OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC);
        String result = OffsetTimeConversions.toString(ot, newConverter());

        assertEquals("12:00:00Z", result);
    }

    @Test(expected = NullPointerException.class)
    public void toString_NullInput_ThrowsNPE() {
        OffsetTimeConversions.toString(null, newConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toString_WrongType_ThrowsClassCastException() {
        OffsetTimeConversions.toString("not an OffsetTime", newConverter());
    }

    @Test
    public void toMap_WithStandardOffsetTime_ReturnsMapContainingTimeKey() {
        OffsetTime ot = OffsetTime.of(9, 15, 0, 0, ZoneOffset.ofHours(-5));
        @SuppressWarnings("unchecked")
        CompactMap<String, Object> map = (CompactMap<String, Object>) OffsetTimeConversions.toMap(ot, newConverter());

        // Verify map implementation
        assertThat("Result should be a CompactMap", map, instanceOf(CompactMap.class));

        // Verify content
        assertThat("Map should contain exactly one entry", map.size(), is(1));
        assertTrue("Map must contain the TIME key", map.containsKey(MapConversions.TIME));
        assertEquals("Value should be the OffsetTime's default string representation",
                ot.toString(), map.get(MapConversions.TIME));
    }

    @Test
    public void toMap_WithZeroOffsetAndNanos_ReturnsCorrectStringValue() {
        OffsetTime ot = OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.UTC);
        @SuppressWarnings("unchecked")
        CompactMap<String, Object> map = (CompactMap<String, Object>) OffsetTimeConversions.toMap(ot, newConverter());

        assertEquals(ot.toString(), map.get(MapConversions.TIME));
    }

    @Test(expected = NullPointerException.class)
    public void toMap_NullInput_ThrowsNPE() {
        OffsetTimeConversions.toMap(null, newConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toMap_WrongType_ThrowsClassCastException() {
        OffsetTimeConversions.toMap(12345, newConverter());
    }
}
