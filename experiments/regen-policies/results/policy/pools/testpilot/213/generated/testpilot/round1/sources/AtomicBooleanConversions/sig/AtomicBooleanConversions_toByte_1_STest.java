package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toByte_1_STest {

    @Test
    public void testToByte() {
        // Arrange – a mock Converter (the method should not delegate to it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true AtomicBoolean yields (byte)1
        AtomicBoolean trueAb = new AtomicBoolean(true);
        Byte resultTrue = AtomicBooleanConversions.toByte(trueAb, mockConverter);
        assertEquals(Byte.valueOf((byte) 1), resultTrue);

        // Act & Assert – false AtomicBoolean yields (byte)0
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Byte resultFalse = AtomicBooleanConversions.toByte(falseAb, mockConverter);
        assertEquals(Byte.valueOf((byte) 0), resultFalse);

        // Act & Assert – null input returns null
        assertNull(AtomicBooleanConversions.toByte(null, mockConverter));

        // Act & Assert – Boolean true/false are also handled
        Byte resultBoolTrue = AtomicBooleanConversions.toByte(Boolean.TRUE, mockConverter);
        assertEquals(Byte.valueOf((byte) 1), resultBoolTrue);

        Byte resultBoolFalse = AtomicBooleanConversions.toByte(Boolean.FALSE, mockConverter);
        assertEquals(Byte.valueOf((byte) 0), resultBoolFalse);

        // Verify that the Converter was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
