package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toByte(Object, Converter)}.
 */
public class BooleanConversions_toByte_1_STest {

    @Test
    public void testToByte() {
        // direct Boolean conversion – true should become 1
        Byte fromTrue = BooleanConversions.toByte(Boolean.TRUE, null);
        assertEquals(Byte.valueOf((byte) 1), fromTrue);

        // direct Boolean conversion – false should become 0
        Byte fromFalse = BooleanConversions.toByte(Boolean.FALSE, null);
        assertEquals(Byte.valueOf((byte) 0), fromFalse);

        // null input should return null (no conversion attempted)
        Byte fromNull = BooleanConversions.toByte(null, null);
        assertNull(fromNull);

        // conversion via a supplied Converter – simulate converting a String "yes" to Boolean.TRUE
        Converter mockConverter = Mockito.mock(Converter.class);
        // note: Converter's signature is <T> T convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert("yes", Boolean.class)).thenReturn(Boolean.TRUE);

        Byte fromString = BooleanConversions.toByte("yes", mockConverter);
        assertEquals(Byte.valueOf((byte) 1), fromString);

        // verify that the mock Converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert("yes", Boolean.class);
    }
}
