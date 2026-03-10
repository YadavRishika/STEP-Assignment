import java.util.*;

class TrieNode {
    HashMap<Character, TrieNode> children = new HashMap<>();
    HashMap<String, Integer> queries = new HashMap<>();
}

public class AutocompleteSystem {

    private TrieNode root = new TrieNode();
    private HashMap<String, Integer> frequency = new HashMap<>();

    public void addQuery(String query, int freq) {

        frequency.put(query, frequency.getOrDefault(query, 0) + freq);

        TrieNode node = root;

        for (char c : query.toCharArray()) {

            node.children.putIfAbsent(c, new TrieNode());
            node = node.children.get(c);

            node.queries.put(query, frequency.get(query));
        }
    }

    public List<String> search(String prefix) {

        TrieNode node = root;

        for (char c : prefix.toCharArray()) {

            if (!node.children.containsKey(c)) {
                return new ArrayList<>();
            }

            node = node.children.get(c);
        }

        PriorityQueue<Map.Entry<String, Integer>> pq =
                new PriorityQueue<>((a, b) -> b.getValue() - a.getValue());

        pq.addAll(node.queries.entrySet());

        List<String> result = new ArrayList<>();

        int k = 10;

        while (!pq.isEmpty() && k-- > 0) {
            result.add(pq.poll().getKey());
        }

        return result;
    }

    public void updateFrequency(String query) {
        addQuery(query, 1);
    }

    public static void main(String[] args) {

        AutocompleteSystem system = new AutocompleteSystem();

        system.addQuery("java tutorial", 1234567);
        system.addQuery("javascript", 987654);
        system.addQuery("java download", 456789);
        system.addQuery("java 21 features", 1);

        System.out.println(system.search("jav"));

        system.updateFrequency("java 21 features");
        system.updateFrequency("java 21 features");

        System.out.println(system.search("jav"));
    }
}