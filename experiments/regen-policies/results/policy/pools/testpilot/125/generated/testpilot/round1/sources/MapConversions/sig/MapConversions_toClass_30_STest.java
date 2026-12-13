package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import java.util.Collections;
import java.util.Map;
import static org.junit.Assert.*;

public class MapConversions_toClass_30_STest {

    @Test
    public void testToClass() {
        // Direct Class instance should be returned unchanged
        assertEquals(String.class, MapConversions.toClass(String.class, null));

        // CharSequence (String) should be resolved to a Class via ClassUtilities
        assertEquals(Integer.class, MapConversions.toClass("java.lang.Integer", null));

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
