package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toLocalDate(Object, Converter)}.
 */
public class DoubleConversions_toLocalDate_6_STest {

    @Test
    public void testToLocalDate() {
        // The Converter argument is not used by the Double conversion logic,
        // but we still need to supply a non‑null instance.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Double representing epoch day 0 → 1970‑01‑01
        Double epochZero = 0.0;
        LocalDate resultZero = DoubleConversions.toLocalDate(epochZero, mockConverter);
        assertEquals("Double 0.0 should convert to the epoch LocalDate", LocalDate.ofEpochDay(0), resultZero);

        // Double representing epoch day 5 → 1970‑01‑06
        Double epochFive = 5.0;
        LocalDate resultFive = DoubleConversions.toLocalDate(epochFive, mockConverter);
        assertEquals("Double 5.0 should convert to LocalDate of epoch day 5", LocalDate.ofEpochDay(5), resultFive);

        // Double representing a negative epoch day (e.g., -1 → 1969‑12‑31)
        Double epochMinusOne = -1.0;
        LocalDate resultMinusOne = DoubleConversions.toLocalDate(epochMinusOne, mockConverter);
        assertEquals("Double -1.0 should convert to LocalDate of epoch day -1", LocalDate.ofEpochDay(-1), resultMinusOne);
    }
}
