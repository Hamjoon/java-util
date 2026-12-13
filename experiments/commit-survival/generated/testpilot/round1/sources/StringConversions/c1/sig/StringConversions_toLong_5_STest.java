package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toLong(Object, Converter)}.
 */
public class StringConversions_toLong_5_STest {

    /** Simple POJO used for custom conversion testing. */
    private static class Foo {
        // no fields needed
    }

    @Test
    public void testToLong() {
        // 1. Direct conversion from a numeric String
        assertEquals(Long.valueOf(123L), StringConversions.toLong("123", null));

        // 2. Direct conversion from a Long instance
        assertEquals(Long.valueOf(456L), StringConversions.toLong(Long.valueOf(456L), null));

        // 3. Direct conversion from an Integer instance
        assertEquals(Long.valueOf(78L), StringConversions.toLong(Integer.valueOf(78), null));

        // 4. Conversion from a java.util.Date (epoch milliseconds)
        Date epoch = new Date(0L);
        assertEquals(Long.valueOf(0L), StringConversions.toLong(epoch, null));

        // 5. Custom conversion via a supplied Converter
        Foo foo = new Foo();
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(foo, Long.class)).thenReturn(Long.valueOf(999L));

        assertEquals(Long.valueOf(999L), StringConversions.toLong(foo, mockConverter));

        // 6. Null handling – a null source should yield null regardless of converter
        assertNull(StringConversions.toLong(null, null));
        assertNull(StringConversions.toLong(null, mockConverter));
    }
}
