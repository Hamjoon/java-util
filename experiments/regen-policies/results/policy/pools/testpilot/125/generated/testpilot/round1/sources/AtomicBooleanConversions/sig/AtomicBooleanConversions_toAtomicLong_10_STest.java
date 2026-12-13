package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toAtomicLong_10_STest {

    @Test
    public void testToAtomicLong() {
        // Boolean true should become 1
        AtomicLong fromTrue = AtomicBooleanConversions.toAtomicLong(Boolean.TRUE, null);
        assertNotNull("Conversion of Boolean.TRUE returned null", fromTrue);
        assertEquals("Boolean.TRUE should convert to 1", 1L, fromTrue.get());

        // Boolean false should become 0
        AtomicLong fromFalse = AtomicBooleanConversions.toAtomicLong(Boolean.FALSE, null);
        assertNotNull("Conversion of Boolean.FALSE returned null", fromFalse);
        assertEquals("Boolean.FALSE should convert to 0", 0L, fromFalse.get());

        // Number (Integer) should keep its numeric value
        AtomicLong fromInt = AtomicBooleanConversions.toAtomicLong(Integer.valueOf(7), null);
        assertNotNull("Conversion of Integer returned null", fromInt);
        assertEquals("Integer 7 should convert to 7", 7L, fromInt.get());

        // String containing a number should be parsed
        AtomicLong fromString = AtomicBooleanConversions.toAtomicLong("123", null);
        assertNotNull("Conversion of numeric String returned null", fromString);
        assertEquals("String \"123\" should convert to 123", 123L, fromString.get());

        // Custom object should be delegated to the supplied Converter
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong expected = new AtomicLong(99L);
        Mockito.when(mockConverter.convert(custom, AtomicLong.class)).thenReturn(expected);

        AtomicLong fromCustom = AtomicBooleanConversions.toAtomicLong(custom, mockConverter);
        assertSame("Custom conversion should return the instance supplied by the Converter",
                   expected, fromCustom);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(custom, AtomicLong.class);
    }
}
