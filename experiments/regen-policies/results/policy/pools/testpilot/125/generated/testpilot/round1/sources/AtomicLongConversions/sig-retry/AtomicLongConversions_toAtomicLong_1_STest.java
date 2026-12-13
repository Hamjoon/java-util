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

        // 2. Direct Long conversion – no converter needed
        Long longValue = 42L;
        AtomicLong atomicFromLong = AtomicLongConversions.toAtomicLong(longValue, null);
        assertNotNull(atomicFromLong);
        assertEquals(longValue.longValue(), atomicFromLong.get());

        // 3. String conversion (numeric string) – needs a Converter
        String numericString = "12345";

        // Mock a Converter that can turn a numeric String into an AtomicLong
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(numericString, AtomicLong.class))
               .thenAnswer(invocation -> new AtomicLong(Long.parseLong(numericString)));

        // Also keep the behaviour for the custom object (set up later)
        Object customObj = new Object();
        AtomicLong expectedFromConverter = new AtomicLong(999L);
        Mockito.when(mockConverter.convert(customObj, AtomicLong.class))
               .thenReturn(expectedFromConverter);

        AtomicLong atomicFromString = AtomicLongConversions.toAtomicLong(numericString, mockConverter);
        assertNotNull(atomicFromString);
        assertEquals(12345L, atomicFromString.get());

        // 4. Already an AtomicLong – should be returned unchanged (converter not used)
        AtomicLong originalAtomic = new AtomicLong(777L);
        AtomicLong atomicFromAtomic = AtomicLongConversions.toAtomicLong(originalAtomic, null);
        assertSame("When the source is already an AtomicLong the same instance must be returned",
                originalAtomic, atomicFromAtomic);

        // 5. Custom object conversion via supplied Converter
        AtomicLong atomicFromConverter = AtomicLongConversions.toAtomicLong(customObj, mockConverter);
        assertSame("Converter should be used for unknown types", expectedFromConverter, atomicFromConverter);

        // Verify that the mock was called exactly once for each distinct argument
        Mockito.verify(mockConverter, Mockito.times(1)).convert(numericString, AtomicLong.class);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customObj, AtomicLong.class);
    }
}
