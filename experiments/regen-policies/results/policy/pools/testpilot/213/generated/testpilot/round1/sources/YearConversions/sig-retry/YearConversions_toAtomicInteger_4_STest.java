package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Year;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class YearConversions_toAtomicInteger_4_STest {

    @Test
    public void testToAtomicInteger_WithYear() {
        // Mock Converter – it should never be used for a direct Year conversion
        Converter mockConverter = mock(Converter.class);

        Year year = Year.of(1999);
        AtomicInteger result = YearConversions.toAtomicInteger(year, mockConverter);

        assertNotNull("Result should not be null for a valid Year", result);
        assertEquals("AtomicInteger value should match Year value", 1999, result.get());

        // Verify that the converter was never invoked
        verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToAtomicInteger_WithNull() {
        // Mock Converter – it should never be used when the source is null
        Converter mockConverter = mock(Converter.class);

        AtomicInteger result = YearConversions.toAtomicInteger(null, mockConverter);

        assertNull("Result should be null when input is null", result);

        // Verify that the converter was never invoked
        verifyNoInteractions(mockConverter);
    }
}
