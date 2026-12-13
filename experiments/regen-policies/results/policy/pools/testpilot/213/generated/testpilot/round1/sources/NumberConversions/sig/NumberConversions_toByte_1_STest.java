package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toByte(Object, Converter)}.
 */
public class NumberConversions_toByte_1_STest {

    @Test
    public void testToByte() {
        // 1. Direct conversion from a Number – no Converter needed.
        assertEquals((byte) 10, NumberConversions.toByte(Integer.valueOf(10), null));
        assertEquals((byte) -5, NumberConversions.toByte(Long.valueOf(-5L), null));

        // 2. Conversion from a String – still no Converter needed.
        assertEquals((byte) 20, NumberConversions.toByte("20", null));
        assertEquals((byte) 0, NumberConversions.toByte("0", null));

        // 3. When the source object is not a Number or String, the supplied Converter must be used.
        class Foo {}
        Foo foo = new Foo();

        Converter mockConverter = Mockito.mock(Converter.class);
        // The NumberConversions implementation asks the Converter for a Byte (the wrapper type).
        Mockito.when(mockConverter.convert(foo, Byte.class)).thenReturn((byte) 30);

        byte result = NumberConversions.toByte(foo, mockConverter);
        assertEquals((byte) 30, result);

        // Verify that the mock was actually invoked with the expected arguments.
        Mockito.verify(mockConverter).convert(foo, Byte.class);
    }
}
