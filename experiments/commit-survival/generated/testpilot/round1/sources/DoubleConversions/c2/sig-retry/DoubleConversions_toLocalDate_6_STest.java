package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.ZoneId;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toLocalDate(Object, Converter)}.
 */
public class DoubleConversions_toLocalDate_6_STest {

    @Test
    public void testToLocalDate() {
        // The Double conversion logic needs a non‑null Converter whose
        // getOptions().getZoneId() returns a valid ZoneId.  We therefore
        // stub the required calls on the mock.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        // Double representing epoch day 0 → 1970‑01‑01
        Double epochZero = 0.0;
        LocalDate resultZero = DoubleConversions.toLocalDate(epochZero, mockConverter);
        assertEquals("Double 0.0 should convert to the epoch LocalDate",
                     LocalDate.ofEpochDay(0), resultZero);

        // Double representing epoch day 5 → 1970‑01‑06
        Double epochFive = 5.0;
        LocalDate resultFive = DoubleConversions.toLocalDate(epochFive, mockConverter);
        assertEquals("Double 5.0 should convert to LocalDate of epoch day 5",
                     LocalDate.ofEpochDay(5), resultFive);

        // Double representing a negative epoch day (e.g., -1 → 1969‑12‑31)
        Double epochMinusOne = -1.0;
        LocalDate resultMinusOne = DoubleConversions.toLocalDate(epochMinusOne, mockConverter);
        assertEquals("Double -1.0 should convert to LocalDate of epoch day -1",
                     LocalDate.ofEpochDay(-1), resultMinusOne);
    }
}
