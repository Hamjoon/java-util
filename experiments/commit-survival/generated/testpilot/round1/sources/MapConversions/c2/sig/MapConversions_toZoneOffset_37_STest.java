package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.ZoneOffset;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MapConversions_toZoneOffset_37_STest {

    @Test
    public void testToZoneOffset() {
        // 1. String representation of a ZoneOffset should be parsed correctly.
        ZoneOffset fromString = MapConversions.toZoneOffset("+02:00", null);
        assertEquals(ZoneOffset.ofHoursMinutes(2, 0), fromString);

        // 2. If the object is already a ZoneOffset it should be returned unchanged.
        ZoneOffset original = ZoneOffset.ofHoursMinutes(-5, 30);
        ZoneOffset fromOffset = MapConversions.toZoneOffset(original, null);
        assertSame("Should return the same ZoneOffset instance", original, fromOffset);

        // 3. When a Converter is supplied, it should be used for conversion.
        Converter mockConverter = Mockito.mock(Converter.class);
        Long numericInput = 3L;
        ZoneOffset expectedFromConverter = ZoneOffset.ofHours(3);
        Mockito.when(mockConverter.convert(numericInput, ZoneOffset.class))
               .thenReturn(expectedFromConverter);

        ZoneOffset fromConverter = MapConversions.toZoneOffset(numericInput, mockConverter);
        assertEquals("Converter should supply the ZoneOffset", expectedFromConverter, fromConverter);

        // 4. Invalid input should result in an IllegalArgumentException (or a subclass thereof).
        try {
            MapConversions.toZoneOffset("invalid-offset", null);
            fail("Expected an IllegalArgumentException for an unparseable offset string");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(IllegalArgumentException.class));
        }
    }
}
