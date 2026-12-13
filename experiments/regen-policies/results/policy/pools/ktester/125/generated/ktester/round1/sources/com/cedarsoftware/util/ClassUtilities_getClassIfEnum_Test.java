import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class ClassUtilities_getClassIfEnum_Test {

    // -----------------------------------------------------------------
    static class InnerClass {
    }

    /**
     * Static nested class inside the enum.
     */
    static class InnerStatic {

        /**
         * Non‑static inner class inside the static nested class.
         */
        class InnerNonStatic {
        }

        /**
         * Another static nested class inside the static nested class.
         */
        static class RegularClass {
        }

        /**
         * Deeply nested non‑static inner class.
         */
        class InnerNonStaticDeep {

            class DeepInnerClass {
            }
        }
    }

    /**
     * Non‑static inner class inside the static nested class.
     */
    class InnerNonStatic {
    }

    /**
     * Another static nested class inside the static nested class.
     */
    static class RegularClass {
    }

    /**
     * Deeply nested non‑static inner class.
     */
    class InnerNonStaticDeep {

        class DeepInnerClass {
        }
    }

    class DeepInnerClass {
    }

    /**
     * Non‑static inner class inside the static nested class.
     */
//     class InnerNonStatic {
    }

    /**
     * Another static nested class inside the static nested class.
     */
//     static class RegularClass {
    }

    /**
     * Deeply nested non‑static inner class.
     */
//     class InnerNonStaticDeep {

        class DeepInnerClass {
        }
    }

//     class DeepInnerClass {
    }

//     class DeepInnerClass {
    }

    // -----------------------------------------------------------------
    private static class PlainClass {
    }

    // -----------------------------------------------------------------
    private static class Container {

        enum InnerEnum {

            X, Y
        }
    }

    /**
     * Regular (non‑enum) outer class that contains an inner enum.
     */
    private static class OuterClass {

        enum InnerEnum {

            ONE, TWO
        }
    }

    /**
     * Creates a deep subclass of the synthetic constant‑specific subclass.
     * Because we cannot refer to the synthetic subclass by name, we generate an
     * anonymous subclass at runtime and use its class object for the test.
     */
//     private static Class<?> deepSubclassOfConstant() {
//         // The constant with a body yields a synthetic subclass; we return its class.
//         return BaseEnum.ONE.getClass();
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("getClassIfEnum(null) should return null")
//     void testNullInput() {
//         assertNull(ClassUtilities.getClassIfEnum(null), "When the input class is null the method must return null");
//     }

//     @Test
//     @DisplayName("Direct enum class should be returned unchanged")
//     void testDirectEnum() {
//         Class<?> result = ClassUtilities.getClassIfEnum(SimpleEnum.class);
//         assertEquals(SimpleEnum.class, result, "The enum class itself should be returned");
//     }

//     @Test
//     @DisplayName("Constant‑specific subclass of an enum should resolve to the enum type")
//     void testConstantSpecificSubclass() {
//         // The class of a constant with a body is a synthetic subclass of the enum
//         Class<?> constantClass = EnumWithConstantBody.ONE.getClass();
//         assertNotEquals(com.cedarsoftware.util.EnumWithConstantBody.class, constantClass, "Constant class should be a subclass of the enum");
//         Class<?> result = ClassUtilities.getClassIfEnum(constantClass);
//         assertEquals(com.cedarsoftware.util.EnumWithConstantBody.class, result, "The method must walk the superclass chain and return the enum type");
//     }

//     @Test
//     @DisplayName("Non‑enum class should return null")
//     void testNonEnumClass() {
//         assertNull(ClassUtilities.getClassIfEnum(PlainClass.class), "A class that is not an enum must result in null");
//     }

//     @Test
//     @DisplayName("Member enum should be detected")
//     void testMemberEnum() {
//         Class<?> result = ClassUtilities.getClassIfEnum(Container.InnerEnum.class);
//         assertEquals(Container.InnerEnum.class, result, "The member enum should be returned directly");
//     }

//     @Test
//     @DisplayName("Inner class of an enum should resolve to the enclosing enum")
//     void testInnerClassEnclosedInEnum() {
//         Class<?> result = ClassUtilities.getClassIfEnum(OuterEnum.InnerClass.class);
//         assertEquals(OuterEnum.class, result, "The method must walk the enclosing‑class chain and return the enum");
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("Enum.class should never be returned")
//     void testEnumClassItself() {
//         // Passing Enum.class directly – the method explicitly excludes Enum.class
//         assertNull(ClassUtilities.getClassIfEnum(Enum.class), "Enum.class is not considered a concrete enum type and must yield null");
//     }

//     @Test
//     @DisplayName("Deep subclass of a constant‑specific enum subclass should still resolve to the enum")
//     void testDeepSubclassOfConstantBody() {
//         Class<?> subclass = deepSubclassOfConstant();
//         Class<?> result = ClassUtilities.getClassIfEnum(subclass);
//         assertEquals(com.cedarsoftware.util.BaseEnum.class, result, "Even after multiple levels of subclassing the enum should be discovered");
//     }

//     @Test
//     @DisplayName("Static inner class of an enum should resolve to the enum")
//     void testStaticInnerClassOfEnum() {
//         Class<?> result = ClassUtilities.getClassIfEnum(MyEnum.InnerStatic.class);
//         assertEquals(MyEnum.class, result, "A static inner class whose enclosing class is an enum must return that enum");
//     }

//     @Test
//     @DisplayName("Non‑static inner class of an enum should resolve to the enum")
//     void testNonStaticInnerClassOfEnum() {
//         Class<?> result = ClassUtilities.getClassIfEnum(InnerNonStatic.class);
//         assertEquals(MyEnum.class, result, "A non‑static inner class of an enum must resolve to the enclosing enum");
//     }

//     @Test
//     @DisplayName("Enum nested inside another enum should be identified as its own enum")
//     void testInnerEnumInsideEnum() {
//         Class<?> result = ClassUtilities.getClassIfEnum(InnerEnum.class);
//         assertEquals(InnerEnum.class, result, "The inner enum should be returned directly, not the outer enum");
//     }

//     @Test
//     @DisplayName("Static inner class inside a static inner class of an enum should resolve to the outer enum")
//     void testStaticInnerInsideStaticInnerOfEnum() {
//         Class<?> result = ClassUtilities.getClassIfEnum(RegularClass.class);
//         assertEquals(MyEnum.class, result, "The enclosing enum must be discovered through the enclosing‑class chain");
//     }

//     @Test
//     @DisplayName("Non‑static inner class inside a static inner class of an enum should resolve to the outer enum")
//     void testNonStaticInnerInsideStaticInnerOfEnum() {
//         Class<?> result = ClassUtilities.getClassIfEnum(MyEnum.InnerStatic.InnerNonStatic.class);
//         assertEquals(MyEnum.class, result, "The method must walk multiple enclosing levels to locate the enum");
//     }

//     @Test
//     @DisplayName("Deeply nested non‑static inner class inside a static inner class of an enum should resolve to the outer enum")
//     void testDeepNestedNonStaticInsideStaticInnerOfEnum() {
//         Class<?> result = ClassUtilities.getClassIfEnum(DeepInnerClass.class);
//         assertEquals(MyEnum.class, result, "Even deep nesting must be handled correctly");
//     }

//     @Test
//     @DisplayName("Synthetic subclass created for a constant‑specific enum body should resolve to the enum")
//     void testSyntheticSubclassOfEnumWithConstantBody() {
//         // The constant with a body yields a synthetic subclass (named MyEnumWithBody$1)
//         Class<?> synthetic = MyEnumWithBody.A.getClass();
//         assertFalse(synthetic.isEnum(), "Synthetic class for constant‑specific body is not itself an enum");
//         Class<?> result = ClassUtilities.getClassIfEnum(synthetic);
//         assertEquals(com.cedarsoftware.util.MyEnumWithBody.class, result, "Superclass chain must lead back to the original enum");
//     }

//     @Test
//     @DisplayName("Enum defined as a member of a regular outer class should be returned directly")
//     void testMemberEnumInRegularClass() {
//         Class<?> result = ClassUtilities.getClassIfEnum(OuterClass.InnerEnum.class);
//         assertEquals(OuterClass.InnerEnum.class, result, "Member enum should be detected without needing enclosing‑class traversal");
//     }

//     @Test
//     @DisplayName("Enum class itself (java.lang.Enum) must never be returned")
//     void testJavaLangEnumIsExcluded() {
//         assertNull(ClassUtilities.getClassIfEnum(Enum.class), "java.lang.Enum must be excluded from results");
//     }
}