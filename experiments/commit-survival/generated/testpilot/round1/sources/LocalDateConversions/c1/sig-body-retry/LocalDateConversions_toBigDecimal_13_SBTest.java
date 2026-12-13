package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateConversions_toBigDecimal_13_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a LocalDate that maps to the epoch start (1970‑01‑01)
        LocalDate epochDay = LocalDate.of(1970, 1, 1);

        // Mock the Converter and its options so that getZoneId() returns a valid ZoneId.
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(converter.getOptions()).thenReturn(options);

        // Act – convert the LocalDate to a BigDecimal via the LocalDateConversions utility.
        BigDecimal result = LocalDateConversions.toBigDecimal(epochDay, converter);

        // Assert – the Instant representing the start of the epoch day is 0 seconds,
        // therefore the resulting BigDecimal should be exactly zero.
        assertEquals("Conversion of the epoch LocalDate should yield BigDecimal.ZERO",
                     BigDecimal.ZERO, result);
    }
}
