package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.ZoneId;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toZoneId_34_STest {

    @Test
    public void testToZoneId() {
        // 1. null input should return null (converter is irrelevant)
        assertNull(StringConversions.toZoneId(null, null));

        // 2. String input should be converted via ZoneId.of(...)
        ZoneId fromString = StringConversions.toZoneId("UTC", null);
        assertEquals(ZoneId.of("UTC"), fromString);

        // 3. java.util.TimeZone input should be converted to the corresponding ZoneId
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        ZoneId fromTimeZone = StringConversions.toZoneId(tz, null);
        assertEquals(ZoneId.of("GMT+02:00"), fromTimeZone);

        // 4. ZoneId input should be returned unchanged (same instance)
        ZoneId original = ZoneId.of("Europe/London");
        ZoneId fromZoneId = StringConversions.toZoneId(original, null);
        assertSame(original, fromZoneId);

        // 5. Non‑directly‑convertible type should be delegated to the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        ZoneId expected = ZoneId.of("Europe/Paris");
        Mockito.when(mockConverter.convert(Mockito.eq(123), Mockito.eq(ZoneId.class)))
               .thenReturn(expected);

        ZoneId fromOther = StringConversions.toZoneId(123, mockConverter);
        assertEquals(expected, fromOther);
        Mockito.verify(mockConverter).convert(123, ZoneId.class);
    }
}
