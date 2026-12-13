package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toZoneId_36_STest {

    @Test
    public void testToZoneId() {
        // -----------------------------------------------------------------
        // 1. Direct ZoneId instance – should be returned unchanged and the
        //    converter must not be invoked.
        // -----------------------------------------------------------------
        ZoneId original = ZoneId.of("Europe/Paris");
        Converter mockConverter = mock(Converter.class);
        ZoneId result = MapConversions.toZoneId(original, mockConverter);
        assertSame("When a ZoneId is supplied it should be returned unchanged", original, result);
        verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2. java.util.TimeZone – should be converted via TimeZone#toZoneId()
        // -----------------------------------------------------------------
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        result = MapConversions.toZoneId(tz, mockConverter);
        assertEquals("TimeZone should be converted to the equivalent ZoneId",
                tz.toZoneId(), result);
        verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 3. String representation – should be parsed with ZoneId.of()
        // -----------------------------------------------------------------
        String zoneString = "Asia/Tokyo";
        result = MapConversions.toZoneId(zoneString, mockConverter);
        assertEquals("String should be parsed into a ZoneId", ZoneId.of(zoneString), result);
        verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 4. Unknown type – conversion should be delegated to the supplied
        //    Converter.  Verify that the delegate is called exactly once and
        //    that its return value is propagated.
        // -----------------------------------------------------------------
        Integer unknown = 42;
        ZoneId delegated = ZoneId.of("UTC");
        when(mockConverter.convert(unknown, ZoneId.class)).thenReturn(delegated);

        result = MapConversions.toZoneId(unknown, mockConverter);
        assertSame("Result from the delegate converter must be returned", delegated, result);
        verify(mockConverter, times(1)).convert(unknown, ZoneId.class);
        // No further interactions
        verifyNoMoreInteractions(mockConverter);
    }
}
