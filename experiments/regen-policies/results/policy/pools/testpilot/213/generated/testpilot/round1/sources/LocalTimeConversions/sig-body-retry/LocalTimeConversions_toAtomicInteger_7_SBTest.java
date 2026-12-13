package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalTimeConversions_toAtomicInteger_7_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange: create a mock Converter that returns a known Long value
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalTime input = LocalTime.of(12, 34, 56); // arbitrary LocalTime value
        Mockito.when(mockConverter.convert(Mockito.eq(input), Mockito.eq(Long.class)))
               .thenReturn(42L);

        // Act: invoke the method under test
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(input, mockConverter);

        // Assert: verify the result is as expected and the mock was used correctly
        assertNotNull("Resulting AtomicInteger should not be null", result);
        assertEquals("AtomicInteger should contain the int value of the converted long", 42, result.get());

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(input, Long.class);
    }
}
