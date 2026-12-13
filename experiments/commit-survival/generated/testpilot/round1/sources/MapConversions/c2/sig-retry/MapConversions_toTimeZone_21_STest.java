package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.TimeZone;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toTimeZone(Object, Converter)}.
 */
public class MapConversions_toTimeZone_21_STest {

    @Test
    public void testToTimeZone() {
        // 1. When the source object is already a TimeZone, the same instance should be returned.
        TimeZone utc = TimeZone.getTimeZone("UTC");
        assertSame("Should return the same TimeZone instance when input is a TimeZone",
                utc, MapConversions.toTimeZone(utc, null));

        // 2. When the source object is a String, it should be interpreted as a time‑zone ID.
        TimeZone la = MapConversions.toTimeZone("America/Los_Angeles", null);
        assertNotNull("String conversion should never return null for a valid ID", la);
        assertEquals("America/Los_Angeles", la.getID());

        // 3. When the source object is of an unsupported type, the supplied Converter must be used.
        Converter mockConverter = Mockito.mock(Converter.class);
        TimeZone expected = TimeZone.getTimeZone("GMT+1");
        // Corrected argument order: source first, target class second.
        Mockito.when(mockConverter.convert(123, TimeZone.class)).thenReturn(expected);

        TimeZone fromConverter = MapConversions.toTimeZone(123, mockConverter);
        assertSame("Converter should be invoked for unsupported types", expected, fromConverter);
    }
}
