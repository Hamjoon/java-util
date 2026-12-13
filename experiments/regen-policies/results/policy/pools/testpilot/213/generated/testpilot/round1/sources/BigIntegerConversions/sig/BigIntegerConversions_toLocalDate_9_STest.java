package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.time.LocalDate;

public class BigIntegerConversions_toLocalDate_9_STest {

    @Test
    public void testToLocalDate() {
        // Arrange – a mock Converter that simply returns the supplied value unchanged
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convertIfNecessary(Mockito.any(), Mockito.eq(LocalDate.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act & Assert – zero (epoch day 0) → 1970‑01‑01
        LocalDate epoch = BigIntegerConversions.toLocalDate(BigInteger.ZERO, converter);
        assertEquals(LocalDate.of(1970, 1, 1), epoch);

        // Act & Assert – positive epoch day (10) → 1970‑01‑11
        LocalDate plusTen = BigIntegerConversions.toLocalDate(BigInteger.valueOf(10), converter);
        assertEquals(LocalDate.ofEpochDay(10), plusTen);

        // Act & Assert – negative epoch day (‑5) → 1969‑12‑27
        LocalDate minusFive = BigIntegerConversions.toLocalDate(BigInteger.valueOf(-5), converter);
        assertEquals(LocalDate.ofEpochDay(-5), minusFive);
    }
}
