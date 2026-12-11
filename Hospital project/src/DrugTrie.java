import java.util.Arrays;

public class DrugTrie {
    private static DrugTrieNode root;

    public DrugTrie() {
        root = new DrugTrieNode();
    }

    public static void insert(String drugName) {
        DrugTrieNode current = root;
        for (char c : drugName.toLowerCase().toCharArray()) {
            int index = c - 'a';
            if (current.children[index] == null) {
                current.children[index] = new DrugTrieNode();
            }
            current = current.children[index];
        }
        current.isEndOfWord = true;
        current.drugNames[current.count++] = drugName;
    }

    public static String[] search(String prefix) {
        DrugTrieNode current = root;
        for (char c : prefix.toLowerCase().toCharArray()) {
            int index = c - 'a';
            if (current.children[index] == null) {
                return new String[0];
            }
            current = current.children[index];
        }
        return collectAllDrugNames(current);
    }

    private static String[] collectAllDrugNames(DrugTrieNode node) {
        String[] result = new String[100];
        int count = 0;
        for (int i = 0; i < node.count; i++) {
            result[count++] = node.drugNames[i];
        }
        for (int i = 0; i < 26; i++) {
            if (node.children[i] != null) {
                String[] childResults = collectAllDrugNames(node.children[i]);
                for (String childName : childResults) {
                    if (childName != null) {
                        result[count++] = childName;
                    }
                }
            }
        }
        return Arrays.copyOf(result, count);
    }
}