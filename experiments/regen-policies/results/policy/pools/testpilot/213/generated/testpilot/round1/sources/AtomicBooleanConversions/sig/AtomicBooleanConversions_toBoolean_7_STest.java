package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toBoolean(Object, Converter)}.
 */
public class AtomicBooleanConversions_toBoolean_7_STest {

    @Test
    public void testToBoolean() {
        // 1. Direct conversion from AtomicBoolean
        AtomicBoolean atomicTrue = new AtomicBoolean(true);
        AtomicBoolean atomicFalse = new AtomicBoolean(false);
        assertTrue("AtomicBoolean true should convert to true", AtomicBooleanConversions.toBoolean(atomicTrue, null));
        assertFalse("AtomicBoolean false should convert to false", AtomicBooleanConversions.toBoolean(atomicFalse, null));

        // 2. Direct conversion from Boolean
        assertTrue("Boolean.TRUE should convert to true", AtomicBooleanConversions.toBoolean(Boolean.TRUE, null));
        assertFalse("Boolean.FALSE should convert to false", AtomicBooleanConversions.toBoolean(Boolean.FALSE, null));

        // 3. Null handling – expected to be false (the typical default for boolean conversion)
        assertFalse("null should convert to false", AtomicBooleanConversions.toBoolean(null, null));

        // 4. Fallback conversion using a supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object(); // type not directly handled by the method
        Mockito.when(mockConverter.convert(unknown, Boolean.class)).thenReturn(Boolean.TRUE);

        boolean converted = AtomicBooleanConversions.toBoolean(unknown, mockConverter);
        assertTrue("Fallback conversion should return true as supplied by mock", converted);
        Mockito.verify(mockConverter).convert(unknown, Boolean.class);
    }
}
