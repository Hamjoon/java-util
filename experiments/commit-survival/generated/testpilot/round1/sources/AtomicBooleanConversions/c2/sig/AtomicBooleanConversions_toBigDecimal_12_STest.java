package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toBigDecimal_12_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);

        // Act
        BigDecimal resultTrue = AtomicBooleanConversions.toBigDecimal(trueAb, mockConverter);
        BigDecimal resultFalse = AtomicBooleanConversions.toBigDecimal(falseAb, mockConverter);
        BigDecimal resultNull = AtomicBooleanConversions.toBigDecimal(null, mockConverter);

        // Assert
        assertEquals("AtomicBoolean true should convert to BigDecimal.ONE", BigDecimal.ONE, resultTrue);
        assertEquals("AtomicBoolean false should convert to BigDecimal.ZERO", BigDecimal.ZERO, resultFalse);
        assertNull("Null input should return null", resultNull);

        // Verify that the converter is not used during the conversion
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
