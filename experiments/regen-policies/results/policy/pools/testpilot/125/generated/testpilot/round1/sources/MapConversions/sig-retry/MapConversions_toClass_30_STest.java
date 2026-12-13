package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toClass_30_STest {

    @Test
    public void testToClass() {
        // Direct Class instance should be returned unchanged when wrapped in a map
        Map<String, Object> directClassMap = new CompactMap<>();
        directClassMap.put("class", String.class);
        assertEquals(String.class, MapConversions.toClass(directClassMap, null));

        // A String containing a fully‑qualified class name should be resolved via ClassUtilities
        Map<String, Object> stringClassMap = new CompactMap<>();
        stringClassMap.put("class", "java.lang.Integer");
        assertEquals(Integer.class, MapConversions.toClass(stringClassMap, null));

        // Map containing a "class" entry (as a String) should be resolved recursively
        Map<String, Object> mapWithStringClass = Collections.singletonMap("class", "java.lang.Double");
        assertEquals(Double.class, MapConversions.toClass(mapWithStringClass, null));

        // Map containing a "class" entry (as a Class) should be returned directly
        Map<String, Object> mapWithClassObject = new CompactMap<>();
        mapWithClassObject.put("class", Float.class);
        assertEquals(Float.class, MapConversions.toClass(mapWithClassObject, null));

        // Null input should yield null
        assertNull(MapConversions.toClass(null, null));
    }
}
