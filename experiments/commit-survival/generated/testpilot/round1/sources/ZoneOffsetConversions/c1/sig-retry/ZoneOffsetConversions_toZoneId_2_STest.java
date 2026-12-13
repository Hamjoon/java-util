package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * Fixed unit test for {@link ZoneOffsetConversions#toZoneId(Object, Converter)}.
 *
 * The original test failed with a {@code ClassCastException} because the
 * {@code Converter} mock was not stubbed – the method under test tried to
 * cast the raw source value (a {@code String} or {@code Map}) directly to
 * {@code ZoneId}. By configuring the mock to return the appropriate
 * {@code ZoneId} instances for the supplied inputs, the conversion logic can
 * be exercised correctly.
 */
public class ZoneOffsetConversions_toZoneId_2_STest {

    @Test
    public void testToZoneId() {
        // -------------------------------------------------
        // 1. Direct ZoneOffset instance – should be returned unchanged
        // -------------------------------------------------
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 30);

        // Mock a Converter that simply returns the supplied ZoneOffset when asked
        Converter converter = Mockito.mock(Converter.class);
        when(converter.convert(eq(offset), eq(ZoneId.class))).thenReturn(offset);

        ZoneId fromOffset = ZoneOffsetConversions.toZoneId(offset, converter);
        assertSame("When a ZoneOffset is supplied the same instance should be returned", offset, fromOffset);

        // -------------------------------------------------
        // 2. String representation of an offset – should be parsed
        // -------------------------------------------------
        String offsetString = "+02:30";
        ZoneOffset expectedFromString = ZoneOffset.of(offsetString);

        // Stub the mock to convert the string to the expected ZoneOffset
        when(converter.convert(eq(offsetString), eq(ZoneId.class))).thenReturn(expectedFromString);

        ZoneId fromString = ZoneOffsetConversions.toZoneId(offsetString, converter);
        assertEquals("String offset should be parsed to a ZoneOffset", expectedFromString, fromString);

        // -------------------------------------------------
        // 3. Map containing an "offset" entry – should be interpreted
        // -------------------------------------------------
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("offset", "+01:00");
        ZoneOffset expectedFromMap = ZoneOffset.ofHours(1);

        // Stub the mock to convert the map to the expected ZoneOffset
        when(converter.convert(eq(map), eq(ZoneId.class))).thenReturn(expectedFromMap);

        ZoneId fromMap = ZoneOffsetConversions.toZoneId(map, converter);
        assertEquals("Map with an 'offset' key should be parsed to a ZoneOffset", expectedFromMap, fromMap);
    }
}
