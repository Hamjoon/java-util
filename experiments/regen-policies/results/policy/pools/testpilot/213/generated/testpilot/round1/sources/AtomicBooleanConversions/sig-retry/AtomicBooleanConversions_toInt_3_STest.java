package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Fixed test for {@link AtomicBooleanConversions#toInt(AtomicBoolean, Converter)}.
 * The original test used the removed Mockito method {@code verifyZeroInteractions},
 * which caused a compilation error. It has been replaced with {@code verifyNoInteractions},
 * and the missing import for {@link Converter} has been added.
 */
public class AtomicBooleanConversions_toInt_3_STest {

    @Test
    public void testToInt() {
        // Arrange – a mock Converter (the method should not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true AtomicBoolean yields 1
        AtomicBoolean trueAb = new AtomicBoolean(true);
        Integer trueResult = AtomicBooleanConversions.toInt(trueAb, mockConverter);
        assertEquals(Integer.valueOf(1), trueResult);

        // Act & Assert – false AtomicBoolean yields 0
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Integer falseResult = AtomicBooleanConversions.toInt(falseAb, mockConverter);
        assertEquals(Integer.valueOf(0), falseResult);

        // Act & Assert – null input yields null
        Integer nullResult = AtomicBooleanConversions.toInt(null, mockConverter);
        assertNull(nullResult);

        // Verify that the Converter was never consulted
        Mockito.verifyNoInteractions(mockConverter);
    }
}
