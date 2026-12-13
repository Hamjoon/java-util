package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toAtomicInteger(Object, Converter)}.
 */
public class YearConversions_toAtomicInteger_4_SBTest {

    @Test
    public void testToAtomicInteger() {
        // Arrange – create a mock Converter that pretends to convert any input to the int value 2023
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(Integer.class)))
               .thenReturn(2023);

        // Act – invoke the method under test with a Year instance (the method expects a Year)
        Year input = Year.of(2023);
        AtomicInteger result = YearConversions.toAtomicInteger(input, converter);

        // Assert – the returned AtomicInteger must contain the mocked int value
        assertNotNull("Resulting AtomicInteger should not be null", result);
        assertEquals("AtomicInteger should contain the value supplied by the mock converter",
                     2023, result.get());

        // Verify – the converter should have been called exactly once with the supplied Year and target type Integer
        Mockito.verify(converter, Mockito.times(1)).convert(input, Integer.class);
    }
}
