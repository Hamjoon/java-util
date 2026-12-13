package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.TimeZone;

/**
 * Unit tests for {@link TimeZoneConversions#toString(Object, Converter)}.
 */
public class TimeZoneConversions_toString_1_STest {

    @Test
    public void testToStringWithValidTimeZone() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        TimeZone utc = TimeZone.getTimeZone("UTC");

        // Act
        String utcString = TimeZoneConversions.toString(utc, mockConverter);

        // Assert
        assertEquals("UTC", utcString);
    }

    @Test
    public void testToStringWithNullTimeZoneThrowsNPE() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert
        try {
            TimeZoneConversions.toString(null, mockConverter);
            fail("Expected NullPointerException to be thrown when timezone is null");
        } catch (NullPointerException e) {
            // Expected exception
        }
    }
}
