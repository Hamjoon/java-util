package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

public class OffsetTimeConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 0, ZoneOffset.ofHoursMinutes(2, 0));
        String expected = "13:45:30+02:00";

        // Act
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);

        // Assert
        assertEquals("The string representation of the OffsetTime should match ISO-8601 format", expected, result);

        // Additional check: null handling – the conversion should return null when the source is null
        assertNull("Converting a null value should return null", OffsetTimeConversions.toString(null, mockConverter));
    }
}
