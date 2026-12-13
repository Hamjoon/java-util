package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.Assert.*;

public class LocalDateConversions_toBigDecimal_13_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a LocalDate that maps to the epoch start (1970‑01‑01)
        LocalDate epochDay = LocalDate.of(1970, 1, 1);
        // A Converter is required by the API but not used for this simple conversion.
        // Using a mock keeps the test lightweight and independent of the full conversion framework.
        Converter converter = org.mockito.Mockito.mock(Converter.class);

        // Act – convert the LocalDate to a BigDecimal via the LocalDateConversions utility.
        BigDecimal result = LocalDateConversions.toBigDecimal(epochDay, converter);

        // Assert – the Instant representing the start of the epoch day is 0 seconds,
        // therefore the resulting BigDecimal should be exactly zero.
        assertEquals("Conversion of the epoch LocalDate should yield BigDecimal.ZERO",
                     BigDecimal.ZERO, result);
    }
}
