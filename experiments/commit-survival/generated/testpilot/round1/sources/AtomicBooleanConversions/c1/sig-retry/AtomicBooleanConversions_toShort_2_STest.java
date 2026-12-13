package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toShort_2_STest {

    @Test
    public void testToShort() {
        // Mock Converter – used only for the non‑AtomicBoolean delegation case
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should be delegated to the supplied Converter and return null
        Mockito.when(mockConverter.convert(null, Short.class)).thenReturn(null);
        assertNull(AtomicBooleanConversions.toShort(null, mockConverter));
        Mockito.verify(mockConverter).convert(null, Short.class);
        Mockito.reset(mockConverter); // reset for the next verification

        // 2. AtomicBoolean true → Short 1
        AtomicBoolean trueAb = new AtomicBoolean(true);
        Short trueResult = AtomicBooleanConversions.toShort(trueAb, mockConverter);
        assertEquals(Short.valueOf((short) 1), trueResult);

        // 3. AtomicBoolean false → Short 0
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Short falseResult = AtomicBooleanConversions.toShort(falseAb, mockConverter);
        assertEquals(Short.valueOf((short) 0), falseResult);

        // 4. Non‑AtomicBoolean value should be delegated to the supplied Converter
        Boolean bool = Boolean.TRUE;
        Mockito.when(mockConverter.convert(bool, Short.class)).thenReturn((short) 7);
        Short delegatedResult = AtomicBooleanConversions.toShort(bool, mockConverter);
        assertEquals(Short.valueOf((short) 7), delegatedResult);
        Mockito.verify(mockConverter).convert(bool, Short.class);
    }
}
