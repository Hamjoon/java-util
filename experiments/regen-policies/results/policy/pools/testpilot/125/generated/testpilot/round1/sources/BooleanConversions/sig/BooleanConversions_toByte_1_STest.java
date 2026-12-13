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
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert
        // Boolean true should become 1
        Byte resultTrue = BooleanConversions.toByte(Boolean.TRUE, converter);
        assertEquals(Byte.valueOf((byte) 1), resultTrue);

        // Boolean false should become 0
        Byte resultFalse = BooleanConversions.toByte(Boolean.FALSE, converter);
        assertEquals(Byte.valueOf((byte) 0), resultFalse);

        // Null input should return null (no conversion possible)
        Byte resultNull = BooleanConversions.toByte(null, converter);
        assertNull(resultNull);
    }
}
