package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalTime;

/**
 * Tests for {@link LocalTimeConversions#toString(Object, Converter)}.
 */
public class LocalTimeConversions_toString_9_STest {

    @Test
    public void testToString() {
        // Arrange
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – normal conversion
        String result = LocalTimeConversions.toString(time, mockConverter);

        // Assert – should be the standard ISO‑8601 representation
        assertEquals("13:45:30.123456789", result);
        // The converter should not be consulted for a plain LocalTime instance
        Mockito.verifyZeroInteractions(mockConverter);

        // Act – null input
        String nullResult = LocalTimeConversions.toString(null, mockConverter);

        // Assert – null should be propagated as null
        assertNull(nullResult);
    }
}
