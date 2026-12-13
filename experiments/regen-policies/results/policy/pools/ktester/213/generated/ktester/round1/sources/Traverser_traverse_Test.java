package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Consumer;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Traverser_traverse_Test {

    /**
     * Root object for the graph – created once for each test method.
     */
    private Alpha root;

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

    /**
     * Simple POJOs used for the custom object graph test.
     */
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

    /**
     * Helper class for cyclic reference test.
     */
    static class Node {

        String name;

        Node next;

        Node(String name) {
            this.name = name;
        }
    }

    @BeforeEach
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

    @Test
    void traverse_nullVisitor_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> Traverser.traverse(root, null, Collections.emptySet()));
        assertEquals("visitor cannot be null", ex.getMessage());
    }

    @Test
    void traverse_visitsAllNodes_withoutSkipping() {
        // Counters for each type we care about.
        // 0‑Alpha, 1‑Beta, 2‑Charlie, 3‑TimeZone
        final int[] visited = new int[4];
        Consumer<Traverser.NodeVisit> visitor = visit -> {
            Object node = visit.getNode();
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
        // Each of the three custom objects should be visited exactly once.
        assertEquals(1, visited[0], "Alpha should be visited once");
        assertEquals(1, visited[1], "Beta should be visited once");
        assertEquals(1, visited[2], "Charlie should be visited once");
        // TimeZone appears twice (one in Charlie.zone, one in Delta.timeZone) – at least one visit is expected.
        assertTrue(visited[3] >= 1, "At least one TimeZone should be visited");
    }

    @Test
    void traverse_skipsSpecifiedClasses() {
        // same ordering as previous test
        final int[] visited = new int[4];
        Consumer<Traverser.NodeVisit> visitor = visit -> {
            Object node = visit.getNode();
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
        // we want to ignore all TimeZone instances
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
        // Expect no exception and no visitation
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
        // According to the specification: map, each entry, each key, each value = 5 nodes
        // (2 entries + 2 keys + 2 values would be 7, but the API treats the entry as the node
        // that already includes its key/value, so we expect 5 distinct NodeVisit objects.)
        assertEquals(5, visited.size(), "Map traversal should result in five distinct visits");
        assertTrue(visited.contains(map), "Map itself should be visited");
        // Verify that both keys and both values appear somewhere in the visited list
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
        // The Address instance appears twice in the list (as a field value and as the object itself)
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
