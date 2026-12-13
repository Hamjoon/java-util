package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class MapConversions_toOffsetTime_26_STest {

    @Test
    public void testToOffsetTime() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from a well‑formed ISO‑8601 string.
        //    The method should parse the string itself and must NOT invoke
        //    the supplied Converter.
        // -----------------------------------------------------------------
        String isoString = "12:34:56+02:00";
        OffsetTime expectedFromString = OffsetTime.parse(isoString);

        Converter mockConverter = Mockito.mock(Converter.class);
        OffsetTime actualFromString = MapConversions.toOffsetTime(isoString, mockConverter);

        assertEquals("String should be parsed to the correct OffsetTime", expectedFromString, actualFromString);
        // No interaction with the mock – the conversion is handled internally.
        Mockito.verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2) Fallback to the supplied Converter for an unsupported type.
        //    When the input object is not a type that MapConversions knows
        //    how to handle, it should delegate to converter.convert(...).
        // -----------------------------------------------------------------
        Object unknown = new Object();
        OffsetTime fallbackResult = OffsetTime.of(1, 2, 3, 0, ZoneOffset.UTC);
        Mockito.when(mockConverter.convert(unknown, OffsetTime.class)).thenReturn(fallbackResult);

        OffsetTime actualFromUnknown = MapConversions.toOffsetTime(unknown, mockConverter);

        assertEquals("Fallback conversion should return the value supplied by the mock Converter",
                     fallbackResult, actualFromUnknown);
        // Verify that the delegate method was indeed called once with the correct arguments.
        Mockito.verify(mockConverter).convert(unknown, OffsetTime.class);
        // No further interactions.
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
