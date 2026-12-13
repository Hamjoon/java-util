package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_forName_5_SBDUTest {

    @Test
    public void testForName() {
        ClassLoader loader = this.getClass().getClassLoader();

        // 1. Valid class name should return the correct Class object
        Class<?> arrayListClass = ClassUtilities.forName("java.util.ArrayList", loader);
        assertEquals(java.util.ArrayList.class, arrayListClass);

        // 2. Null name should return null
        assertNull(ClassUtilities.forName(null, loader));

        // 3. Empty string name should return null
        assertNull(ClassUtilities.forName("", loader));

        // 4. Non‑existent class name should return null (no exception)
        assertNull(ClassUtilities.forName("com.this.does.not.Exist", loader));
    }
}
