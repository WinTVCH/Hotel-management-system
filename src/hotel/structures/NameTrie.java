package hotel.structures;

import hotel.people.Guest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class NameTrie {
    private final Node root = new Node();

    private static class Node {
        private final Map<Character, Node> children = new TreeMap<>();
        private final List<Guest> guests = new ArrayList<>();
    }

    public void insert(Guest guest){
        final String name = guest.getName().toLowerCase();
        for (String word : name.split("\\s+")){
            insertWord(word, guest);
        }
        insertWord(name, guest);
    }

    private void insertWord(String word, Guest guest){
        Node node = this.root;
        for (char letter : word.toCharArray()){
            Node child = node.children.get(letter);
            if (child == null){
                child = new Node();
                node.children.put(letter, child);
            }
            node = child;
        }
        if (!node.guests.contains(guest)){
            node.guests.add(guest);
        }
    }

    public void remove(Guest guest){
        removeFrom(this.root,guest);
    }

    private void removeFrom(Node node,Guest guest){
        node.guests.remove(guest);
        for (Node child : node.children.values()){
            removeFrom(child,guest);
        }
    }

    public List<Guest> startsWith(String prefix){
        final List<Guest> result = new ArrayList<>();
        Node node = this.root;
        final String normalizedPrefix = prefix.toLowerCase().trim();
        for (char letter : normalizedPrefix.toCharArray()){
            node = node.children.get(letter);
            if (node == null){
                return result;
            }
        }
        collect(node,result);
        return result;
    }

    private void collect(Node node, List<Guest> result){
        for (Guest guest : node.guests){
            if (!result.contains(guest)){
                result.add(guest);
            }
        }
        for (Node child : node.children.values()){
            collect(child,result);
        }
    }

}
