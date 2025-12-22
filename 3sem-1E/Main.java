import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) throws IOException {
        String text = sc.next();
        int n = sc.nextInt();
        Trie trie = new Trie();
        String currentPattern;
        for (int i = 0; i < n; i++) {
            currentPattern = sc.next();
            trie.addString(currentPattern);
        }
        trie.build();

        List<List<Integer>> pos = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            pos.add(new ArrayList<>());
        }

        List<Match> occurrencies = trie.search(text);

        for (Match m : occurrencies) {
            int id = m.patternId();
            int patternLength = trie.patternLength(id);
            int start0 = m.endIndex() - patternLength + 1;
            int start1 = start0 + 1;
            if (start1 >= 1) {
                pos.get(id).add(start1);
            }
        }

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < n; i++) {
            out.append(pos.get(i).size());
            for (int p : pos.get(i)) out.append(' ').append(p);
            out.append('\n');
        }
        System.out.print(out.toString());
    }
}

class Vertex {
    Vertex[] to = new Vertex[26];
    Vertex link;
    List<Integer> out = new ArrayList<>();
}

record Match(int patternId, int endIndex) {
}

class Trie {
    static final int ALPHABET = 26;

    Vertex root;
    List<Vertex> trie;
    List<Integer> patLen = new ArrayList<>();

    Trie() {
        root = new Vertex();
        trie = new ArrayList<>();
        trie.add(root);
    }

    int addString(String string) {
        Vertex current = root;
        for (int i = 0; i < string.length(); i++) {
            int cIndex = getCharIndex(string.charAt(i));
            if (current.to[cIndex] == null) {
                current.to[cIndex] = new Vertex();
            }
            current = current.to[cIndex];
        }
        int id = patLen.size();
        current.out.add(id);
        patLen.add(string.length());
        return id;
    }

    public void build() {
        ArrayDeque<Vertex> q = new ArrayDeque<>();

        root.link = root;
        for (int c = 0; c < ALPHABET; c++) {
            if (root.to[c] == null) {
                root.to[c] = root;
            } else {
                root.to[c].link = root;
                q.add(root.to[c]);
            }
        }

        while (!q.isEmpty()) {
            Vertex v = q.removeFirst();
            for (int c = 0; c < ALPHABET; c++) {
                Vertex u = v.to[c];
                if (u != null && u != root) {
                    u.link = v.link.to[c];
                    u.out.addAll(u.link.out);
                    q.add(u);
                } else {
                    v.to[c] = v.link.to[c];
                }
            }
        }
    }

    public List<Match> search(String text) {
        List<Match> res = new ArrayList<>();
        Vertex v = root;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            int cIndex = getCharIndex(ch);
            v = v.to[cIndex];
            for (int id : v.out) {
                res.add(new Match(id, i));
            }
        }
        return res;
    }

    public int patternLength(int id) {
        return patLen.get(id);
    }

    static int getCharIndex(char c) {
        int index = c - 'a';
        return index;
    }
}