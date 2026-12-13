package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;

public class LocalDateConversions_toAtomicLong_7_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a known LocalDate and a mock Converter (not used by the method)
        LocalDate date = LocalDate.of(2020, 5, 15);
        long expectedEpochDay = date.toEpochDay();   // LocalDate#toEpochDay returns the number of days since 1970‑01‑01
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act – convert the LocalDate to an AtomicLong
        AtomicLong result = LocalDateConversions.toAtomicLong(date, mockConverter);

        // Assert – the conversion yields a non‑null AtomicLong with the correct value
        assertNotNull("Result should not be null for a non‑null LocalDate", result);
        assertEquals("AtomicLong value should match the LocalDate epoch day", expectedEpochDay, result.get());

        // Also verify that a null source returns null (the method should handle null gracefully)
        assertNull("Result should be null when the source object is null",
                LocalDateConversions.toAtomicLong(null, mockConverter));
    }
}
