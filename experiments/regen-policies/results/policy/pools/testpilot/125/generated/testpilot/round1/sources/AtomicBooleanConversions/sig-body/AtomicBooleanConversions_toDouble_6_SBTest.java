package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toDouble_6_SBTest {

    @Test
    public void testToDouble() {
        // Arrange
        AtomicBoolean trueAtomic  = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method but required by signature

        // Act
        Double resultTrue  = AtomicBooleanConversions.toDouble(trueAtomic,  mockConverter);
        Double resultFalse = AtomicBooleanConversions.toDouble(falseAtomic, mockConverter);

        // Assert
        assertEquals(Double.valueOf(1.0), resultTrue);
        assertEquals(Double.valueOf(0.0), resultFalse);
    }
}
