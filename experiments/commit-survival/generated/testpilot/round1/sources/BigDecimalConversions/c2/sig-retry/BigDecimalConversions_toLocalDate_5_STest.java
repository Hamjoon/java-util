package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toLocalDate(Object, Converter)}.
 */
public class BigDecimalConversions_toLocalDate_5_STest {

    @Test
    public void testToLocalDate() {
        // Arrange – a mock Converter that returns a non‑null ConverterOptions with a ZoneId
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.systemDefault());
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act & Assert – zero epoch day → 1970‑01‑01
        LocalDate resultZero = BigDecimalConversions.toLocalDate(BigDecimal.ZERO, converter);
        assertEquals(LocalDate.ofEpochDay(0L), resultZero);

        // Act & Assert – positive epoch day → 1970‑01‑02
        LocalDate resultOne = BigDecimalConversions.toLocalDate(BigDecimal.ONE, converter);
        assertEquals(LocalDate.ofEpochDay(1L), resultOne);

        // Act & Assert – negative epoch day → 1969‑12‑31
        LocalDate resultNeg = BigDecimalConversions.toLocalDate(new BigDecimal("-1"), converter);
        assertEquals(LocalDate.ofEpochDay(-1L), resultNeg);
    }
}
