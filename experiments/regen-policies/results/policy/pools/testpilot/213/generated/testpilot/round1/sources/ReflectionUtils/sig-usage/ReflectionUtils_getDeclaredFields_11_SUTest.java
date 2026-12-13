package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Predicate;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_getDeclaredFields_11_SUTest {

    // Simple hierarchy to exercise declared‑field logic
    public static class TestClass {
        public int publicField;
        private String privateField;
        protected double protectedField;
        static int staticField;
        final long finalField = 0L;
    }

    public static class SubClass extends TestClass {
        private boolean subField;
    }

    @Test
    public void testGetDeclaredFields() {
        // 1️⃣  Verify that the method returns *all* declared fields when the predicate always matches
        Predicate<Field> anyField = f -> true;
        List<Field> allTestClassFields = ReflectionUtils.getDeclaredFields(TestClass.class, anyField);
        Field[] expectedAll = TestClass.class.getDeclaredFields();
        assertEquals("Number of fields returned should equal declared fields", expectedAll.length, allTestClassFields.size());
        assertThat("Returned fields should be exactly the declared ones (any order)",
                allTestClassFields, containsInAnyOrder((Object[]) expectedAll));

        // 2️⃣  Verify that a filtering predicate works (e.g., only int‑typed fields)
        Predicate<Field> intFields = f -> f.getType() == int.class;
        List<Field> intOnly = ReflectionUtils.getDeclaredFields(TestClass.class, intFields);
        // In TestClass we have two int fields: publicField and staticField
        assertEquals("Should find exactly two int fields", 2, intOnly.size());
        assertTrue("All returned fields must be of type int",
                intOnly.stream().allMatch(f -> f.getType() == int.class));

        // 3️⃣  Verify that inherited fields are *not* included for a subclass
        List<Field> subClassFields = ReflectionUtils.getDeclaredFields(SubClass.class, anyField);
        Field[] expectedSub = SubClass.class.getDeclaredFields(); // only subField
        assertEquals("SubClass should expose only its own declared fields", expectedSub.length, subClassFields.size());
        assertThat("SubClass fields should not contain inherited ones",
                subClassFields, containsInAnyOrder((Object[]) expectedSub));
    }
}
