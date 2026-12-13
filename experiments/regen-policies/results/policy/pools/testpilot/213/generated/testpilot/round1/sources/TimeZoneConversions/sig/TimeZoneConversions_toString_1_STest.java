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
    public void testToString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        TimeZone utc = TimeZone.getTimeZone("UTC");

        // Act
        String utcString = TimeZoneConversions.toString(utc, mockConverter);
        String nullString = TimeZoneConversions.toString(null, mockConverter);

        // Assert
        assertEquals("UTC", utcString);
        assertNull(nullString);
    }
}
