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

        // 2. Conversion from a String – must use a Converter because the implementation
        //    casts the source to Number when no Converter is supplied.
        Converter stringConverter = Mockito.mock(Converter.class);
        Mockito.when(stringConverter.convert("20", Byte.class)).thenReturn((byte) 20);
        Mockito.when(stringConverter.convert("0", Byte.class)).thenReturn((byte) 0);

        assertEquals((byte) 20, NumberConversions.toByte("20", stringConverter));
        assertEquals((byte) 0, NumberConversions.toByte("0", stringConverter));

        // Verify that the mock was invoked with the expected arguments.
        Mockito.verify(stringConverter).convert("20", Byte.class);
        Mockito.verify(stringConverter).convert("0", Byte.class);

        // 3. When the source object is not a Number or String, the supplied Converter must be used.
        class Foo {}
        Foo foo = new Foo();

        Converter fooConverter = Mockito.mock(Converter.class);
        // The NumberConversions implementation asks the Converter for a Byte (the wrapper type).
        Mockito.when(fooConverter.convert(foo, Byte.class)).thenReturn((byte) 30);

        byte result = NumberConversions.toByte(foo, fooConverter);
        assertEquals((byte) 30, result);

        // Verify that the mock was actually invoked with the expected arguments.
        Mockito.verify(fooConverter).convert(foo, Byte.class);
    }
}
