package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toZoneId(Object, Converter)}.
 */
public class StringConversions_toZoneId_34_STest {

    @Test
    public void testToZoneId() {
        // 1. Convert a plain String to ZoneId
        ZoneId fromString = StringConversions.toZoneId("UTC", null);
        assertEquals(ZoneId.of("UTC"), fromString);

        // 2. Convert a java.util.TimeZone to ZoneId
        // StringConversions expects a String representation of the zone ID,
        // so we pass the ID of the TimeZone rather than the TimeZone object itself.
        TimeZone tz = TimeZone.getTimeZone("America/Los_Angeles");
        ZoneId fromTimeZone = StringConversions.toZoneId(tz.getID(), null);
        assertEquals(tz.toZoneId(), fromTimeZone);

        // 3. Convert a ZoneOffset to ZoneId (should become a fixed offset ZoneId)
        ZoneOffset offset = ZoneOffset.ofHours(-5);
        ZoneId fromOffset = StringConversions.toZoneId(offset, null);
        // The resulting ZoneId should have the same offset as the original ZoneOffset at epoch
        assertEquals(offset, fromOffset.getRules().getOffset(Instant.EPOCH));

        // 4. Use a custom Converter for an unsupported type
        Object customObj = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        ZoneId expected = ZoneId.of("Europe/Paris");
        Mockito.when(mockConverter.convert(customObj, ZoneId.class)).thenReturn(expected);

        ZoneId fromCustom = StringConversions.toZoneId(customObj, mockConverter);
        assertSame("Converter should be used for unknown types", expected, fromCustom);
        Mockito.verify(mockConverter).convert(customObj, ZoneId.class);
    }
}
