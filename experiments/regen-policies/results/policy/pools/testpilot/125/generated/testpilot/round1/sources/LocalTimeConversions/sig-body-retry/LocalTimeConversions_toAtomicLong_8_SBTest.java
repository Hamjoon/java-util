package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;
import java.time.LocalTime;

/**
 * Tests for {@link LocalTimeConversions#toAtomicLong(Object, Converter)}.
 */
public class LocalTimeConversions_toAtomicLong_8_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a mock Converter that will return a known Long value
        Converter mockConverter = Mockito.mock(Converter.class);
        // The method under test expects a LocalTime, not a String.
        LocalTime source = LocalTime.of(12, 34, 56);
        Long expectedLong = 9876543210L;

        // Stub the conversion: when the mock converter is asked to convert the
        // LocalTime to a Long, return the expected value.
        Mockito.when(mockConverter.convert(source, Long.class)).thenReturn(expectedLong);

        // Act: invoke the method under test
        AtomicLong result = LocalTimeConversions.toAtomicLong(source, mockConverter);

        // Assert: the AtomicLong contains the value supplied by the mock Converter
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the value returned by the Converter",
                     expectedLong.longValue(), result.get());

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Long.class);
    }
}
