package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;

public class NumberConversions_toYear_37_SBTest {

    @Test
    public void testToYear() {
        // Normal conversion from Integer
        Year y1 = NumberConversions.toYear(Integer.valueOf(2023), null);
        assertEquals(Year.of(2023), y1);

        // Conversion from Double (fractional part is discarded by shortValue)
        Year y2 = NumberConversions.toYear(Double.valueOf(2023.9), null);
        assertEquals(Year.of(2023), y2);

        // Conversion from Long
        Year y3 = NumberConversions.toYear(Long.valueOf(1999L), null);
        assertEquals(Year.of(1999), y3);

        // Conversion where shortValue overflows (short range is -32768..32767)
        int overflow = 40000; // shortValue will be (short)40000 == -25536
        Year y4 = NumberConversions.toYear(Integer.valueOf(overflow), null);
        assertEquals(Year.of((short) overflow), y4);

        // Passing a non‑Number should result in ClassCastException
        try {
            NumberConversions.toYear("2020", null);
            fail("Expected ClassCastException when passing a non‑Number");
        } catch (ClassCastException expected) {
            // expected
        }

        // Passing null should result in NullPointerException
        try {
            NumberConversions.toYear(null, null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
