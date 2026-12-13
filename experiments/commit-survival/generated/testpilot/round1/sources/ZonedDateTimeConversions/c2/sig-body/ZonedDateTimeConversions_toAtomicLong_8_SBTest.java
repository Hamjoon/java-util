package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code ZonedDateTimeConversions.toAtomicLong(Object, Converter)} method.
 */
public class ZonedDateTimeConversions_toAtomicLong_8_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – create a mock Converter that always returns a known Long value
        Converter mockConverter = Mockito.mock(Converter.class);
        final Long expectedLong = 9_876_543_210L;
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenReturn(expectedLong);

        // Act – invoke the method under test
        Object dummyInput = "dummy value";
        AtomicLong atomicResult = ZonedDateTimeConversions.toAtomicLong(dummyInput, mockConverter);

        // Assert – the AtomicLong should contain the value supplied by the mock Converter
        assertNotNull("Resulting AtomicLong must not be null", atomicResult);
        assertEquals("AtomicLong should contain the converted long value",
                     expectedLong.longValue(), atomicResult.get());

        // Verify that the Converter was asked to convert the original object to Long exactly once
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(dummyInput, Long.class);
    }
}
