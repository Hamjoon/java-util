package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetTimeConversions#toString(Object, Converter)}.
 */
public class OffsetTimeConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // Arrange – a realistic OffsetTime instance
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789,
                ZoneOffset.ofHoursMinutes(2, 30));

        // A mock Converter – the method under test should not invoke any
        // conversion logic on it for a proper OffsetTime value.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the OffsetTime to a String
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);

        // Assert – the result must match OffsetTime's default ISO‑8601 string
        assertEquals("OffsetTime should be rendered using its standard toString()", offsetTime.toString(), result);

        // Also verify that a null source yields a null result (no NPE)
        String nullResult = OffsetTimeConversions.toString(null, mockConverter);
        assertNull("Converting a null value should return null", nullResult);
    }
}
