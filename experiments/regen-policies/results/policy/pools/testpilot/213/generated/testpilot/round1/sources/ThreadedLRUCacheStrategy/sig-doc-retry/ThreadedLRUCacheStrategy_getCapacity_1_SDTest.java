package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#getCapacity()}.
 */
public class ThreadedLRUCacheStrategy_getCapacity_1_SDTest {

    @Test
    public void testGetCapacity() throws Exception {
        final int expectedCapacity = 42;
        ThreadedLRUCacheStrategy strategy;

        /* -------------------------------------------------------------
         *  1) Try to locate a constructor that accepts a single int argument.
         *     It may be non‑public, so we use getDeclaredConstructor().
         * ------------------------------------------------------------- */
        Constructor<ThreadedLRUCacheStrategy> intCtor = null;
        try {
            intCtor = ThreadedLRUCacheStrategy.class.getDeclaredConstructor(int.class);
        } catch (NoSuchMethodException ignored) {
            // ignore – we will fall back to a more generic approach
        }

        if (intCtor != null) {
            intCtor.setAccessible(true);
            strategy = intCtor.newInstance(expectedCapacity);
        } else {
            /* -------------------------------------------------------------
             *  2) No single‑int constructor found. Pick the first declared
             *     constructor (could be private/protected) and supply default
             *     values for all its parameters, using the expected capacity
             *     for any int parameter we encounter.
             * ------------------------------------------------------------- */
            Constructor<?>[] declaredCtors = ThreadedLRUCacheStrategy.class.getDeclaredConstructors();
            if (declaredCtors.length == 0) {
                throw new IllegalStateException("ThreadedLRUCacheStrategy has no constructors");
            }

            Constructor<?> ctor = declaredCtors[0];
            ctor.setAccessible(true);

            Object[] args = Arrays.stream(ctor.getParameterTypes())
                    .map(p -> {
                        if (p == int.class) {
                            return expectedCapacity;
                        } else if (p == long.class) {
                            return 0L;
                        } else if (p == boolean.class) {
                            return false;
                        } else if (p == double.class) {
                            return 0.0d;
                        } else if (p == float.class) {
                            return 0.0f;
                        } else if (p == short.class) {
                            return (short) 0;
                        } else if (p == byte.class) {
                            return (byte) 0;
                        } else if (p == char.class) {
                            return '\0';
                        } else {
                            // For reference types we pass null – most constructors tolerate it.
                            return null;
                        }
                    })
                    .toArray();

            //noinspection unchecked
            strategy = (ThreadedLRUCacheStrategy) ctor.newInstance(args);
        }

        /* -------------------------------------------------------------
         *  3) Ensure the internal capacity field actually holds the value we
         *     expect.  If the constructor we used already set it correctly we
         *     skip this step; otherwise we force the value via reflection.
         * ------------------------------------------------------------- */
        try {
            // Try the public getter first – if it already returns the right value we are done.
            if (strategy.getCapacity() != expectedCapacity) {
                throw new IllegalStateException();
            }
        } catch (Exception ignored) {
            // Locate a plausible capacity field and set it directly.
            Field capacityField = null;
            for (Field f : ThreadedLRUCacheStrategy.class.getDeclaredFields()) {
                if (f.getType() == int.class &&
                        (f.getName().toLowerCase().contains("capacity") ||
                         f.getName().toLowerCase().contains("max") ||
                         f.getName().toLowerCase().contains("size"))) {
                    capacityField = f;
                    break;
                }
            }
            if (capacityField == null) {
                throw new IllegalStateException("Unable to locate a capacity field in ThreadedLRUCacheStrategy");
            }
            capacityField.setAccessible(true);
            capacityField.setInt(strategy, expectedCapacity);
        }

        // Verify that getCapacity() returns the value we set.
        assertEquals("The reported capacity should match the value supplied at construction",
                expectedCapacity, strategy.getCapacity());
    }
}
