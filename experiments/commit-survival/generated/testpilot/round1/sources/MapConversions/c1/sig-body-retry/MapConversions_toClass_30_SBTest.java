package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toClass(Object, Converter)}.
 */
public class MapConversions_toClass_30_SBTest {

    /**
     * Simple stub implementation of {@link Converter} that always returns {@link String#class}
     * when asked to convert any value to a {@link Class}.
     */
    private static class StubConverter implements Converter {
        @Override
        @SuppressWarnings("unchecked")
        public <T> T convertValue(Object source, Class<T> targetClass) {
            // The conversion logic of MapConversions expects a Class result.
            // We simply return String.class cast to the requested type.
            return (T) String.class;
        }
    }

    @Test
    public void testToClass() {
        // Arrange: create a stub Converter and a sample map
        Converter stubConverter = new StubConverter();
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("dummyKey", "dummyValue");

        // Act: invoke the method under test
        Class<?> result = MapConversions.toClass(map, stubConverter);

        // Assert: the result should be the class supplied by the stub converter
        assertEquals(String.class, result);
    }
}
