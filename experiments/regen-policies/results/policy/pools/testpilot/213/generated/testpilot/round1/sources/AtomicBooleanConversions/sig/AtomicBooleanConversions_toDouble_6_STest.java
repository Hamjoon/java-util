package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toDouble(Object, Converter)}.
 */
public class AtomicBooleanConversions_toDouble_6_STest {

    @Test
    public void testToDouble() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueFlag = new AtomicBoolean(true);
        AtomicBoolean falseFlag = new AtomicBoolean(false);

        // Act
        Double trueResult = AtomicBooleanConversions.toDouble(trueFlag, mockConverter);
        Double falseResult = AtomicBooleanConversions.toDouble(falseFlag, mockConverter);
        Double nullResult = AtomicBooleanConversions.toDouble(null, mockConverter);

        // Assert
        assertEquals(Double.valueOf(1.0), trueResult);
        assertEquals(Double.valueOf(0.0), falseResult);
        assertNull(nullResult);

        // Verify that the supplied Converter was never used – the conversion is handled directly.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
