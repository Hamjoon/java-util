package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDate;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalDateConversions_toDouble_6_STest {

    @Test
    public void testToDouble() {
        // Arrange – a known LocalDate and its epoch‑day value
        LocalDate date = LocalDate.of(2020, 1, 2);
        double expected = date.toEpochDay();

        // 1) Direct conversion when the source object is already a LocalDate
        Converter mockConverter1 = Mockito.mock(Converter.class);
        double directResult = LocalDateConversions.toDouble(date, mockConverter1);
        assertEquals("Direct LocalDate conversion should yield epoch day as double",
                     expected, directResult, 0.0);
        // The converter must not be consulted for a LocalDate input
        Mockito.verifyNoInteractions(mockConverter1);

        // 2) Indirect conversion via a Converter (e.g., from a String)
        String stringInput = "2020-01-02";
        Converter mockConverter2 = Mockito.mock(Converter.class);
        Mockito.when(mockConverter2.convert(Mockito.eq(stringInput), Mockito.eq(LocalDate.class)))
               .thenReturn(date);

        double indirectResult = LocalDateConversions.toDouble(stringInput, mockConverter2);
        assertEquals("Conversion via Converter should also yield epoch day as double",
                     expected, indirectResult, 0.0);
        // Verify that the converter was asked exactly once for the expected conversion
        Mockito.verify(mockConverter2, Mockito.times(1))
               .convert(Mockito.eq(stringInput), Mockito.eq(LocalDate.class));
    }
}
