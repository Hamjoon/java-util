package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.TimeZone;

public class TimeZoneConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Arrange
        TimeZone nyZone = TimeZone.getTimeZone("America/New_York");
        TimeZone utcZone = TimeZone.getTimeZone("UTC");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – normal TimeZone instances
        String nyResult = TimeZoneConversions.toString(nyZone, mockConverter);
        assertEquals("America/New_York", nyResult);

        String utcResult = TimeZoneConversions.toString(utcZone, mockConverter);
        assertEquals("UTC", utcResult);

        // Act & Assert – passing a non‑TimeZone should throw ClassCastException
        try {
            TimeZoneConversions.toString("not a timezone", mockConverter);
            fail("Expected ClassCastException when passing a non‑TimeZone object");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
