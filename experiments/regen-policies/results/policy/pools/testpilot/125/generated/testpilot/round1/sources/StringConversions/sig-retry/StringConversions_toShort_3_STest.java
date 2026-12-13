package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toShort(Object, Converter)}.
 */
public class StringConversions_toShort_3_STest {

    @Test
    public void testToShort() {
        // 1. null source returns 0 (the method returns a Short with value 0 when source is null)
        assertEquals(Short.valueOf((short) 0), StringConversions.toShort(null, null));

        // 2. Source is already a Short – the same value is returned
        Short srcShort = 12;
        assertEquals(srcShort, StringConversions.toShort(srcShort, null));

        // 3. Numeric source (Integer) is converted via Number#shortValue()
        Integer srcInt = 12345;
        assertEquals(Short.valueOf(srcInt.shortValue()), StringConversions.toShort(srcInt, null));

        // 4. String source is parsed (trims surrounding whitespace)
        assertEquals(Short.valueOf((short) 321), StringConversions.toShort("321", null));
        assertEquals(Short.valueOf((short) -12), StringConversions.toShort("  -12  ", null));

        // 5. When the source type is not directly handled, the supplied Converter is used
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, Short.class)).thenReturn(Short.valueOf((short) 77));

        Short converted = StringConversions.toShort(unknown, mockConverter);
        assertEquals(Short.valueOf((short) 77), converted);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, Short.class);
    }
}
