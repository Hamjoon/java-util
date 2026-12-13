package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests for the protected {@code computeKeyHashCode(Object)} method of {@link CompactMap}.
 * The method is accessed via reflection because it is not public.
 *
 * The implementation of {@code computeKeyHashCode} treats {@link Integer} keys specially:
 * it returns the raw {@code int} value of the key (i.e., {@code ((Integer)key).intValue()})
 * without applying the positive‑mask. All other key types have their {@code hashCode()}
 * masked with {@code 0x7fffffff} to guarantee a non‑negative result.
 */
public class CompactMap_computeKeyHashCode_18_STest {

    @Test
    public void testComputeKeyHashCode() throws Exception {
        // Create a CompactMap instance (the generic types are irrelevant for this test)
        CompactMap<Object, Object> map = new CompactMap<>();

        // Obtain the protected method via reflection and make it accessible
        Method computeKeyHashCode = CompactMap.class.getDeclaredMethod("computeKeyHashCode", Object.class);
        computeKeyHashCode.setAccessible(true);

        // Helper lambda to invoke the method and cast the result to int
        java.util.function.Function<Object, Integer> hashFn = key -> {
            try {
                return (Integer) computeKeyHashCode.invoke(map, key);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // 1. Null key should yield 0
        assertEquals("Null key should produce hash 0", 0, (int) hashFn.apply(null));

        // 2. Positive integer key – hash should be the integer value itself
        Integer posInt = 12345;
        assertEquals("Positive integer hash mismatch",
                posInt.intValue(),
                (int) hashFn.apply(posInt));

        // 3. Negative integer key – hash should be the raw integer value (no masking)
        Integer negInt = -98765;
        assertEquals("Negative integer hash should be the raw value",
                negInt.intValue(),
                (int) hashFn.apply(negInt));

        // 4. String key – hash should be the string's hashCode masked to positive
        String str = "CompactMapTest";
        assertEquals("String hash mismatch",
                str.hashCode() & 0x7fffffff,
                (int) hashFn.apply(str));

        // 5. Custom object with overridden hashCode (negative value) – should be masked
        class BadHash {
            @Override
            public int hashCode() {
                return -42;
            }
        }
        BadHash bad = new BadHash();
        assertEquals("Custom object negative hash should be masked",
                (-42) & 0x7fffffff,
                (int) hashFn.apply(bad));

        // 6. Custom object with overridden hashCode (positive value) – should be masked (high bits cleared)
        class GoodHash {
            @Override
            public int hashCode() {
                return 0x12345678;
            }
        }
        GoodHash good = new GoodHash();
        assertEquals("Custom object positive hash should be masked to positive",
                0x12345678 & 0x7fffffff,
                (int) hashFn.apply(good));
    }
}
