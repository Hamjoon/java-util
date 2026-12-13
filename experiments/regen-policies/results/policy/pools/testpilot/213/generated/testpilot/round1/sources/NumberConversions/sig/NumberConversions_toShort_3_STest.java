package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toShort(Object, Converter)}.
 */
public class NumberConversions_toShort_3_STest {

    @Test
    public void testToShort() {
        // 1. Direct conversion from primitive wrapper types
        assertEquals((short) 10, NumberConversions.toShort((byte) 10, null));
        assertEquals((short) 20, NumberConversions.toShort((short) 20, null));
        assertEquals((short) 30, NumberConversions.toShort(30, null));          // Integer
        assertEquals((short) 40, NumberConversions.toShort(40L, null));        // Long
        assertEquals((short) 50, NumberConversions.toShort(50.0f, null));      // Float
        assertEquals((short) 60, NumberConversions.toShort(60.0d, null));      // Double

        // 2. Conversion from a numeric String
        assertEquals((short) 123, NumberConversions.toShort("123", null));
        assertEquals((short) -321, NumberConversions.toShort("-321", null));

        // 3. Null input should yield the default short value (0)
        assertEquals((short) 0, NumberConversions.toShort(null, null));

        // 4. When the object cannot be directly converted, the supplied Converter should be used.
        //    Create a dummy object that the NumberConversions logic cannot handle directly.
        Object unknown = new Object();

        // Mock a Converter that will be called with the unknown object and the target type Short.class
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, Short.class)).thenReturn(Short.valueOf((short) 777));

        // Verify that toShort delegates to the mock converter and returns its result.
        short result = NumberConversions.toShort(unknown, mockConverter);
        assertEquals((short) 777, result);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, Short.class);
    }
}
