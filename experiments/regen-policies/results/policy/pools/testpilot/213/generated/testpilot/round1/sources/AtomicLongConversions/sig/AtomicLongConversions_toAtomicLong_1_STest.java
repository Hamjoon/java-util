package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicLongConversions#toAtomicLong(Object, Converter)}.
 */
public class AtomicLongConversions_toAtomicLong_1_STest {

    @Test
    public void testToAtomicLong() {
        // 1. Null source should return null (no conversion needed)
        assertNull(AtomicLongConversions.toAtomicLong(null, null));

        // 2. Converting a Number (Long) should produce an AtomicLong with the same value
        AtomicLong fromLong = AtomicLongConversions.toAtomicLong(Long.valueOf(42L), null);
        assertNotNull(fromLong);
        assertEquals(42L, fromLong.get());

        // 3. Converting a Number (Integer) should produce an AtomicLong with the same value
        AtomicLong fromInt = AtomicLongConversions.toAtomicLong(Integer.valueOf(7), null);
        assertNotNull(fromInt);
        assertEquals(7L, fromInt.get());

        // 4. Converting a numeric String should parse the value correctly
        AtomicLong fromString = AtomicLongConversions.toAtomicLong("123", null);
        assertNotNull(fromString);
        assertEquals(123L, fromString.get());

        // 5. When the source type is not directly supported, the provided Converter should be invoked.
        //    We mock a Converter that returns a predefined AtomicLong for a specific input.
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicLong expected = new AtomicLong(999L);
        Mockito.when(mockConverter.convert(Mockito.eq("999"), Mockito.eq(AtomicLong.class)))
               .thenReturn(expected);

        AtomicLong fromCustom = AtomicLongConversions.toAtomicLong("999", mockConverter);
        // The method should return exactly the instance supplied by the mock converter.
        assertSame("Converter should supply the AtomicLong instance", expected, fromCustom);
        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert("999", AtomicLong.class);
    }
}
