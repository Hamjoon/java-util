package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneOffset;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toZoneOffset(Object, Converter)}.
 */
public class MapConversions_toZoneOffset_37_STest {

    @Test
    public void testToZoneOffset() {
        // Arrange – a mock Converter (the implementation of toZoneOffset does not use it,
        // but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – various accepted input forms

        // 1. Simple hour offset expressed as a string
        ZoneOffset result = MapConversions.toZoneOffset("+02:00", mockConverter);
        assertEquals(ZoneOffset.ofHours(2), result);

        // 2. Hour‑minute offset expressed as a string
        assertEquals(ZoneOffset.ofHoursMinutes(5, 30),
                MapConversions.toZoneOffset("+05:30", mockConverter));

        // 3. Numeric offset (seconds) – 3600 seconds = +01:00
        assertEquals(ZoneOffset.ofHours(1),
                MapConversions.toZoneOffset(3600, mockConverter));

        // 4. Numeric offset (minutes) – 90 minutes = +01:30
        assertEquals(ZoneOffset.ofHoursMinutes(1, 30),
                MapConversions.toZoneOffset(90, mockConverter));

        // 5. Null input should yield null
        assertNull(MapConversions.toZoneOffset(null, mockConverter));
    }
}
