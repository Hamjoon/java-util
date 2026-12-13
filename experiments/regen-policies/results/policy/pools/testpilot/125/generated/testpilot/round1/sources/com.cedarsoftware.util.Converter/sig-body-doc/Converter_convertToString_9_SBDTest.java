package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToString_9_SBDTest {

    // Simple POJO used for a custom‑toString test
    static class MyObj {
        @Override
        public String toString() {
            return "myobj";
        }
    }

    @Test
    public void testConvertToString() {
        // 1. Null input should return null
        assertNull("convertToString(null) must return null", Converter.convertToString(null));

        // 2. Primitive wrapper conversion – should use the object's toString()
        assertEquals("123", Converter.convertToString(Integer.valueOf(123)));
        assertEquals("true", Converter.convertToString(Boolean.TRUE));

        // 3. An object that overrides toString() – the overridden value should be returned
        MyObj obj = new MyObj();
        assertEquals("myobj", Converter.convertToString(obj));

        // 4. Register a custom conversion for a user‑defined class and verify it is used
        class Dummy {
            final int value;
            Dummy(int v) { this.value = v; }
        }

        // Register a custom converter that turns Dummy into a specific String
        Convert.register(Dummy.class, String.class,
                (from, options) -> "Dummy:" + ((Dummy) from).value);

        try {
            Dummy dummy = new Dummy(42);
            assertEquals("Dummy:42", Converter.convertToString(dummy));
        } finally {
            // Clean up registration to avoid side‑effects on other tests
            Convert.unregister(Dummy.class, String.class);
        }
    }
}
