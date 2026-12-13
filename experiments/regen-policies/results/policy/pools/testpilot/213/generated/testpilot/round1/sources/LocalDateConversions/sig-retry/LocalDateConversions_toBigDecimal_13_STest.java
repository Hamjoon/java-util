package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.Assert.*;

public class LocalDateConversions_toBigDecimal_13_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a known LocalDate
        LocalDate date = LocalDate.of(2020, 1, 15);
        // The expected BigDecimal is the epoch day value of the LocalDate
        BigDecimal expected = BigDecimal.valueOf(date.toEpochDay());

        // Act: invoke the conversion method with a non‑null Converter instance
        Converter converter = new Converter();               // <-- provide a real Converter instead of null
        BigDecimal actual = LocalDateConversions.toBigDecimal(date, converter);

        // Assert: the conversion result matches the expected epoch‑day value
        assertEquals("LocalDate should be converted to its epoch‑day as BigDecimal",
                     expected, actual);
    }
}
