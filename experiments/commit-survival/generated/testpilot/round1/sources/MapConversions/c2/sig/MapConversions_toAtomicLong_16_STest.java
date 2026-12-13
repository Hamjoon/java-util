package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class MapConversions_toAtomicLong_16_STest {

    @Test
    public void testToAtomicLong() {
        // 1. null input should return null and never invoke the converter
        Converter mock = Mockito.mock(Converter.class);
        assertNull(MapConversions.toAtomicLong(null, mock));
        Mockito.verifyZeroInteractions(mock);
        Mockito.reset(mock);

        // 2. Input already an AtomicLong should be returned unchanged, no conversion
        AtomicLong existing = new AtomicLong(5L);
        AtomicLong same = MapConversions.toAtomicLong(existing, mock);
        assertSame("Should return the same AtomicLong instance", existing, same);
        Mockito.verifyZeroInteractions(mock);
        Mockito.reset(mock);

        // 3. Numeric input (Long) should be converted to a new AtomicLong with the same value
        AtomicLong fromLong = MapConversions.toAtomicLong(Long.valueOf(10L), mock);
        assertNotNull(fromLong);
        assertEquals(10L, fromLong.get());
        assertNotSame("Should not be the original Long object", Long.valueOf(10L), fromLong);
        Mockito.verifyZeroInteractions(mock);
        Mockito.reset(mock);

        // 4. String numeric input should be parsed and wrapped in an AtomicLong
        AtomicLong fromString = MapConversions.toAtomicLong("20", mock);
        assertNotNull(fromString);
        assertEquals(20L, fromString.get());
        Mockito.verifyZeroInteractions(mock);
        Mockito.reset(mock);

        // 5. Unsupported type should delegate to the provided Converter
        AtomicLong expected = new AtomicLong(99L);
        Mockito.when(mock.convert(Boolean.TRUE, AtomicLong.class)).thenReturn(expected);
        AtomicLong fromConverter = MapConversions.toAtomicLong(Boolean.TRUE, mock);
        assertSame("Converter result should be returned", expected, fromConverter);
        Mockito.verify(mock).convert(Boolean.TRUE, AtomicLong.class);
    }
}
