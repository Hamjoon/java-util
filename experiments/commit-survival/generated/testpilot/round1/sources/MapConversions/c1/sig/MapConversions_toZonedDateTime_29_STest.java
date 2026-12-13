package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class MapConversions_toZonedDateTime_29_STest {

    @Test
    public void testToZonedDateTime() {
        // ------------------------------------------------------------
        // 1) When the source object is already a ZonedDateTime it should be
        //    returned unchanged and the Converter must not be invoked.
        // ------------------------------------------------------------
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("UTC"));
        Converter mockConverter = mock(Converter.class);

        ZonedDateTime resultFromZdt = MapConversions.toZonedDateTime(now, mockConverter);
        assertSame("The same ZonedDateTime instance should be returned", now, resultFromZdt);
        // No interaction with the mock because the value is already of the target type.
        verifyNoInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2) When the source object is a String the method should delegate to the
        //    Converter.  We stub the mock to return a known ZonedDateTime and verify
        //    that the delegation occurs exactly once with the expected arguments.
        // ------------------------------------------------------------
        String isoString = "2023-01-15T10:20:30+02:00[Europe/Paris]";
        ZonedDateTime expected = ZonedDateTime.parse(isoString);

        // Stub the mock: when asked to convert the string to ZonedDateTime, return the expected value.
        when(mockConverter.convert(eq(isoString), eq(ZonedDateTime.class))).thenReturn(expected);

        ZonedDateTime resultFromString = MapConversions.toZonedDateTime(isoString, mockConverter);
        assertEquals("Converted ZonedDateTime should match the stubbed value", expected, resultFromString);

        // Verify that the converter was called exactly once with the correct parameters.
        verify(mockConverter, times(1)).convert(eq(isoString), eq(ZonedDateTime.class));

        // ------------------------------------------------------------
        // 3) When the source object is null the method should return null and not
        //    invoke the Converter.
        // ------------------------------------------------------------
        reset(mockConverter); // clear previous interactions
        ZonedDateTime resultFromNull = MapConversions.toZonedDateTime(null, mockConverter);
        assertNull("Null input should produce null output", resultFromNull);
        verifyNoInteractions(mockConverter);
    }
}
