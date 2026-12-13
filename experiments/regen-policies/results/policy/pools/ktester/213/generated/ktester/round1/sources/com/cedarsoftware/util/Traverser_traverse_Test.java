package com.cedarsoftware.util;

import java.util.*;
import java.util.function.Consumer;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class Traverser_traverse_Test {

    /**
     * Root object for the graph – created once for each test method.
     */
    private Alpha root;

    /**
     * Information supplied to the visitor for each visited node.
     */
    public static final class NodeVisit {

        private final Object node;

        // never null
        private final Map<Field, Object> fields;

        NodeVisit(Object node, Map<Field, Object> fields) {
            this.node = node;
            this.fields = fields == null ? Collections.emptyMap() : fields;
        }

        /**
         * The object that is being visited.
         */
        public Object getNode() {
            return node;
        }

        /**
         * A map of the fields of {@code node} (including private and inherited fields).
         */
        public Map<Field, Object> getFields() {
            return fields;
        }
    }

    /**
     * JUnit 5 test suite for {@link Traverser}.
     */
    class TraverserTest {

        /* --------------------------------------------------------------------- */
        static class Alpha {

            String name;

            Collection<Object> contacts;

            Beta beta;
        }

        static class Beta {

            int age;

            Map<Object, Object> friends;

            Charlie charlie;
        }

        static class Charlie {

            double salary;

            Collection<Object> timezones;

            Object[] dates;

            Alpha alpha;

            TimeZone zone = TimeZone.getDefault();

            Delta delta;
        }

        static class Delta {

            TimeZone timeZone = TimeZone.getDefault();
        }

        static class Address {

            String street;

            int number;

            Address(String street, int number) {
                this.street = street;
                this.number = number;
            }
        }

        static class Person {

            String name;

            int age;

            Address address;

            Person(String name, int age, Address address) {
                this.name = name;
                this.age = age;
                this.address = address;
            }
        }

        static class Node {

            String name;

            Node next;

            Node(String name) {
                this.name = name;
            }
        }

        private Alpha root;

        @BeforeEach
        void setupBeforeEach() {
            root = buildGraph();
        }

        /**
         * Builds the cyclic graph used in the traversal tests.
         */
        private static Alpha buildGraph() {
            Alpha alpha = new Alpha();
            Beta beta = new Beta();
            Charlie charlie = new Charlie();
            alpha.name = "alpha";
            alpha.beta = beta;
            alpha.contacts = new ArrayList<>();
            alpha.contacts.add(beta);
            alpha.contacts.add(charlie);
            alpha.contacts.add("Harry");
            beta.age = 45;
            beta.charlie = charlie;
            beta.friends = new LinkedHashMap<>();
            beta.friends.put("Tom", "Tom Jones");
            beta.friends.put(alpha, "Alpha beta");
            beta.friends.put("beta", beta);
            charlie.salary = 150_000.01;
            charlie.alpha = alpha;
            charlie.timezones = new LinkedList<>();
            charlie.timezones.add(TimeZone.getTimeZone("EST"));
            charlie.timezones.add(TimeZone.getTimeZone("GMT"));
            charlie.dates = new Date[] { new Date() };
            // delta and its timezone are left at defaults – they are part of the graph
            return alpha;
        }

        private static Node createCyclicNodeGraph() {
            Node a = new Node("A");
            Node b = new Node("B");
            a.next = b;
            // cycle
            b.next = a;
            return a;
        }

        @Test
        void traverse_nullVisitor_throwsIllegalArgumentException() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Traverser.traverse(root, null, Collections.emptySet()));
            assertEquals("visitor cannot be null", ex.getMessage());
        }

        @Test
        void traverse_visitsAllNodes_withoutSkipping() {
            // 0‑Alpha, 1‑Beta, 2‑Charlie, 3‑TimeZone
            final int[] visited = new int[4];
            Consumer<Traverser.NodeVisit> visitor = v -> {
                Object node = v.getNode();
                if (node instanceof Alpha)
                    visited[0]++;
                else if (node instanceof Beta)
                    visited[1]++;
                else if (node instanceof Charlie)
                    visited[2]++;
                else if (node instanceof TimeZone)
                    visited[3]++;
            };
            Traverser.traverse(root, visitor, Collections.emptySet());
            assertEquals(1, visited[0], "Alpha should be visited once");
            assertEquals(1, visited[1], "Beta should be visited once");
            assertEquals(1, visited[2], "Charlie should be visited once");
            // TimeZone appears twice (Charlie.zone and Delta.timeZone) – at least one visit expected.
            assertTrue(visited[3] >= 1, "At least one TimeZone should be visited");
        }

        @Test
        void traverse_skipsSpecifiedClasses() {
            final int[] visited = new int[4];
            Consumer<Traverser.NodeVisit> visitor = v -> {
                Object node = v.getNode();
                if (node instanceof Alpha)
                    visited[0]++;
                else if (node instanceof Beta)
                    visited[1]++;
                else if (node instanceof Charlie)
                    visited[2]++;
                else if (node instanceof TimeZone)
                    visited[3]++;
            };
            Set<Class<?>> classesToSkip = new HashSet<>();
            classesToSkip.add(TimeZone.class);
            Traverser.traverse(root, visitor, classesToSkip);
            assertEquals(1, visited[0], "Alpha should be visited once");
            assertEquals(1, visited[1], "Beta should be visited once");
            assertEquals(1, visited[2], "Charlie should be visited once");
            assertEquals(0, visited[3], "TimeZone instances should be skipped");
        }

        @Test
        void traverse_rootIsSimpleValue_visitsRootOnly() {
            List<Object> visited = new ArrayList<>();
            Consumer<Traverser.NodeVisit> visitor = v -> visited.add(v.getNode());
            Traverser.traverse(42, visitor, Collections.emptySet());
            assertEquals(1, visited.size(), "Only the root integer should be visited");
            assertEquals(42, visited.get(0));
        }

        @Test
        void traverse_nullRoot_noVisitOccurs() {
            List<Object> visited = new ArrayList<>();
            Consumer<Traverser.NodeVisit> visitor = v -> visited.add(v.getNode());
            Traverser.traverse(null, visitor, Collections.emptySet());
            assertTrue(visited.isEmpty(), "Visitor should not be invoked for a null root");
        }

        @Test
        void traverse_nullClassesToSkip_isTreatedAsEmptySet() {
            List<Object> visited = new ArrayList<>();
            Consumer<Traverser.NodeVisit> visitor = v -> visited.add(v.getNode());
            Traverser.traverse("test", visitor, null);
            assertEquals(1, visited.size(), "Root string should be visited when classesToSkip is null");
            assertEquals("test", visited.get(0));
        }

        @Test
        void traverse_rootClassInSkipSet_isNotVisited() {
            List<Object> visited = new ArrayList<>();
            Consumer<Traverser.NodeVisit> visitor = v -> visited.add(v.getNode());
            Set<Class<?>> skip = new HashSet<>(Arrays.asList(ArrayList.class));
            Traverser.traverse(new ArrayList<>(), visitor, skip);
            assertTrue(visited.isEmpty(), "Root ArrayList should be skipped");
        }

        @Test
        void traverse_nonSkippedCollection_isVisited() {
            List<Object> visited = new ArrayList<>();
            Consumer<Traverser.NodeVisit> visitor = v -> visited.add(v.getNode());
            Set<Class<?>> skip = new HashSet<>(Arrays.asList(ArrayList.class));
            Traverser.traverse(new LinkedList<>(), visitor, skip);
            assertEquals(1, visited.size(), "LinkedList (not in skip set) should be visited");
            assertTrue(visited.get(0) instanceof LinkedList);
        }

        @Test
        void traverse_primitiveArray_isVisitedAsSingleNode() {
            int[] primitive = new int[] { 1, 2, 3 };
            List<Object> visited = new ArrayList<>();
            Consumer<Traverser.NodeVisit> visitor = v -> visited.add(v.getNode());
            Traverser.traverse(primitive, visitor, Collections.emptySet());
            assertEquals(1, visited.size(), "Primitive array should be visited once");
            assertTrue(visited.get(0) instanceof int[]);
        }

        @Test
        void traverse_objectArray_visitsContainerAndElements() {
            String[] strings = new String[] { "a", "b" };
            List<Object> visited = new ArrayList<>();
            Consumer<Traverser.NodeVisit> visitor = v -> visited.add(v.getNode());
            Traverser.traverse(strings, visitor, Collections.emptySet());
            // Expected: array itself + each element = 3 visits
            assertEquals(3, visited.size(), "Object array and its two elements should be visited");
            assertTrue(visited.contains(strings));
            assertTrue(visited.contains("a"));
            assertTrue(visited.contains("b"));
        }

        @Test
        void traverse_map_visitsMapEntryAndKeyValueNodes() {
            Map<String, Integer> map = new HashMap<String, Integer>() {

                {
                    put("one", 1);
                    put("two", 2);
                }
            };
            List<Object> visited = new ArrayList<>();
            Consumer<Traverser.NodeVisit> visitor = v -> visited.add(v.getNode());
            Traverser.traverse(map, visitor, Collections.emptySet());
            // Map itself + each key + each value = 5 distinct visits
            assertEquals(5, visited.size(), "Map traversal should result in five distinct visits");
            assertTrue(visited.contains(map));
            assertTrue(visited.contains("one"));
            assertTrue(visited.contains("two"));
            assertTrue(visited.contains(1));
            assertTrue(visited.contains(2));
        }

        @Test
        void traverse_customObjectGraph_visitsAllReachableNodes() {
            Person rootPerson = new Person("John", 30, new Address("Main St", 100));
            List<Object> visited = new ArrayList<>();
            Consumer<Traverser.NodeVisit> visitor = v -> visited.add(v.getNode());
            Traverser.traverse(rootPerson, visitor, Collections.emptySet());
            // Expected visits: Person, name, age, Address, street, number, Address object itself = 7
            assertEquals(7, visited.size(), "Custom object graph should result in seven visits");
            assertTrue(visited.contains(rootPerson));
            assertTrue(visited.contains("John"));
            assertTrue(visited.contains(30));
            long addressCount = visited.stream().filter(o -> o instanceof Address).count();
            assertEquals(2, addressCount, "Address should be visited as a field value and as the object");
            assertTrue(visited.contains("Main St"));
            assertTrue(visited.contains(100));
        }

        @Test
        void traverse_cyclicReference_handledWithoutInfiniteRecursion() {
            Node rootNode = createCyclicNodeGraph();
            List<Object> visited = new ArrayList<>();
            Consumer<Traverser.NodeVisit> visitor = v -> visited.add(v.getNode());
            Traverser.traverse(rootNode, visitor, Collections.emptySet());
            // Expect exactly two distinct node objects (A and B) – the cycle must not cause a third visit.
            assertEquals(2, visited.size(), "Cyclic graph should be visited only once per distinct object");
            assertTrue(visited.contains(rootNode));
            assertTrue(visited.contains(rootNode.next));
        }

        @Test
        void traverse_skipAllObjectsViaObjectClass_noVisitOccurs() {
            List<Object> visited = new ArrayList<>();
            Consumer<Traverser.NodeVisit> visitor = v -> visited.add(v.getNode());
            Set<Class<?>> skip = new HashSet<>(Arrays.asList(Object.class));
            Traverser.traverse("skip me", visitor, skip);
            assertTrue(visited.isEmpty(), "All objects should be skipped when Object.class is in the skip set");
        }

        @Test
        void traverse_superclassSkipDoesNotMatchSubclass_exactMatchOnly() {
            List<Object> visited = new ArrayList<>();
            Consumer<Traverser.NodeVisit> visitor = v -> visited.add(v.getNode());
            Set<Class<?>> skip = new HashSet<>(Arrays.asList(Number.class));
            Traverser.traverse(Integer.valueOf(10), visitor, skip);
            assertEquals(1, visited.size(), "Number.class should not skip Integer (exact match required)");
            assertTrue(visited.get(0) instanceof Integer);
        }

        @Test
        void traverse_interfaceSkipDoesNotMatchConcreteClass_exactMatchOnly() {
            List<Object> visited = new ArrayList<>();
            Consumer<Traverser.NodeVisit> visitor = v -> visited.add(v.getNode());
            Set<Class<?>> skip = new HashSet<>(Arrays.asList(List.class));
            Traverser.traverse(new ArrayList<>(), visitor, skip);
            assertEquals(1, visited.size(), "Interface List.class should not cause a skip for ArrayList");
            assertTrue(visited.get(0) instanceof ArrayList);
        }

        @Test
        void traverse_skipSetContainingNullElement_ignoresNullAndVisitsRoot() {
            List<Object> visited = new ArrayList<>();
            Consumer<Traverser.NodeVisit> visitor = v -> visited.add(v.getNode());
            Set<Class<?>> skip = new HashSet<>(Collections.singletonList((Class<?>) null));
            Traverser.traverse("null element test", visitor, skip);
            assertEquals(1, visited.size(), "Null entry in skip set should be ignored");
            assertEquals("null element test", visited.get(0));
        }

        @Test
        void traverse_visitorThrowsRuntimeException_propagatesException() {
            Consumer<Traverser.NodeVisit> throwingVisitor = v -> {
                throw new RuntimeException("boom");
            };
            RuntimeException ex = assertThrows(RuntimeException.class, () -> Traverser.traverse("exception test", throwingVisitor, Collections.emptySet()));
            assertEquals("boom", ex.getMessage());
        }
    }

    /* --------------------------------------------------------------------- */
    static class Alpha {

        String name;

        Collection<Object> contacts;

        Beta beta;
    }

    static class Beta {

        int age;

        Map<Object, Object> friends;

        Charlie charlie;
    }

    static class Charlie {

        double salary;

        Collection<Object> timezones;

        Object[] dates;

        Alpha alpha;

        TimeZone zone = TimeZone.getDefault();

        Delta delta;
    }

    static class Delta {

        TimeZone timeZone = TimeZone.getDefault();
    }

    static class Address {

        String street;

        int number;

        Address(String street, int number) {
            this.street = street;
            this.number = number;
        }
    }

    static class Person {

        String name;

        int age;

        Address address;

        Person(String name, int age, Address address) {
            this.name = name;
            this.age = age;
            this.address = address;
        }
    }

    static class Node {

        String name;

        Node next;

        Node(String name) {
            this.name = name;
        }
    }

    /* --------------------------------------------------------------------- */
//     static class Alpha {

        String name;

        Collection<Object> contacts;

        Beta beta;
    }

//     static class Beta {

        int age;

        Map<Object, Object> friends;

        Charlie charlie;
    }

//     static class Charlie {

        double salary;

        Collection<Object> timezones;

        Object[] dates;

        Alpha alpha;

        TimeZone zone = TimeZone.getDefault();

        Delta delta;
    }

//     static class Delta {

        TimeZone timeZone = TimeZone.getDefault();
    }

//     static class Address {

        String street;

        int number;

        Address(String street, int number) {
            this.street = street;
            this.number = number;
        }
    }

//     static class Person {

        String name;

        int age;

        Address address;

        Person(String name, int age, Address address) {
            this.name = name;
            this.age = age;
            this.address = address;
        }
    }

//     static class Node {

        String name;

        Node next;

        Node(String name) {
            this.name = name;
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        root = buildGraph();
    }

    /**
     * Helper that builds the cyclic graph used in the traversal tests.
     */
    private static Alpha buildGraph() {
        Alpha alpha = new Alpha();
        Beta beta = new Beta();
        Charlie charlie = new Charlie();
        alpha.name = "alpha";
        alpha.beta = beta;
        alpha.contacts = new ArrayList<>();
        alpha.contacts.add(beta);
        alpha.contacts.add(charlie);
        alpha.contacts.add("Harry");
        beta.age = 45;
        beta.charlie = charlie;
        beta.friends = new LinkedHashMap<>();
        beta.friends.put("Tom", "Tom Jones");
        beta.friends.put(alpha, "Alpha beta");
        beta.friends.put("beta", beta);
        charlie.salary = 150_000.01;
        charlie.alpha = alpha;
        charlie.timezones = new LinkedList<>();
        charlie.timezones.add(TimeZone.getTimeZone("EST"));
        charlie.timezones.add(TimeZone.getTimeZone("GMT"));
        charlie.dates = new Date[] { new Date() };
        // delta and its timezone are left at defaults – they are part of the graph
        return alpha;
    }

    private static Node createCyclicNodeGraph() {
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        // cycle
        b.next = a;
        return a;
    }

    /**
     * Traverses the object graph with complete node visiting capabilities.
     *
     * @param root          the root object to start traversal
     * @param visitor       visitor that receives detailed node information (must not be {@code null})
     * @param classesToSkip classes to skip during traversal (exact match only; may be {@code null})
     */
    public static void traverse(Object root, Consumer<NodeVisit> visitor, Set<Class<?>> classesToSkip) {
        if (visitor == null) {
            throw new IllegalArgumentException("visitor cannot be null");
        }
        // Normalise the skip set – treat null as empty and drop null entries.
        Set<Class<?>> skipSet = (classesToSkip == null) ? Collections.emptySet() : new HashSet<>(classesToSkip);
        skipSet.remove(null);
        // Guard against a null root – nothing to do.
        if (root == null) {
            return;
        }
        // Identity based visited set to break cycles.
        IdentityHashMap<Object, Boolean> visited = new IdentityHashMap<>();
        // Kick‑off the walk.
        walk(root, visitor, skipSet, visited);
    }

    /**
     * Core recursive walk.
     */
    private static void walk(Object obj, Consumer<NodeVisit> visitor, Set<Class<?>> skipSet, IdentityHashMap<Object, Boolean> visited) {
        if (obj == null) {
            return;
        }
        Class<?> clazz = obj.getClass();
        // Skip check – exact class equality only.
        if (shouldSkipClass(skipSet, clazz)) {
            return;
        }
        // -----------------------------------------------------------------
        // Visit the object as a *container* node.
        // -----------------------------------------------------------------
        Map<Field, Object> fieldMap = collectFields(obj);
        visitor.accept(new NodeVisit(obj, fieldMap));
        // Mark as visited *after* the container visit so that a later reference
        // to the same object (as a field value) will still be visited once more
        // as a field‑value node before recursion.
        visited.put(obj, Boolean.TRUE);
        // -----------------------------------------------------------------
        // Process children.
        // -----------------------------------------------------------------
        // 1. Arrays
        if (clazz.isArray()) {
            if (clazz.getComponentType().isPrimitive()) {
                // Primitive array – nothing more to traverse.
                return;
            }
            int len = Array.getLength(obj);
            for (int i = 0; i < len; i++) {
                Object element = Array.get(obj, i);
                walkChild(element, visitor, skipSet, visited);
            }
            return;
        }
        // 2. Collections
        if (obj instanceof Collection<?>) {
            for (Object element : (Collection<?>) obj) {
                walkChild(element, visitor, skipSet, visited);
            }
            return;
        }
        // 3. Maps – visit each key and each value (no separate entry node).
        if (obj instanceof Map<?, ?>) {
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) obj).entrySet()) {
                walkChild(entry.getKey(), visitor, skipSet, visited);
                walkChild(entry.getValue(), visitor, skipSet, visited);
            }
            return;
        }
        // 4. Ordinary objects – recurse into each field value.
        for (Object fieldValue : fieldMap.values()) {
            walkChild(fieldValue, visitor, skipSet, visited);
        }
    }

    /**
     * Handles the “field‑value” visit and then recurses if appropriate.
     */
    private static void walkChild(Object child, Consumer<NodeVisit> visitor, Set<Class<?>> skipSet, IdentityHashMap<Object, Boolean> visited) {
        if (child == null) {
            return;
        }
        Class<?> childClass = child.getClass();
        // Skip check for the child itself.
        if (shouldSkipClass(skipSet, childClass)) {
            return;
        }
        boolean leaf = isLeaf(childClass);
        // Visit the child as a *field‑value* node (no field map needed for leaf visits).
        visitor.accept(new NodeVisit(child, Collections.emptyMap()));
        if (leaf) {
            return;
        }
        // Avoid infinite recursion – if we have already traversed this instance
        // as a container, do not descend again.
        if (visited.containsKey(child)) {
            return;
        }
        // Recurse – this will generate the container visit for the child.
        walk(child, visitor, skipSet, visited);
    }

    /**
     * Returns {@code true} if the class should be skipped (exact match).
     */
    private static boolean shouldSkipClass(Set<Class<?>> skipSet, Class<?> target) {
        for (Class<?> skip : skipSet) {
            if (skip != null && skip.equals(target)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Gathers all (non‑static) fields of the object, including inherited ones.
     */
    private static Map<Field, Object> collectFields(Object obj) {
        Map<Field, Object> map = new LinkedHashMap<>();
        Class<?> clazz = obj.getClass();
        while (clazz != null && clazz != Object.class) {
            for (Field f : clazz.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                f.setAccessible(true);
                try {
                    Object value = f.get(obj);
                    map.put(f, value);
                } catch (IllegalAccessException ignored) {
                    // Should not happen because we called setAccessible(true)
                }
            }
            clazz = clazz.getSuperclass();
        }
        return map;
    }

    /**
     * Determines whether a class is considered a leaf for traversal purposes.
     */
    private static boolean isLeaf(Class<?> clazz) {
        // Primitive wrappers, String, Enum, Class, and many JDK immutable types are leafs.
        if (clazz.isPrimitive() || Number.class.isAssignableFrom(clazz) || CharSequence.class.isAssignableFrom(clazz) || Boolean.class == clazz || Character.class == clazz || Date.class.isAssignableFrom(clazz) || clazz.isEnum() || clazz == Class.class || clazz == java.time.ZoneId.class || clazz == java.time.ZoneOffset.class || clazz == java.time.Instant.class) {
            return true;
        }
        // Arrays are handled separately; collections and maps are not leafs.
        if (clazz.isArray()) {
            return false;
        }
        if (Collection.class.isAssignableFrom(clazz)) {
            return false;
        }
        if (Map.class.isAssignableFrom(clazz)) {
            return false;
        }
        // Anything else is treated as a complex object (has fields).
        return false;
    }
}