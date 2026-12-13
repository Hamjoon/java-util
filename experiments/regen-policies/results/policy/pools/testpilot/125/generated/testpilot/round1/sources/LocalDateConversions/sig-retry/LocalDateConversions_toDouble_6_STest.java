package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class LocalDateConversions_toDouble_6_STest {

    @Test
    public void testToDouble() {
        // Arrange – a Converter mock that returns a non‑null ConverterOptions with a ZoneId
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        // Act & Assert – epoch day 0 (1970‑01‑01) should become 0.0
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        double resultEpoch = LocalDateConversions.toDouble(epoch, mockConverter);
        assertEquals(0.0, resultEpoch, 0.0);

        // Act & Assert – epoch day 1 (1970‑01‑02) should become 1.0
        LocalDate nextDay = LocalDate.of(1970, 1, 2);
        double resultNextDay = LocalDateConversions.toDouble(nextDay, mockConverter);
        assertEquals(1.0, resultNextDay, 0.0);
    }
}
