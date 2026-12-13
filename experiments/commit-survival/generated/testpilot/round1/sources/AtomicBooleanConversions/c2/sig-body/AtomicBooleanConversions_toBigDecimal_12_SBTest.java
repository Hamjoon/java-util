package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.mockito.Mockito.*;

public class AtomicBooleanConversions_toBigDecimal_12_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange
        Converter mockConverter = mock(Converter.class); // Converter is not used by the method but required by signature

        AtomicBoolean trueFlag = new AtomicBoolean(true);
        AtomicBoolean falseFlag = new AtomicBoolean(false);

        // Act
        BigDecimal resultTrue = AtomicBooleanConversions.toBigDecimal(trueFlag, mockConverter);
        BigDecimal resultFalse = AtomicBooleanConversions.toBigDecimal(falseFlag, mockConverter);

        // Assert
        assertEquals("AtomicBoolean true should convert to BigDecimal.ONE", BigDecimal.ONE, resultTrue);
        assertEquals("AtomicBoolean false should convert to BigDecimal.ZERO", BigDecimal.ZERO, resultFalse);
    }
}
