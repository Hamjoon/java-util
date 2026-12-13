package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toFloat(Object, Converter)}.
 */
public class AtomicBooleanConversions_toFloat_5_STest {

    @Test
    public void testToFloat() {
        // 1. Direct conversion of AtomicBoolean values
        AtomicBoolean trueAb = new AtomicBoolean(true);
        Float trueResult = AtomicBooleanConversions.toFloat(trueAb, null);
        assertEquals(Float.valueOf(1.0f), trueResult);

        AtomicBoolean falseAb = new AtomicBoolean(false);
        Float falseResult = AtomicBooleanConversions.toFloat(falseAb, null);
        assertEquals(Float.valueOf(0.0f), falseResult);

        // 2. Delegation to a provided Converter for non‑AtomicBoolean input
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "42.5";
        Mockito.when(mockConverter.convert(source, Float.class)).thenReturn(42.5f);

        Float delegatedResult = AtomicBooleanConversions.toFloat(source, mockConverter);
        assertEquals(Float.valueOf(42.5f), delegatedResult);
        Mockito.verify(mockConverter).convert(source, Float.class);
    }
}
