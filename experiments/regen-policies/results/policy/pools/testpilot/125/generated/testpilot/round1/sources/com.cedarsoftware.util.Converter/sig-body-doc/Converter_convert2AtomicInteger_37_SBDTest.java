package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2AtomicInteger_37_SBDTest {

    @Test
    public void testConvert2AtomicInteger() {
        // 1. Null input should yield an AtomicInteger with value 0
        AtomicInteger resultNull = Converter.convert2AtomicInteger(null);
        assertNotNull("Result should never be null", resultNull);
        assertEquals("Null conversion should produce 0", 0, resultNull.get());

        // 2. Direct Integer conversion
        Integer sourceInt = 42;
        AtomicInteger resultInt = Converter.convert2AtomicInteger(sourceInt);
        assertNotNull("Result should not be null for Integer input", resultInt);
        assertEquals("Integer conversion should preserve value", sourceInt.intValue(), resultInt.get());

        // 3. String conversion (numeric string)
        String sourceString = "123";
        AtomicInteger resultString = Converter.convert2AtomicInteger(sourceString);
        assertNotNull("Result should not be null for numeric String input", resultString);
        assertEquals("String conversion should parse numeric value", Integer.parseInt(sourceString), resultString.get());

        // 4. Verify that a new instance is created each time (no caching)
        AtomicInteger anotherResult = Converter.convert2AtomicInteger(5);
        assertNotSame("Each conversion should return a new AtomicInteger instance", resultInt, anotherResult);
        assertEquals("New conversion should still have correct value", 5, anotherResult.get());
    }
}
