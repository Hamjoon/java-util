package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.ZoneId;
import java.util.TimeZone;

public class ZoneIdConversions_toTimeZone_2_SBTest {

    @Test
    public void testToTimeZone() {
        // Arrange – a valid ZoneId and a dummy Converter (not used by the method)
        ZoneId validZoneId = ZoneId.of("Europe/Paris");
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act – convert the ZoneId to a TimeZone
        TimeZone result = ZoneIdConversions.toTimeZone(validZoneId, dummyConverter);

        // Assert – the conversion yields a non‑null TimeZone with the same ID
        assertNotNull("Resulting TimeZone should not be null", result);
        assertEquals("TimeZone ID should match the original ZoneId",
                     "Europe/Paris", result.getID());

        // Act & Assert – passing an object that is not a ZoneId should throw ClassCastException
        try {
            ZoneIdConversions.toTimeZone("not a ZoneId", dummyConverter);
            fail("Expected ClassCastException when converting a non‑ZoneId object");
        } catch (ClassCastException expected) {
            // Expected path – test passes
        }
    }
}
