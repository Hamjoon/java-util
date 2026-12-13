package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toBoolean(Object, Converter)}.
 */
public class StringConversions_toBoolean_11_STest {

    @Test
    public void testToBoolean() {
        // 1. Null input should return null
        assertNull(StringConversions.toBoolean(null, null));

        // 2. Direct Boolean values are returned unchanged
        assertTrue(StringConversions.toBoolean(Boolean.TRUE, null));
        assertFalse(StringConversions.toBoolean(Boolean.FALSE, null));

        // 3. Numeric values: zero → false, non‑zero → true
        assertFalse(StringConversions.toBoolean(Integer.valueOf(0), null));
        assertTrue(StringConversions.toBoolean(Integer.valueOf(42), null));
        assertFalse(StringConversions.toBoolean(Long.valueOf(0L), null));
        assertTrue(StringConversions.toBoolean(Long.valueOf(-7L), null));
        assertFalse(StringConversions.toBoolean(Double.valueOf(0.0), null));
        assertTrue(StringConversions.toBoolean(Double.valueOf(0.0001), null));

        // 4. String values – common true representations
        assertTrue(StringConversions.toBoolean("true", null));
        assertTrue(StringConversions.toBoolean("TRUE", null));
        assertTrue(StringConversions.toBoolean("yes", null));
        assertTrue(StringConversions.toBoolean("YES", null));
        assertTrue(StringConversions.toBoolean("1", null));
        assertTrue(StringConversions.toBoolean("on", null));
        assertTrue(StringConversions.toBoolean("ON", null));

        // 5. String values – common false representations
        assertFalse(StringConversions.toBoolean("false", null));
        assertFalse(StringConversions.toBoolean("FALSE", null));
        assertFalse(StringConversions.toBoolean("no", null));
        assertFalse(StringConversions.toBoolean("NO", null));
        assertFalse(StringConversions.toBoolean("0", null));
        assertFalse(StringConversions.toBoolean("off", null));
        assertFalse(StringConversions.toBoolean("OFF", null));

        // 6. Unrecognised String should be delegated to the Converter (if supplied)
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Define behaviour: when asked to convert to Boolean, return Boolean.TRUE
        Mockito.when(mockConverter.convert(Boolean.class, unknown)).thenReturn(Boolean.TRUE);
        assertTrue(StringConversions.toBoolean(unknown, mockConverter));

        // 7. If the Converter returns null, the method should propagate null
        Object another = new Object();
        Converter nullReturningConverter = Mockito.mock(Converter.class);
        Mockito.when(nullReturningConverter.convert(Boolean.class, another)).thenReturn(null);
        assertNull(StringConversions.toBoolean(another, nullReturningConverter));

        // 8. Verify that the converter is only called for types it cannot handle directly
        // (e.g., a custom type). For a String that is already handled, the converter should not be invoked.
        Converter spyConverter = Mockito.spy(new Converter() {
            @Override
            public <T> T convert(Class<T> type, Object from) {
                return null; // never called for Strings we handle
            }
        });
        assertTrue(StringConversions.toBoolean("yes", spyConverter));
        Mockito.verify(spyConverter, Mockito.never()).convert(Boolean.class, "yes");
    }
}
