package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toByte(Object, Converter)}.
 */
public class BooleanConversions_toByte_1_STest {

    @Test
    public void testToByte() {
        // Arrange – create a mock Converter that will be used by BooleanConversions
        Converter mockConverter = Mockito.mock(Converter.class);

        // Stub the conversion to Boolean for the various inputs we will test
        Mockito.when(mockConverter.convert(Mockito.eq(true), Mockito.eq(Boolean.class))).thenReturn(true);
        Mockito.when(mockConverter.convert(Mockito.eq(false), Mockito.eq(Boolean.class))).thenReturn(false);
        Mockito.when(mockConverter.convert(Mockito.eq("true"), Mockito.eq(Boolean.class))).thenReturn(true);
        Mockito.when(mockConverter.convert(Mockito.isNull(), Mockito.eq(Boolean.class))).thenReturn(null);

        // Act & Assert – true Boolean should become (byte)1
        Byte fromTrue = BooleanConversions.toByte(true, mockConverter);
        assertEquals(Byte.valueOf((byte) 1), fromTrue);

        // false Boolean should become (byte)0
        Byte fromFalse = BooleanConversions.toByte(false, mockConverter);
        assertEquals(Byte.valueOf((byte) 0), fromFalse);

        // String "true" (converted to Boolean true) should become (byte)1
        Byte fromString = BooleanConversions.toByte("true", mockConverter);
        assertEquals(Byte.valueOf((byte) 1), fromString);

        // Null input should result in null (no conversion performed)
        Byte fromNull = BooleanConversions.toByte(null, mockConverter);
        assertNull(fromNull);
    }
}
