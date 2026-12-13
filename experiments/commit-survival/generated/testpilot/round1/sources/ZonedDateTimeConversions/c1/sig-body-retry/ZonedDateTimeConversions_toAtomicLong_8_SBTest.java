package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toAtomicLong_8_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a mock Converter that returns a known Long value
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime input = ZonedDateTime.of(2020, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        Mockito.when(mockConverter.convert(input, Long.class)).thenReturn(12345L);

        // Act: invoke the method under test
        AtomicLong result = ZonedDateTimeConversions.toAtomicLong(input, mockConverter);

        // Assert: verify the AtomicLong contains the expected value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the converted long value", 12345L, result.get());

        // Verify that the converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(input, Long.class);
    }
}
