package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Map;
import java.util.AbstractMap;
import static org.junit.Assert.*;

public class Converter_pair_1_SBTest {

    @Test
    public void testPair() {
        // Arrange
        Class<?> source = String.class;
        Class<?> target = Integer.class;

        // Act
        Map.Entry<Class<?>, Class<?>> entry = Converter.pair(source, target);

        // Assert key and value are exactly the classes we passed
        assertSame("Key should be the source class", source, entry.getKey());
        assertSame("Value should be the target class", target, entry.getValue());

        // Assert the concrete type is SimpleImmutableEntry (immutable)
        assertTrue("Entry should be an instance of SimpleImmutableEntry",
                entry.getClass().getName().contains("SimpleImmutableEntry"));

        // Verify immutability: setValue should throw UnsupportedOperationException
        try {
            entry.setValue(Double.class);
            fail("Expected UnsupportedOperationException when calling setValue on SimpleImmutableEntry");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
