public class DrugTrieNode {
    DrugTrieNode[] children = new DrugTrieNode[26];
    boolean isEndOfWord;
    String[] drugNames = new String[100];
    int count = 0;
}