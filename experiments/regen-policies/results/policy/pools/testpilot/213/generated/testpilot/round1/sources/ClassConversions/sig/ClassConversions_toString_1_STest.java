package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ClassConversions#toString(Object, Converter)}.
 */
public class ClassConversions_toString_1_STest {

    @Test
    public void testToString() {
        // --------------------------------------------------------------------
        // 1) Verify that a supplied Converter is used and its result is returned.
        // --------------------------------------------------------------------
        Object sample = new Object();
        @SuppressWarnings("unchecked")
        Converter<Object> mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(sample, String.class)).thenReturn("converted-by-mock");

        String fromConverter = ClassConversions.toString(sample, mockConverter);
        assertEquals("converted-by-mock", fromConverter);
        Mockito.verify(mockConverter).convert(sample, String.class);

        // --------------------------------------------------------------------
        // 2) When no Converter is supplied the method should fall back to the
        //    object's own toString() implementation (or null for a null argument).
        // --------------------------------------------------------------------
        String fallback = ClassConversions.toString(sample, null);
        assertEquals(sample.toString(), fallback);

        // --------------------------------------------------------------------
        // 3) Null source value should result in null, regardless of the converter.
        // --------------------------------------------------------------------
        assertNull(ClassConversions.toString(null, null));
        assertNull(ClassConversions.toString(null, mockConverter));
    }
}
