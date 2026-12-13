package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.ZoneId;
import java.util.TimeZone;
import com.cedarsoftware.util.convert.Converter;   // added import for Converter

public class ZoneIdConversions_toTimeZone_2_STest {

    @Test
    public void testToTimeZone() {
        // Arrange: a known ZoneId and a mock Converter (which should not be used)
        ZoneId zoneId = ZoneId.of("America/New_York");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the ZoneId to a TimeZone
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, mockConverter);

        // Assert: the conversion yields a non‑null TimeZone with the expected ID
        assertNotNull("Converted TimeZone should not be null", tz);
        assertEquals("TimeZone ID should match the original ZoneId ID",
                     "America/New_York", tz.getID());

        // Also verify that the mock Converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);   // updated to the correct Mockito method
    }
}
