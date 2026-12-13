package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDate;

/**
 * Tests for {@link DoubleConversions#toLocalDate(Object, Converter)}.
 */
public class DoubleConversions_toLocalDate_6_SBTest {

    @Test
    public void testToLocalDateFromDouble() {
        // -----------------------------------------------------------------
        // 1) Direct conversion when the source object is a Double representing
        //    the epoch day (the number of days since 1970‑01‑01).
        // -----------------------------------------------------------------
        Double source = 19487.0; // 2023‑05‑10
        LocalDate expected = LocalDate.of(2023, 5, 10);

        // The converter is not needed for this path – we can safely pass null.
        LocalDate actual = DoubleConversions.toLocalDate(source, null);
        assertEquals("LocalDate should be derived from the supplied epoch‑day Double",
                     expected, actual);
    }

    @Test
    public void testToLocalDateFromStringUsingConverter() {
        // -----------------------------------------------------------------
        // 2) Conversion when the source object is a String and a Converter is required.
        // -----------------------------------------------------------------
        // Mock a Converter that knows how to turn the String into a Double
        // representing the epoch day.
        Converter mockConverter = Mockito.mock(Converter.class);
        String dateString = "2023-06-15";
        Double epochDay = 19523.0; // 2023‑06‑15
        LocalDate expected = LocalDate.of(2023, 6, 15);

        // Stub the mock: when asked to convert the String to Double, return the prepared value.
        Mockito.when(mockConverter.convert(dateString, Double.class))
               .thenReturn(epochDay);

        // Perform the conversion via DoubleConversions.
        LocalDate actual = DoubleConversions.toLocalDate(dateString, mockConverter);
        assertEquals("LocalDate should be derived from the Double produced by the Converter",
                     expected, actual);

        // Verify that the mock Converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(dateString, Double.class);
    }
}
