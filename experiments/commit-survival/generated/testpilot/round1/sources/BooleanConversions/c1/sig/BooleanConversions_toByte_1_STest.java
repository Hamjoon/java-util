package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toByte(Object, Converter)}.
 */
public class BooleanConversions_toByte_1_STest {

    @Test
    public void testToByte() {
        // No converter needed for the built‑in cases
        assertEquals(Byte.valueOf((byte)1), BooleanConversions.toByte(Boolean.TRUE, null));
        assertEquals(Byte.valueOf((byte)0), BooleanConversions.toByte(Boolean.FALSE, null));

        // Numbers are converted via their byte value
        assertEquals(Byte.valueOf((byte)123), BooleanConversions.toByte(Integer.valueOf(123), null));
        assertEquals(Byte.valueOf((byte)-12), BooleanConversions.toByte(Long.valueOf(-12L), null));

        // Strings that represent numbers are parsed
        assertEquals(Byte.valueOf((byte)45), BooleanConversions.toByte("45", null));
        // Strings that represent booleans are interpreted
        assertEquals(Byte.valueOf((byte)1), BooleanConversions.toByte("true", null));
        assertEquals(Byte.valueOf((byte)0), BooleanConversions.toByte("false", null));

        // Null input yields null output
        assertNull(BooleanConversions.toByte(null, null));

        // For an unsupported type the supplied Converter should be invoked
        Converter mockConverter = Mockito.mock(Converter.class);
        Object unknown = new Object();
        // Simulate the converter returning a specific Byte value for the unknown object
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(Byte.class)))
               .thenReturn(Byte.valueOf((byte)9));

        Byte result = BooleanConversions.toByte(unknown, mockConverter);
        assertThat(result, is(Byte.valueOf((byte)9)));
        // Verify that the converter was indeed called once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(unknown), Mockito.eq(Byte.class));
    }
}
