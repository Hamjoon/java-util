package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_compute_20_SBTest {

    @Test
    public void testCompute() throws Exception {
        // --------------------------------------------------------------------
        // Create a concrete instance of the abstract class using an anonymous
        // subclass that simply delegates to a ConcurrentHashMap.
        // --------------------------------------------------------------------
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {
            {
                // The protected field 'internalMap' is declared in the abstract class.
                // Initialise it with a fresh ConcurrentHashMap.
                try {
                    Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
                    f.setAccessible(true);
                    f.set(this, new ConcurrentHashMap<>());
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException(e);
                }
            }
        };

        // --------------------------------------------------------------------
        // 1. Compute on a missing key – the remapping function should receive
        //    the un‑masked key and a null old value, and the returned value must
        //    be stored and returned.
        // --------------------------------------------------------------------
        Integer result1 = map.compute("alpha", (k, v) -> {
            assertEquals("alpha", k);
            assertNull(v);
            return 42;
        });
        assertEquals(Integer.valueOf(42), result1);
        assertEquals(Integer.valueOf(42), map.get("alpha"));

        // --------------------------------------------------------------------
        // 2. Compute on an existing key – the remapping function receives the
        //    current value. Returning null must remove the entry.
        // --------------------------------------------------------------------
        Integer result2 = map.compute("alpha", (k, v) -> {
            assertEquals("alpha", k);
            assertEquals(Integer.valueOf(42), v);
            return null;               // signal removal
        });
        assertNull(result2);
        assertNull(map.get("alpha"));

        // --------------------------------------------------------------------
        // 3. Compute with a null key – the implementation masks null keys
        //    internally, but the BiFunction must see a null key and a null old
        //    value. The new value must be stored and retrievable via get(null).
        // --------------------------------------------------------------------
        Integer result3 = map.compute(null, (k, v) -> {
            assertNull(k);
            assertNull(v);
            return 7;
        });
        assertEquals(Integer.valueOf(7), result3);
        assertEquals(Integer.valueOf(7), map.get(null));

        // --------------------------------------------------------------------
        // 4. Verify that the internal map does not contain a literal null key.
        //    (The null key is masked by the implementation.) This checks that
        //    the masking logic is actually exercised.
        // --------------------------------------------------------------------
        Field internalField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> internal = (Map<Object, Object>) internalField.get(map);
        assertFalse("Internal map must not contain a raw null key", internal.containsKey(null));
        // The internal map must contain exactly one entry – the masked null key.
        assertEquals(1, internal.size());
    }
}
