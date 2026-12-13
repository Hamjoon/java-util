package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.TimeZone;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class TimeZoneConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // Mock a Converter that will be used by the method under test
        Converter mockConverter = mock(Converter.class);

        // -------------------------------------------------
        // 1) When the source object is a TimeZone, the method
        //    should delegate to the Converter and return the
        //    converted String.
        // -------------------------------------------------
        TimeZone utc = TimeZone.getTimeZone("UTC");
        when(mockConverter.convert(utc, String.class)).thenReturn("UTC");

        String result = TimeZoneConversions.toString(utc, mockConverter);
        assertEquals("UTC", result);
        verify(mockConverter, times(1)).convert(utc, String.class);

        // -------------------------------------------------
        // 2) When the source object is already a String, the
        //    method should return it unchanged and must NOT call
        //    the Converter.
        // -------------------------------------------------
        reset(mockConverter); // clear previous interactions
        String zoneId = "America/New_York";

        result = TimeZoneConversions.toString(zoneId, mockConverter);
        assertEquals(zoneId, result);
        verifyNoInteractions(mockConverter);

        // -------------------------------------------------
        // 3) When the source object is null, the method should
        //    return null (and not invoke the Converter).
        // -------------------------------------------------
        reset(mockConverter);
        result = TimeZoneConversions.toString(null, mockConverter);
        assertNull(result);
        verifyNoInteractions(mockConverter);
    }
}
