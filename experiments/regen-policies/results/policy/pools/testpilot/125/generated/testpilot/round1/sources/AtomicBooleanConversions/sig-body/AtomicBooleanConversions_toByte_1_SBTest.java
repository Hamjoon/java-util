package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toByte_1_SBTest {

    @Test
    public void testToByte() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        // Act
        Byte trueResult = AtomicBooleanConversions.toByte(trueAtomic, converter);
        Byte falseResult = AtomicBooleanConversions.toByte(falseAtomic, converter);

        // Assert
        assertEquals(Byte.valueOf((byte) 1), trueResult);
        assertEquals(Byte.valueOf((byte) 0), falseResult);
    }
}
