package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toInt_3_STest {

    @Test
    public void testToInt() {
        // Arrange
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        int resultTrue = AtomicBooleanConversions.toInt(trueAb, mockConverter);
        int resultFalse = AtomicBooleanConversions.toInt(falseAb, mockConverter);

        // Assert
        assertEquals("AtomicBoolean true should convert to 1", 1, resultTrue);
        assertEquals("AtomicBoolean false should convert to 0", 0, resultFalse);

        // Verify that the supplied Converter is not used for AtomicBoolean conversion
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
