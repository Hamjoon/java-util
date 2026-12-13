package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_pair_1_STest {

    @Test
    public void testPair() {
        // basic usage – source and target are regular reference types
        Map.Entry<Class<?>, Class<?>> entry = Converter.pair(String.class, Integer.class);
        assertNotNull("pair() must not return null", entry);
        assertEquals("Key must be the source class", String.class, entry.getKey());
        assertEquals("Value must be the target class", Integer.class, entry.getValue());

        // primitive source class – ensure it is preserved exactly
        Map.Entry<Class<?>, Class<?>> primitiveEntry = Converter.pair(int.class, Integer.class);
        assertNotNull("pair() must handle primitive source class", primitiveEntry);
        assertEquals("Key must be the primitive source class", int.class, primitiveEntry.getKey());
        assertEquals("Value must be the target class", Integer.class, primitiveEntry.getValue());

        // calling pair() twice with the same arguments should produce distinct objects
        Map.Entry<Class<?>, Class<?>> entryAgain = Converter.pair(String.class, Integer.class);
        assertNotSame("Each call should return a new Entry instance", entry, entryAgain);
        // but they should be equal in terms of key/value content
        assertEquals("Entries with same key/value must be equal", entry, entryAgain);
    }
}
