package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Fixed unit tests for {@link MapConversions#toZoneOffset(Object, Converter)}.
 *
 * The original test passed a {@link String} directly to {@code toZoneOffset},
 * but the current implementation expects a {@link Map} representation (or a
 * {@link ZoneOffset} instance) and therefore threw a {@code ClassCastException}.
 * This version supplies the appropriate map structure and verifies all
 * supported conversion paths.
 */
public class MapConversions_toZoneOffset_37_STest {

    @Test
    public void testToZoneOffset_fromMap() {
        // 1. Map representation of a ZoneOffset should be parsed correctly.
        Map<String, Object> offsetMap = new HashMap<>();
        offsetMap.put("hours", 2);
        offsetMap.put("minutes", 0);

        ZoneOffset fromMap = MapConversions.toZoneOffset(offsetMap, null);
        assertEquals("Map should be converted to the correct ZoneOffset",
                     ZoneOffset.ofHoursMinutes(2, 0), fromMap);
    }

    @Test
    public void testToZoneOffset_fromZoneOffsetInstance() {
        // 2. If the object is already a ZoneOffset it should be returned unchanged.
        ZoneOffset original = ZoneOffset.ofHoursMinutes(-5, 30);
        ZoneOffset fromOffset = MapConversions.toZoneOffset(original, null);
        assertSame("Should return the same ZoneOffset instance", original, fromOffset);
    }

    @Test
    public void testToZoneOffset_usingConverter() {
        // 3. When a Converter is supplied, it should be used for conversion.
        Converter mockConverter = Mockito.mock(Converter.class);
        Long numericInput = 3L;
        ZoneOffset expectedFromConverter = ZoneOffset.ofHours(3);
        Mockito.when(mockConverter.convert(numericInput, ZoneOffset.class))
               .thenReturn(expectedFromConverter);

        ZoneOffset fromConverter = MapConversions.toZoneOffset(numericInput, mockConverter);
        assertEquals("Converter should supply the ZoneOffset", expectedFromConverter, fromConverter);
    }

    @Test
    public void testToZoneOffset_invalidMap() {
        // 4. Invalid map input should result in an IllegalArgumentException.
        Map<String, Object> badMap = new HashMap<>();
        badMap.put("foo", "bar"); // no recognizable keys for a ZoneOffset

        try {
            MapConversions.toZoneOffset(badMap, null);
            fail("Expected an IllegalArgumentException for an unparseable map");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(IllegalArgumentException.class));
        }
    }
}
