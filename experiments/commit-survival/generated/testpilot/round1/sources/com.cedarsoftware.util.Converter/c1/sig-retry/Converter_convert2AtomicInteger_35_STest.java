package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2AtomicInteger_35_STest {

    @Test
    public void testConvert2AtomicInteger() {
        // 1. Convert from an Integer
        Integer intValue = 42;
        AtomicInteger fromInt = Converter.convert2AtomicInteger(intValue);
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match Integer input", intValue.intValue(), fromInt.get());

        // 2. Convert from a numeric String
        String strValue = "7";
        AtomicInteger fromString = Converter.convert2AtomicInteger(strValue);
        assertNotNull("Conversion from String should not be null", fromString);
        assertEquals("AtomicInteger value should match parsed String input", Integer.parseInt(strValue), fromString.get());

        // 3. Convert from an existing AtomicInteger (value should be preserved)
        AtomicInteger original = new AtomicInteger(99);
        AtomicInteger fromAtomic = Converter.convert2AtomicInteger(original);
        assertNotNull("Conversion from AtomicInteger should not be null", fromAtomic);
        assertEquals("AtomicInteger value should remain unchanged", original.get(), fromAtomic.get());
        // The implementation may return a new instance; ensure the value is correct.
        // If you specifically need the same instance, uncomment the following line:
        // assertSame("Conversion from AtomicInteger should return the same instance", original, fromAtomic);

        // 4. Convert from null (should return null)
        AtomicInteger fromNull = Converter.convert2AtomicInteger(null);
        assertNull("Conversion from null should return null", fromNull);
    }
}
