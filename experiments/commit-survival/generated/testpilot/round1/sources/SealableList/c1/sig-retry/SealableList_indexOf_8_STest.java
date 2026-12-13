package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_indexOf_8_STest {

    @Test
    public void testIndexOf() {
        // Create a mutable SealableList and populate it with a variety of values
        SealableList<String> list = new SealableList<String>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        list.add(null);      // include a null element
        list.add("beta");    // duplicate element to test first‑match behavior

        // 1. Normal lookup – should return the correct index
        assertEquals(0, list.indexOf("alpha"));
        // 2. Duplicate lookup – should return the index of the first occurrence
        assertEquals(1, list.indexOf("beta"));
        // 3. Null lookup – should correctly locate a null element
        assertEquals(3, list.indexOf(null));
        // 4. Missing element – should return -1
        assertEquals(-1, list.indexOf("delta"));

        // Attempt to seal the list if the implementation provides a seal() method.
        try {
            java.lang.reflect.Method sealMethod = list.getClass().getMethod("seal");
            sealMethod.invoke(list);
        } catch (NoSuchMethodException ignored) {
            // No seal method – continue testing without sealing.
        } catch (Exception e) {
            fail("Unexpected exception while invoking seal(): " + e);
        }

        // 5. After sealing (or without sealing), indexOf must still locate existing elements
        assertEquals(2, list.indexOf("gamma"));
        // 6. After sealing, a non‑existent element must still return -1 and not throw
        assertEquals(-1, list.indexOf("epsilon"));
    }
}
