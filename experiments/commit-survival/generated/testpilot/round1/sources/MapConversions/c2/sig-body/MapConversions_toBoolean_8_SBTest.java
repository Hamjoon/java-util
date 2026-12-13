package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toBoolean(Object, Converter)}.
 */
public class MapConversions_toBoolean_8_SBTest {

    @Test
    public void testToBoolean() {
        // -----------------------------------------------------------------
        // 1. When the source object is already a Boolean the method should
        //    return it unchanged and must NOT invoke the supplied Converter.
        // -----------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        Boolean sourceBool = Boolean.TRUE;

        Boolean resultBool = MapConversions.toBoolean(sourceBool, converter);
        assertEquals("Boolean source should be returned unchanged", sourceBool, resultBool);
        // No interaction with the converter is expected.
        Mockito.verifyZeroInteractions(converter);

        // -----------------------------------------------------------------
        // 2. When the source object is not a Boolean the method should delegate
        //    to the Converter, passing the original object and Boolean.class.
        //    The value returned by the converter is the method's result.
        // -----------------------------------------------------------------
        String sourceString = "true";
        Mockito.when(converter.convert(sourceString, Boolean.class)).thenReturn(Boolean.TRUE);

        Boolean resultFromString = MapConversions.toBoolean(sourceString, converter);
        assertEquals("Converter result should be returned", Boolean.TRUE, resultFromString);
        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(converter, Mockito.times(1)).convert(sourceString, Boolean.class);

        // -----------------------------------------------------------------
        // 3. Null handling – a null source should result in a null return value
        //    without invoking the converter.
        // -----------------------------------------------------------------
        Mockito.reset(converter); // clear previous interactions
        Boolean nullResult = MapConversions.toBoolean(null, converter);
        assertNull("Null source should produce null result", nullResult);
        Mockito.verifyZeroInteractions(converter);
    }
}
