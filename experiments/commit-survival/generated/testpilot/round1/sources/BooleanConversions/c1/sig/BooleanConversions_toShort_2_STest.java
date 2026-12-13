package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toShort(Object, Converter)}.
 */
public class BooleanConversions_toShort_2_STest {

    @Test
    public void testToShort() {
        // direct Boolean handling – true should become 1, false should become 0
        assertEquals((short) 1, BooleanConversions.toShort(Boolean.TRUE, null));
        assertEquals((short) 0, BooleanConversions.toShort(Boolean.FALSE, null));

        // null input – the implementation treats null as false (i.e. 0)
        assertEquals((short) 0, BooleanConversions.toShort(null, null));

        // non‑Boolean input – the method should delegate to the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        // when the converter is asked to convert the Integer 5 to Short, return (short)5
        Mockito.when(mockConverter.convert(Mockito.eq(5), Mockito.eq(Short.class)))
               .thenReturn((short) 5);

        assertEquals((short) 5, BooleanConversions.toShort(5, mockConverter));

        // verify that the converter was actually invoked with the expected arguments
        Mockito.verify(mockConverter).convert(5, Short.class);
    }
}
