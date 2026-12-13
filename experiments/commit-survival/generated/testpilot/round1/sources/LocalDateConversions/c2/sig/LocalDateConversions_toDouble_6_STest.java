package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalDate;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateConversions#toDouble(Object, Converter)}.
 */
public class LocalDateConversions_toDouble_6_STest {

    @Test
    public void testToDouble() {
        // a mock Converter – the implementation of toDouble does not depend on it for the tested inputs
        Converter converter = Mockito.mock(Converter.class);

        // 1. LocalDate representing the epoch (1970‑01‑01) should convert to 0.0
        LocalDate epoch = LocalDate.of(1970, 1, 1);
        double epochResult = LocalDateConversions.toDouble(epoch, converter);
        assertEquals("Epoch LocalDate should convert to 0.0", 0.0, epochResult, 0.0);

        // 2. An arbitrary LocalDate should convert to its epoch‑day value as a double
        LocalDate arbitrary = LocalDate.of(2000, 2, 29);
        double expectedEpochDay = arbitrary.toEpochDay(); // long → double
        double arbitraryResult = LocalDateConversions.toDouble(arbitrary, converter);
        assertEquals("LocalDate should convert to its epoch‑day as double",
                expectedEpochDay, arbitraryResult, 0.0);

        // 3. A Number should be converted to its double value unchanged
        Integer intNumber = 42;
        double intResult = LocalDateConversions.toDouble(intNumber, converter);
        assertEquals("Integer should convert to its double value", 42.0, intResult, 0.0);

        // 4. A numeric String should be parsed to a double
        String numericString = "123.45";
        double stringResult = LocalDateConversions.toDouble(numericString, converter);
        assertEquals("Numeric String should parse to double", 123.45, stringResult, 0.000001);
    }
}
