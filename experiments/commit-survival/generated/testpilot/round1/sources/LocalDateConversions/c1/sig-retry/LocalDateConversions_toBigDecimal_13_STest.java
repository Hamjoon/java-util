package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class LocalDateConversions_toBigDecimal_13_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – create a mock Converter that returns a non‑null ConverterOptions
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // The conversion code only needs a non‑null ZoneId; any value is fine for the test
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        LocalDate date = LocalDate.of(2020, 1, 15);
        // LocalDate.toEpochDay() returns the number of days since 1970‑01‑01,
        // which is the value the conversion method uses for a BigDecimal result
        BigDecimal expected = BigDecimal.valueOf(date.toEpochDay());

        // Act
        BigDecimal actual = LocalDateConversions.toBigDecimal(date, mockConverter);

        // Assert – conversion of a valid LocalDate
        assertEquals("BigDecimal conversion should match epoch day of the LocalDate",
                     expected, actual);

        // Assert – null source should yield null
        assertNull("Conversion of null should return null",
                   LocalDateConversions.toBigDecimal(null, mockConverter));

        // Assert – unsupported type should yield null (method is expected to be type‑safe)
        assertNull("Conversion of an unsupported type should return null",
                   LocalDateConversions.toBigDecimal("not a date", mockConverter));
    }
}
