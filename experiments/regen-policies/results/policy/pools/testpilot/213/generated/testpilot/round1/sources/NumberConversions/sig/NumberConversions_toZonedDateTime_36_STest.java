package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZonedDateTime;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NumberConversions_toZonedDateTime_36_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a ZonedDateTime instance that should be returned unchanged
        ZonedDateTime expected = ZonedDateTime.parse("2023-01-01T12:00:00Z");

        // Create a mock Converter – it should never be invoked because the input is already a ZonedDateTime
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        ZonedDateTime actual = NumberConversions.toZonedDateTime(expected, mockConverter);

        // Assert: the returned value is the same (or equal) ZonedDateTime instance
        assertEquals("The returned ZonedDateTime should be equal to the input", expected, actual);
        // Verify that the converter was not used at all
        verifyNoInteractions(mockConverter);
    }
}
