package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.TimeZone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Tests for {@link TimeZoneConversions#toString(Object, Converter)}.
 */
public class TimeZoneConversions_toString_1_STest {

    @Test
    public void testToStringWithValidTimeZone() {
        // Arrange: a known TimeZone and a mock Converter (which should not be used)
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the TimeZone to a String
        String result = TimeZoneConversions.toString(tz, mockConverter);

        // Assert: the result should be the TimeZone ID and the converter should remain untouched
        assertEquals("America/New_York", result);
        verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToStringWithNullTimeZoneThrowsNPE() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: passing null should throw a NullPointerException
        assertThrows(NullPointerException.class,
                () -> TimeZoneConversions.toString(null, mockConverter));

        // No interaction with the mock should have occurred
        verifyNoInteractions(mockConverter);
    }
}
