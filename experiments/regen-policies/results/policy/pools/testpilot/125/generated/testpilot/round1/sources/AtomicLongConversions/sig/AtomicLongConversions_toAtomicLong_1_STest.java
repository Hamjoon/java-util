package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link AtomicLongConversions#toAtomicLong(Object, Converter)}.
 */
public class AtomicLongConversions_toAtomicLong_1_STest {

    @Test
    public void testToAtomicLong() {
        // 1. Null input should return null (no conversion possible)
        assertNull(AtomicLongConversions.toAtomicLong(null, null));

        // 2. Direct Long conversion
        Long longValue = 42L;
        AtomicLong atomicFromLong = AtomicLongConversions.toAtomicLong(longValue, null);
        assertNotNull(atomicFromLong);
        assertEquals(longValue.longValue(), atomicFromLong.get());

        // 3. String conversion (numeric string)
        String numericString = "12345";
        AtomicLong atomicFromString = AtomicLongConversions.toAtomicLong(numericString, null);
        assertNotNull(atomicFromString);
        assertEquals(12345L, atomicFromString.get());

        // 4. Already an AtomicLong – should be returned unchanged
        AtomicLong originalAtomic = new AtomicLong(777L);
        AtomicLong atomicFromAtomic = AtomicLongConversions.toAtomicLong(originalAtomic, null);
        assertSame("When the source is already an AtomicLong the same instance must be returned",
                originalAtomic, atomicFromAtomic);

        // 5. Custom object conversion via supplied Converter
        Object customObj = new Object();
        AtomicLong expectedFromConverter = new AtomicLong(999L);
        // Mock a Converter that returns the expected AtomicLong for our custom object
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObj, AtomicLong.class)).thenReturn(expectedFromConverter);

        AtomicLong atomicFromConverter = AtomicLongConversions.toAtomicLong(customObj, mockConverter);
        assertSame("Converter should be used for unknown types", expectedFromConverter, atomicFromConverter);
        // Verify that the mock was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customObj, AtomicLong.class);
    }
}
