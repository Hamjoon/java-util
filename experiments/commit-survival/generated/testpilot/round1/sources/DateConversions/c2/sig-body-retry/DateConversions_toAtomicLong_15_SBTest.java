package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toAtomicLong(Object, Converter)}.
 */
public class DateConversions_toAtomicLong_15_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – create a mock Converter that pretends to convert any input to the long value 123L
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Long.class))).thenReturn(123L);

        // Act – invoke the method under test with a Date (the method expects a Date)
        Date input = new Date(); // any non‑null Date instance
        AtomicLong result = DateConversions.toAtomicLong(input, mockConverter);

        // Assert – the returned AtomicLong should contain the mocked long value
        assertNotNull("Resulting AtomicLong must not be null", result);
        assertEquals("AtomicLong should contain the value supplied by the mock converter", 123L, result.get());

        // Verify – the converter's convert method should have been called exactly once with the same arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(input, Long.class);
    }
}
