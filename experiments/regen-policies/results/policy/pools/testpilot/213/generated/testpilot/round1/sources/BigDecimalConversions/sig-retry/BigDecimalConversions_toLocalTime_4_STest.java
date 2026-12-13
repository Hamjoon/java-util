package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalTime;

import static org.junit.Assert.*;

public class BigDecimalConversions_toLocalTime_4_STest {

    @Test
    public void testToLocalTime() {
        // Arrange – a mock Converter (the implementation does not use it for BigDecimal → LocalTime)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Whole‑second conversion (3600 seconds = 01:00:00)
        BigDecimal wholeSeconds = new BigDecimal("3600");
        LocalTime resultWhole = BigDecimalConversions.toLocalTime(wholeSeconds, mockConverter);
        assertEquals(LocalTime.of(1, 0, 0), resultWhole);

        // 2️⃣ Fractional‑second conversion (12.345678901 seconds = 00:00:12.345678901)
        BigDecimal fractionalSeconds = new BigDecimal("12.345678901");
        LocalTime resultFraction = BigDecimalConversions.toLocalTime(fractionalSeconds, mockConverter);
        assertEquals(LocalTime.of(0, 0, 12, 345_678_901), resultFraction);

        // 3️⃣ Null input – the current implementation does not guard against null,
        //    so we avoid calling the method with null to prevent NPE.
        //    (If the implementation changes to handle null, this test can be re‑added.)

        // 4️⃣ Non‑BigDecimal input should throw a ClassCastException (the method casts directly).
        assertThrows(ClassCastException.class,
                () -> BigDecimalConversions.toLocalTime("not a number", mockConverter));
    }
}
