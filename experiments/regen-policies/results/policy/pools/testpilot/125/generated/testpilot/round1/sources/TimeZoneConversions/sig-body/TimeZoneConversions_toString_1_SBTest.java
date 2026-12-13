package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TimeZone;

/**
 * Tests for {@link TimeZoneConversions#toString(Object, Converter)}.
 */
public class TimeZoneConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a known TimeZone instance
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        // The ID returned by TimeZone.getID() for this zone is "America/New_York"
        String expectedId = "America/New_York";

        // Act: invoke the static conversion method (converter argument is not used)
        String actualId = TimeZoneConversions.toString(tz, (Converter) null);

        // Assert: the returned string matches the TimeZone's ID
        assertEquals("The conversion should return the TimeZone ID", expectedId, actualId);
    }
}
