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
    public void testToString_WithValidOffsetTime() {
        // Arrange – a realistic OffsetTime instance
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789,
                ZoneOffset.ofHoursMinutes(2, 30));

        // A mock Converter – the method under test should not invoke any
        // conversion logic on it for a proper OffsetTime value.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the OffsetTime to a String
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);

        // Assert – the result must match OffsetTime's default ISO‑8601 string
        assertEquals("OffsetTime should be rendered using its standard toString()",
                offsetTime.toString(), result);
    }

    @Test
    public void testToString_WithNullSource_ThrowsNPE() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – a null source should cause a NullPointerException
        try {
            OffsetTimeConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
