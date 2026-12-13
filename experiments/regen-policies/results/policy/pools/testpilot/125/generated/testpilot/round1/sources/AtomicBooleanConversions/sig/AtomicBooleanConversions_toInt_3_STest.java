package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toInt_3_STest {

    @Test
    public void testToInt() {
        // Direct conversion from AtomicBoolean
        assertEquals(Integer.valueOf(1),
                AtomicBooleanConversions.toInt(new AtomicBoolean(true), null));
        assertEquals(Integer.valueOf(0),
                AtomicBooleanConversions.toInt(new AtomicBoolean(false), null));

        // Null source should yield null
        assertNull(AtomicBooleanConversions.toInt(null, null));

        // Non‑AtomicBoolean source should be delegated to the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Boolean.TRUE, Integer.class)).thenReturn(42);

        Integer delegatedResult = AtomicBooleanConversions.toInt(Boolean.TRUE, mockConverter);
        assertEquals(Integer.valueOf(42), delegatedResult);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(Boolean.TRUE, Integer.class);
    }
}
