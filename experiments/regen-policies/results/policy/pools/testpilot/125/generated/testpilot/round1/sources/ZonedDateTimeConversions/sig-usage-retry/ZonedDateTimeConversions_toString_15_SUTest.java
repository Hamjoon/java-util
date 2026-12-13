package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toString(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toString_15_SUTest {

    @Test
    public void testToStringReturnsFormattedValue() {
        // Arrange – a concrete ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneId.of("UTC"));

        // Arrange – a mock Converter (the implementation does not use it, but we pass it anyway)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        String actual = ZonedDateTimeConversions.toString(zdt, mockConverter);

        // Assert – the method returns the standard ZonedDateTime string representation
        assertEquals(zdt.toString(), actual);

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }

    @Test
    public void testToStringNullSourceThrowsNPE() {
        // Arrange – a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – passing a null source should throw a NullPointerException
        try {
            ZonedDateTimeConversions.toString(null, mockConverter);
            fail("Expected NullPointerException to be thrown");
        } catch (NullPointerException e) {
            // expected exception
        }

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
