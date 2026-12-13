package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.Test;
import static org.junit.Assert.*;

public class LocalDateConversions_toBigDecimal_13_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a known LocalDate and a mock Converter (not used by the method)
        LocalDate date = LocalDate.of(2020, 1, 2);
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);

        // Act – convert the LocalDate to BigDecimal
        BigDecimal result = LocalDateConversions.toBigDecimal(date, mockConverter);

        // Assert – the conversion should yield the epoch‑day value as a BigDecimal
        BigDecimal expected = BigDecimal.valueOf(date.toEpochDay());
        assertEquals("LocalDate should be converted to its epoch‑day as BigDecimal", expected, result);

        // Additional edge‑case checks (still within the same @Test method)

        // Null input should return null
        assertNull("Null source should produce null", LocalDateConversions.toBigDecimal(null, mockConverter));

        // Non‑LocalDate input should also return null (method is specific to LocalDate)
        assertNull("Non‑LocalDate source should produce null", LocalDateConversions.toBigDecimal("2020-01-02", mockConverter));
    }
}
