package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class BigIntegerConversions_toLocalDate_9_STest {

    @Test
    public void testToLocalDate() {
        // -----------------------------------------------------------------
        // 1) When the source object is a BigInteger the conversion should be
        //    performed directly without delegating to the supplied Converter.
        //    The conversion uses the epoch‑day representation (days since 1970‑01‑01).
        // -----------------------------------------------------------------
        Converter unusedConverter = Mockito.mock(Converter.class);

        // epoch day 0  -> 1970‑01‑01
        LocalDate epochDate = BigIntegerConversions.toLocalDate(BigInteger.ZERO, unusedConverter);
        assertEquals(LocalDate.of(1970, 1, 1), epochDate);

        // a known date: 2020‑09‑01
        LocalDate knownDate = LocalDate.of(2020, 9, 1);
        BigInteger daysSinceEpoch = BigInteger.valueOf(knownDate.toEpochDay());
        LocalDate converted = BigIntegerConversions.toLocalDate(daysSinceEpoch, unusedConverter);
        assertEquals(knownDate, converted);

        // Verify that the mock Converter was never invoked for BigInteger inputs.
        Mockito.verifyZeroInteractions(unusedConverter);

        // -----------------------------------------------------------------
        // 2) When the source object is NOT a BigInteger the method should
        //    delegate to the provided Converter and return whatever it
        //    supplies.
        // -----------------------------------------------------------------
        Converter delegatingConverter = Mockito.mock(Converter.class);
        String dateString = "2021-02-03";
        LocalDate expected = LocalDate.of(2021, 2, 3);

        // Stub the converter to return the expected LocalDate for the given string.
        Mockito.when(delegatingConverter.convert(dateString, LocalDate.class)).thenReturn(expected);

        LocalDate result = BigIntegerConversions.toLocalDate(dateString, delegatingConverter);
        assertSame(expected, result); // should be the exact object returned by the mock

        // Verify that the converter was called exactly once with the correct arguments.
        Mockito.verify(delegatingConverter, Mockito.times(1))
               .convert(dateString, LocalDate.class);
        Mockito.verifyNoMoreInteractions(delegatingConverter);
    }
}
