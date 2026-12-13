package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toByte_2_STest {

    @Test
    public void testToByte() {
        // Create a mock Converter that will be used for non‑standard conversions
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObj = new Object();
        Mockito.when(mockConverter.convert(customObj, Byte.class)).thenReturn((byte) 9);

        // 1. Null input should return Byte zero (as per current implementation)
        assertEquals(Byte.valueOf((byte) 0), StringConversions.toByte(null, mockConverter));

        // 2. Input already a Byte should be returned unchanged (same instance)
        Byte originalByte = (byte) 5;
        assertSame("Byte instance should be returned unchanged", originalByte,
                StringConversions.toByte(originalByte, mockConverter));

        // 3. Numeric conversion: Integer within byte range
        Integer intVal = 123;
        assertEquals(Byte.valueOf((byte) 123), StringConversions.toByte(intVal, mockConverter));

        // 4. String conversion: valid numeric string
        String numericString = "42";
        assertEquals(Byte.valueOf((byte) 42), StringConversions.toByte(numericString, mockConverter));

        // 5. String conversion: invalid numeric string should throw NumberFormatException
        try {
            StringConversions.toByte("notANumber", mockConverter);
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected exception
        }

        // 6. Custom object conversion delegated to the provided Converter
        assertEquals(Byte.valueOf((byte) 9), StringConversions.toByte(customObj, mockConverter));
    }
}
