package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Year;

import static org.junit.Assert.*;

public class YearConversions_toBigInteger_9_STest {

    @Test
    public void testToBigInteger() {
        // Create a mock Converter – the real implementation is not needed for the happy‑path tests.
        Converter mockConverter = Mockito.mock(Converter.class);
        // By default the mock should return null (the default Mockito behaviour) – we will
        // explicitly stub it only for the unsupported‑type scenario later.

        // 1. Null input should yield null and must not invoke the converter.
        assertNull(YearConversions.toBigInteger(null, mockConverter));
        Mockito.verifyZeroInteractions(mockConverter);

        // 2. java.time.Year should be converted to its numeric value as a BigInteger.
        Year year2023 = Year.of(2023);
        BigInteger expectedYear = BigInteger.valueOf(2023L);
        assertEquals(expectedYear, YearConversions.toBigInteger(year2023, mockConverter));
        // Still no interaction with the converter.
        Mockito.verifyZeroInteractions(mockConverter);

        // 3. A numeric String should be parsed into a BigInteger.
        String numericString = "12345678901234567890";
        BigInteger expectedString = new BigInteger(numericString);
        assertEquals(expectedString, YearConversions.toBigInteger(numericString, mockConverter));
        // Still no interaction with the converter.
        Mockito.verifyZeroInteractions(mockConverter);

        // 4. An unsupported type should be delegated to the supplied Converter.
        // Reset the mock to clear previous interaction history and stub the expected return value.
        Mockito.reset(mockConverter);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(BigInteger.class)))
               .thenReturn(BigInteger.TEN);

        Object unsupported = new Object();
        assertEquals(BigInteger.TEN, YearConversions.toBigInteger(unsupported, mockConverter));

        // Verify that the converter was indeed called once with the unsupported object and the target type.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(unsupported), Mockito.eq(BigInteger.class));
    }
}
