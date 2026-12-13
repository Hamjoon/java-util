package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_toString_15_SUTest {

    @Test
    public void testToString() throws Exception {
        // --------------------------------------------------------------------
        // Create an instance of ThreadedLRUCacheStrategy using any public
        // constructor that is available.  The strategy class has several
        // overloads (e.g. no‑arg, (int maxSize), (int maxSize, int concurrency)),
        // so we locate the first public constructor and supply dummy int values
        // when required.
        // --------------------------------------------------------------------
        Constructor<?>[] constructors = ThreadedLRUCacheStrategy.class.getConstructors();
        Constructor<?> ctor = null;
        for (Constructor<?> c : constructors) {
            if (c.getParameterCount() == 0) {
                ctor = c;
                break;
            }
        }
        if (ctor == null) {
            // pick the first constructor that takes only int parameters
            for (Constructor<?> c : constructors) {
                Class<?>[] types = c.getParameterTypes();
                boolean allInts = true;
                for (Class<?> t : types) {
                    if (!t.equals(int.class)) {
                        allInts = false;
                        break;
                    }
                }
                if (allInts) {
                    ctor = c;
                    break;
                }
            }
        }
        assertNotNull("Unable to locate a suitable public constructor for ThreadedLRUCacheStrategy", ctor);

        Object[] args = new Object[ctor.getParameterCount()];
        for (int i = 0; i < args.length; i++) {
            args[i] = 1; // dummy positive int values
        }
        @SuppressWarnings("unchecked")
        ThreadedLRUCacheStrategy<?, ?> cache = (ThreadedLRUCacheStrategy<?, ?>) ctor.newInstance(args);

        // --------------------------------------------------------------------
        // Verify the toString contract:
        //   1. It never returns null.
        //   2. It is not an empty string.
        //   3. It contains the simple class name (helps debugging).
        //   4. Multiple invocations return an equal result (idempotent).
        // --------------------------------------------------------------------
        String first = cache.toString();
        assertNotNull("toString() returned null", first);
        assertFalse("toString() returned an empty string", first.trim().isEmpty());
        assertTrue("toString() should contain the class simple name",
                first.contains(ThreadedLRUCacheStrategy.class.getSimpleName()));

        String second = cache.toString();
        assertEquals("toString() should be deterministic and return the same value on repeated calls", first, second);
    }
}
