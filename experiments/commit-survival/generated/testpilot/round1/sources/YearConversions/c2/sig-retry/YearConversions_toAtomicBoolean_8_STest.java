package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Year;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toAtomicBoolean(Object, Converter)}.
 */
public class YearConversions_toAtomicBoolean_8_STest {

    @Test
    public void testToAtomicBoolean() {
        // Direct Year values – conversion is based on leap‑year status:
        //   leap year => true, non‑leap year => false
        AtomicBoolean leap = YearConversions.toAtomicBoolean(Year.of(2020), null);
        assertNotNull(leap);
        assertTrue(leap.get());

        AtomicBoolean nonLeap = YearConversions.toAtomicBoolean(Year.of(2021), null);
        assertNotNull(nonLeap);
        assertFalse(nonLeap.get());

        // Null input should return null
        assertNull(YearConversions.toAtomicBoolean(null, null));

        // When the source object is not directly convertible, the supplied Converter must be used.
        Object custom = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate the converter turning the custom object into a leap year (2024)
        Mockito.when(mockConverter.convert(custom, Year.class)).thenReturn(Year.of(2024));

        AtomicBoolean fromCustom = YearConversions.toAtomicBoolean(custom, mockConverter);
        assertNotNull(fromCustom);
        assertTrue(fromCustom.get());

        // Verify that the mock converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(custom, Year.class);
    }
}
