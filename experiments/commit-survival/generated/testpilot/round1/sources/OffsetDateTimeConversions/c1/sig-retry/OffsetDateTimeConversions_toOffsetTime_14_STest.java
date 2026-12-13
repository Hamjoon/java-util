package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toOffsetTime_14_STest {

    @Test
    public void testToOffsetTime() {
        // -----------------------------------------------------------------
        // 1) Verify that a well‑formed ISO‑8601 string is parsed correctly
        //    and that the supplied Converter is *not* used for this case.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        String isoString = "12:34:56+02:00";
        OffsetTime expectedFromString = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(2));

        OffsetTime actualFromString = OffsetDateTimeConversions.toOffsetTime(isoString, mockConverter);
        assertEquals("String should be parsed to the correct OffsetTime", expectedFromString, actualFromString);
        // The conversion of a String should be handled internally – the mock must stay untouched.
        Mockito.verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2) Verify that for an unsupported type the method delegates to the
        //    provided Converter and returns whatever the Converter supplies.
        // -----------------------------------------------------------------
        Object unknownObject = new Object();
        OffsetTime expectedFromConverter = OffsetTime.of(1, 2, 3, 0, ZoneOffset.UTC);
        // The real Converter API provides a `convert` method, not `convertIfNecessary`.
        Mockito.when(mockConverter.convert(Mockito.eq(unknownObject), Mockito.eq(OffsetTime.class)))
               .thenReturn(expectedFromConverter);

        OffsetTime actualFromConverter = OffsetDateTimeConversions.toOffsetTime(unknownObject, mockConverter);
        assertSame("Result should be the exact instance returned by the Converter",
                   expectedFromConverter, actualFromConverter);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(unknownObject, OffsetTime.class);
    }
}
