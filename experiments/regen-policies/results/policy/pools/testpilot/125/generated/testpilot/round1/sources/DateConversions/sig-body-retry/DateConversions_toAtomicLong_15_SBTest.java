package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Fixed test for {@link DateConversions#toAtomicLong(Date, Converter)}.
 *
 * The original test attempted to pass a {@code String} to the method, which
 * expects a {@code Date} and therefore caused a {@code ClassCastException}
 * at runtime.  This version only exercises the intended {@code Date} path
 * and verifies that the supplied {@code Converter} is *not* used for this
 * conversion.
 */
public class DateConversions_toAtomicLong_15_SBTest {

    @Test
    public void testToAtomicLong_WithDate() {
        // Arrange – a mock Converter that should NOT be invoked for Date conversion
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert a java.util.Date (the built‑in conversion should be used)
        Date date = new Date(1609459200000L); // 2021‑01‑01T00:00:00Z
        AtomicLong fromDate = DateConversions.toAtomicLong(date, mockConverter);

        // Assert – the AtomicLong contains the epoch milliseconds of the Date
        assertEquals("AtomicLong should contain the Date's epoch milliseconds",
                     date.getTime(), fromDate.get());

        // Verify – the mock converter was never invoked
        Mockito.verifyNoInteractions(mockConverter);
    }
}
