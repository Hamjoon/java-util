package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.Assert.*;

public class LocalDateConversions_toBigDecimal_13_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalDate date = LocalDate.of(2020, 1, 15);
        BigDecimal expected = BigDecimal.valueOf(date.toEpochDay());

        // Act
        BigDecimal actual = LocalDateConversions.toBigDecimal(date, mockConverter);

        // Assert – conversion of a valid LocalDate
        assertEquals("BigDecimal conversion should match epoch day of the LocalDate", expected, actual);

        // Assert – null source should yield null
        assertNull("Conversion of null should return null", LocalDateConversions.toBigDecimal(null, mockConverter));

        // Assert – unsupported type should yield null (method is expected to be type‑safe)
        assertNull("Conversion of an unsupported type should return null",
                LocalDateConversions.toBigDecimal("not a date", mockConverter));
    }
}
