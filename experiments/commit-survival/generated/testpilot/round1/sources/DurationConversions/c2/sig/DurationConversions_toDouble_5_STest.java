package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Duration;

import static org.junit.Assert.assertEquals;

public class DurationConversions_toDouble_5_STest {

    @Test
    public void testToDouble() {
        // Create a mock Converter – the current implementation of toDouble does not
        // depend on the Converter for the tested inputs, but the signature requires it.
        Converter converter = Mockito.mock(Converter.class);

        // 1. java.time.Duration instance
        assertEquals(1.5, DurationConversions.toDouble(Duration.ofMillis(1500), converter), 1e-9);

        // 2. String with seconds unit
        assertEquals(2.0, DurationConversions.toDouble("2s", converter), 1e-9);

        // 3. String with milliseconds unit (should be converted to seconds)
        assertEquals(0.005, DurationConversions.toDouble("5ms", converter), 1e-9);

        // 4. Numeric input (Integer)
        assertEquals(3.0, DurationConversions.toDouble(3, converter), 1e-9);

        // 5. Map representation using CompactLinkedMap (value + unit)
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("value", 5);
        map.put("unit", "seconds");
        assertEquals(5.0, DurationConversions.toDouble(map, converter), 1e-9);
    }
}
