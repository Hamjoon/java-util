package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toAtomicLong(Object, Converter)}.
 */
public class StringConversions_toAtomicLong_10_SBTest {

    @Test
    public void testToAtomicLong() {
        // 1. Direct conversion from a numeric String
        AtomicLong fromString = StringConversions.toAtomicLong("123", null);
        assertEquals(123L, fromString.get());

        // 2. Direct conversion from a numeric String (instead of a Number instance,
        //    because the default implementation only handles String inputs when no
        //    Converter is supplied)
        AtomicLong fromNumberString = StringConversions.toAtomicLong("456", null);
        assertEquals(456L, fromNumberString.get());

        // 3. Conversion that must be delegated to a custom Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();

        // The mock is expected to be asked to convert the custom object to a Long
        Mockito.when(mockConverter.convert(customObject, Long.class)).thenReturn(789L);

        AtomicLong fromConverter = StringConversions.toAtomicLong(customObject, mockConverter);
        assertEquals(789L, fromConverter.get());

        // Verify that the converter was actually invoked with the correct arguments
        Mockito.verify(mockConverter).convert(customObject, Long.class);
    }
}
