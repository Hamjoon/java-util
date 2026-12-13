package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateConversions_toAtomicLong_7_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – create a mock Converter that will be used by the conversion method
        Converter mockConverter = mock(Converter.class);
        LocalDate inputDate = LocalDate.of(2020, 1, 1);

        // Define the behaviour of the mock: when asked to convert the LocalDate to Long,
        // it should return the primitive long value 42L.
        when(mockConverter.convert(eq(inputDate), eq(Long.class))).thenReturn(42L);

        // Act – invoke the method under test
        AtomicLong result = LocalDateConversions.toAtomicLong(inputDate, mockConverter);

        // Assert – the returned AtomicLong should contain the value supplied by the mock
        assertNotNull("Resulting AtomicLong must not be null", result);
        assertEquals("AtomicLong should contain the converted long value", 42L, result.get());

        // Verify that the mock was used exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq(inputDate), eq(Long.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
