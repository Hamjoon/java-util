package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDate;
import java.math.BigInteger;

/**
 * Tests for {@link LocalDateConversions#toBigInteger(Object, Converter)}.
 */
public class LocalDateConversions_toBigInteger_12_STest {

    @Test
    public void testToBigInteger() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from a LocalDate – the method should return the
        //    epoch‑day as a BigInteger.
        // -----------------------------------------------------------------
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        BigInteger epochResult = LocalDateConversions.toBigInteger(epoch, null);
        assertEquals("1970‑01‑01 should map to 0", BigInteger.ZERO, epochResult);

        LocalDate date = LocalDate.of(2000, 1, 1);
        BigInteger expected = BigInteger.valueOf(date.toEpochDay()); // 10957
        BigInteger dateResult = LocalDateConversions.toBigInteger(date, null);
        assertEquals("2000‑01‑01 should map to its epoch‑day", expected, dateResult);

        // -----------------------------------------------------------------
        // 2) Fallback conversion – when the source is not a LocalDate the
        //    method should delegate to the supplied Converter.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "12345";
        BigInteger converted = new BigInteger("12345");

        // Define the mock behaviour: convert(source, BigInteger.class) -> converted
        Mockito.when(mockConverter.convert(source, BigInteger.class)).thenReturn(converted);

        // Invoke the method under test
        BigInteger fallbackResult = LocalDateConversions.toBigInteger(source, mockConverter);

        // Verify the result and that the converter was used exactly once
        assertEquals("Non‑LocalDate values should be delegated to the Converter",
                     converted, fallbackResult);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, BigInteger.class);
    }
}
