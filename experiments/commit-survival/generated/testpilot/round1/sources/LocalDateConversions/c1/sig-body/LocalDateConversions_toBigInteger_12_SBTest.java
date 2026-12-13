package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.Date;
import org.mockito.Mockito;

public class LocalDateConversions_toBigInteger_12_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter (not used by the current implementation but required by the signature)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – conversion from a LocalDate (1970‑01‑02) should yield 86 400 000 milliseconds = 86400000
        LocalDate localDate = LocalDate.of(1970, 1, 2);
        BigInteger fromLocalDate = LocalDateConversions.toBigInteger(localDate, converter);
        assertEquals(BigInteger.valueOf(86_400_000L), fromLocalDate);

        // Act & Assert – conversion from a java.util.Date representing the epoch (0 ms) should yield 0
        Date epochDate = new Date(0L);
        BigInteger fromDate = LocalDateConversions.toBigInteger(epochDate, converter);
        assertEquals(BigInteger.ZERO, fromDate);
    }
}
