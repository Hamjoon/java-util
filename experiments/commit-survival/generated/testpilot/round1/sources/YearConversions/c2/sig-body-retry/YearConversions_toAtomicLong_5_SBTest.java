package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class YearConversions_toAtomicLong_5_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – create a mock Converter that pretends to convert any Year to the Integer 2022
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(Year.class), eq(Integer.class))).thenReturn(2022);

        // Act – invoke the method under test with a valid Year instance
        Year sourceYear = Year.of(2022);
        AtomicLong result = YearConversions.toAtomicLong(sourceYear, mockConverter);

        // Assert – verify the AtomicLong contains the expected value and that the mock was used
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the int value returned by the mock converter",
                     2022L, result.get());

        // Verify that the converter was called exactly once with the expected target type
        verify(mockConverter, times(1)).convert(any(Year.class), eq(Integer.class));
    }
}
