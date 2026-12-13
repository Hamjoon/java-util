package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalTimeConversions#toAtomicLong(Object, Converter)}.
 */
public class LocalTimeConversions_toAtomicLong_8_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a mock Converter that will return a known Long value
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "someString";
        Long expectedLong = 9876543210L;

        // The library's Converter is expected to have a method:
        // <T> T convert(Object from, Class<T> toClass)
        // We stub that call for Long.class.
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
