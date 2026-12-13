package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toByte(Object, Converter)}.
 */
public class AtomicBooleanConversions_toByte_1_SBTest {

    @Test
    public void testToByte() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true value should produce Byte 1
        AtomicBoolean trueFlag = new AtomicBoolean(true);
        Byte resultTrue = AtomicBooleanConversions.toByte(trueFlag, mockConverter);
        assertEquals(Byte.valueOf((byte) 1), resultTrue);

        // Act & Assert – false value should produce Byte 0
        AtomicBoolean falseFlag = new AtomicBoolean(false);
        Byte resultFalse = AtomicBooleanConversions.toByte(falseFlag, mockConverter);
        assertEquals(Byte.valueOf((byte) 0), resultFalse);
    }
}
