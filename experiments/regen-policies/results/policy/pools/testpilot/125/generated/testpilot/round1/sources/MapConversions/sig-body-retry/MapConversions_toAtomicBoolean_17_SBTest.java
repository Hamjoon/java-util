package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class MapConversions_toAtomicBoolean_17_SBTest {

    /**
     * Simple {@link Converter} implementation that just returns the supplied value
     * when the target type is assignable from the value's class, otherwise returns null.
     */
    private static class DummyConverter extends Converter {
        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object from, Class<T> toClass) {
            if (from == null) {
                return null;
            }
            if (toClass.isInstance(from)) {
                return (T) from;
            }
            // Very naive conversion for the few cases we test
            if (toClass == Boolean.class && from instanceof String) {
                return (T) Boolean.valueOf((String) from);
            }
            if (toClass == AtomicBoolean.class && from instanceof Boolean) {
                return (T) new AtomicBoolean((Boolean) from);
            }
            if (toClass == AtomicBoolean.class && from instanceof String) {
                return (T) new AtomicBoolean(Boolean.valueOf((String) from));
            }
            return null;
        }
    }

    @Test
    public void testToAtomicBoolean() {
        Converter converter = new DummyConverter();

        // Boolean true → AtomicBoolean true
        AtomicBoolean abTrue = MapConversions.toAtomicBoolean(Boolean.TRUE, converter);
        assertNotNull("Conversion of Boolean.TRUE should not be null", abTrue);
        assertTrue("AtomicBoolean should contain true", abTrue.get());

        // String "false" → AtomicBoolean false
        AtomicBoolean abFalse = MapConversions.toAtomicBoolean("false", converter);
        assertNotNull("Conversion of \"false\" should not be null", abFalse);
        assertFalse("AtomicBoolean should contain false", abFalse.get());

        // Null input → null result
        AtomicBoolean abNull = MapConversions.toAtomicBoolean(null, converter);
        assertNull("Conversion of null should return null", abNull);
    }
}
