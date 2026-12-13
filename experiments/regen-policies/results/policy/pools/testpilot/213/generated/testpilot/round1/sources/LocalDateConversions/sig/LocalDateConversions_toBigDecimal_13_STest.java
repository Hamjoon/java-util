package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import java.time.LocalDate;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class LocalDateConversions_toBigDecimal_13_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a known LocalDate
        LocalDate date = LocalDate.of(2020, 1, 15);
        // The expected BigDecimal is the epoch day value of the LocalDate
        BigDecimal expected = BigDecimal.valueOf(date.toEpochDay());

        // Act: invoke the conversion method
        BigDecimal actual = LocalDateConversions.toBigDecimal(date, null);

        // Assert: the conversion result matches the expected epoch‑day value
        assertEquals("LocalDate should be converted to its epoch‑day as BigDecimal", expected, actual);
    }
}
