package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.Assert.*;

public class BigDecimalConversions_toLocalDate_5_STest {

    @Test
    public void testToLocalDate() {
        // 1️⃣ Direct LocalDate input – the method should return an equal LocalDate
        LocalDate expected = LocalDate.of(2022, 3, 14);
        LocalDate fromLocalDate = expected;
        LocalDate resultFromLocalDate = BigDecimalConversions.toLocalDate(fromLocalDate, (Converter) null);
        assertEquals("Conversion of an existing LocalDate should return the same value", expected, resultFromLocalDate);

        // 2️⃣ BigDecimal representing the epoch‑day count – the method should convert it to the correct LocalDate
        long epochDay = expected.toEpochDay();               // days since 1970‑01‑01
        BigDecimal fromBigDecimal = BigDecimal.valueOf(epochDay);
        LocalDate resultFromBigDecimal = BigDecimalConversions.toLocalDate(fromBigDecimal, (Converter) null);
        assertEquals("BigDecimal epoch‑day should be converted to the correct LocalDate", expected, resultFromBigDecimal);
    }
}
