package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2AtomicInteger_37_SDTest {

    @Test
    public void testConvert2AtomicInteger() {
        // 1. null should produce a new AtomicInteger with value 0
        AtomicInteger resultNull = Converter.convert2AtomicInteger(null);
        assertNotNull("Result should not be null for null input", resultNull);
        assertEquals("AtomicInteger value for null input should be 0", 0, resultNull.get());

        // 2. Integer input should be converted to the same int value
        Integer intInput = 42;
        AtomicInteger resultInt = Converter.convert2AtomicInteger(intInput);
        assertNotNull(resultInt);
        assertEquals("AtomicInteger value should match Integer input", intInput.intValue(), resultInt.get());

        // 3. Long input should be converted (truncated to int)
        Long longInput = 123L;
        AtomicInteger resultLong = Converter.convert2AtomicInteger(longInput);
        assertNotNull(resultLong);
        assertEquals("AtomicInteger value should match Long input (as int)", longInput.intValue(), resultLong.get());

        // 4. String numeric input should be parsed to int
        String strInput = "77";
        AtomicInteger resultString = Converter.convert2AtomicInteger(strInput);
        assertNotNull(resultString);
        assertEquals("AtomicInteger value should match parsed String input", Integer.parseInt(strInput), resultString.get());

        // 5. Already an AtomicInteger should be returned unchanged (value equality)
        AtomicInteger originalAtomic = new AtomicInteger(99);
        AtomicInteger resultAtomic = Converter.convert2AtomicInteger(originalAtomic);
        assertNotNull(resultAtomic);
        assertEquals("AtomicInteger value should be unchanged when input is already AtomicInteger",
                     originalAtomic.get(), resultAtomic.get());
        // It is acceptable for the method to return the same instance or a new one with the same value.
        // Therefore we only assert value equality, not identity.
    }
}
