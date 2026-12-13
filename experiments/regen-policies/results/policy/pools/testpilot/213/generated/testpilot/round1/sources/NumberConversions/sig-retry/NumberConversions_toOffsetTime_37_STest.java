package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.OffsetTime;

/**
 * Tests for {@link NumberConversions#toOffsetTime(Object, Converter)}.
 */
public class NumberConversions_toOffsetTime_37_STest {

    @Test
    public void testToOffsetTime() {
        // Arrange – a string that can be parsed as an OffsetTime
        String offsetTimeString = "12:34:56+03:00";
        OffsetTime expectedFromString = OffsetTime.parse(offsetTimeString);
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the converter so that it knows how to turn the String into an OffsetTime
        Mockito.when(mockConverter.convert(offsetTimeString, OffsetTime.class)).thenReturn(expectedFromString);

        // Act – convert from a String
        OffsetTime resultFromString = NumberConversions.toOffsetTime(offsetTimeString, mockConverter);

        // Assert – the conversion from String yields the expected OffsetTime
        assertEquals("String should be parsed to the correct OffsetTime", expectedFromString, resultFromString);

        // Arrange – an already‑created OffsetTime instance
        OffsetTime originalOffsetTime = OffsetTime.parse("23:45:01-05:00");
        // For completeness, stub the converter for this case as well (even though the method should return the value unchanged)
        Mockito.when(mockConverter.convert(originalOffsetTime, OffsetTime.class)).thenReturn(originalOffsetTime);

        // Act – convert from an OffsetTime (should return the same instance or an equal one)
        OffsetTime resultFromOffsetTime = NumberConversions.toOffsetTime(originalOffsetTime, mockConverter);

        // Assert – the conversion of an OffsetTime returns an equal OffsetTime
        assertEquals("OffsetTime input should be returned unchanged", originalOffsetTime, resultFromOffsetTime);
    }
}
