package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link InstantConversions#toAtomicLong(Object, Converter)}.
 */
public class InstantConversions_toAtomicLong_6_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – create a mock Converter that will be asked to convert a String to Long
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "456";
        Long expectedLong = 456L;
        Mockito.when(mockConverter.convert(source, Long.class)).thenReturn(expectedLong);

        // Act – invoke the method under test
        AtomicLong result = InstantConversions.toAtomicLong(source, mockConverter);

        // Assert – the returned AtomicLong should contain the expected value
        assertNotNull("Resulting AtomicLong must not be null", result);
        assertEquals("AtomicLong should contain the value supplied by the Converter",
                     expectedLong.longValue(), result.get());

        // Verify – the mock Converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Long.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
