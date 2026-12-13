package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.Assert.*;

public class BigDecimalConversions_toDate_10_STest {

    @Test
    public void testToDate() {
        // 1. Convert a non‑null BigDecimal representing epoch **seconds**
        //    (BigDecimalConversions treats the value as seconds, not milliseconds)
        BigDecimal bd = new BigDecimal("1622548800"); // 2021‑06‑01T12:00:00Z in seconds
        Date expected = new Date(1622548800L * 1000); // convert seconds to milliseconds
        Date actual = BigDecimalConversions.toDate(bd, null);
        assertEquals("BigDecimal should be converted to Date using its long value interpreted as seconds",
                     expected, actual);

        // 2. Verify that a null source returns null
        assertNull("Null source must yield null", BigDecimalConversions.toDate(null, null));

        // 3. Pass a mock Converter (the method does not use it, but we ensure it does not break)
        Converter mockConverter = Mockito.mock(Converter.class);
        Date actualWithMock = BigDecimalConversions.toDate(bd, mockConverter);
        assertEquals("Conversion should be identical when a Converter is supplied",
                     expected, actualWithMock);
    }
}
