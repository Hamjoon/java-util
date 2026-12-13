package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Fixed test – the mock {@link Converter} now returns a non‑null {@link ConverterOptions}
 * instance, preventing the NPE that occurred when {@code LocalDateConversions.toBigInteger}
 * tried to call {@code converter.getOptions().getZoneId()}.
 */
public class LocalDateConversions_toBigInteger_12_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter that returns a default ConverterOptions (non‑null)
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = new ConverterOptions();               // uses default ZoneId
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act & Assert – conversion from a LocalDate (1970‑01‑02) should yield
        // 86 400 000 milliseconds = 86400000
        LocalDate localDate = LocalDate.of(1970, 1, 2);
        BigInteger fromLocalDate = LocalDateConversions.toBigInteger(localDate, converter);
        assertEquals(BigInteger.valueOf(86_400_000L), fromLocalDate);

        // Act & Assert – conversion from a java.util.Date representing the epoch (0 ms) should yield 0
        Date epochDate = new Date(0L);
        BigInteger fromDate = LocalDateConversions.toBigInteger(epochDate, converter);
        assertEquals(BigInteger.ZERO, fromDate);
    }
}
