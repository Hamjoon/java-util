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
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        ZoneId zoneId = ZoneId.of("America/New_York");

        // Act
        TimeZone tz = ZoneIdConversions.toTimeZone(zoneId, mockConverter);

        // Assert – normal conversion
        assertNotNull("TimeZone should not be null", tz);
        assertEquals("TimeZone ID should match ZoneId ID", zoneId.getId(), tz.getID());

        // Verify that the converter is not used by the method
        Mockito.verifyZeroInteractions(mockConverter);

        // Assert – null handling (should throw NPE)
        try {
            ZoneIdConversions.toTimeZone(null, mockConverter);
            fail("Expected NullPointerException when converting null ZoneId");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
