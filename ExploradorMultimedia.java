import java.util.*;

// --------------------- Clase Canción ---------------------
class Song {
    String title;
    String artist;
    String genre;
    int year;

    public Song(String title, String artist, String genre, int year) {
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.year = year;
    }

    @Override
    public String toString() {
        return title + " - " + artist + " (" + genre + ", " + year + ")";
    }
}

// --------------------- Nodo B+ ---------------------
class BPlusNode {
    boolean isLeaf;
    ArrayList<String> keys;
    ArrayList<Object> children;

    BPlusNode(boolean isLeaf) {
        this.isLeaf = isLeaf;
        keys = new ArrayList<>();
        children = new ArrayList<>();
    }
}

// --------------------- Árbol B+ ---------------------
class BPlusTree {
    private static final int ORDER = 3;
    BPlusNode root;

    public BPlusTree() {
        root = new BPlusNode(true);
    }

    public void insert(String key, Song song) {
        BPlusNode r = root;
        if (r.keys.size() == ORDER - 1) {
            BPlusNode s = new BPlusNode(false);
            s.children.add(r);
            root = s;
            split(s, 0);
            insertNonFull(s, key, song);
        } else {
            insertNonFull(r, key, song);
        }
    }

    private void insertNonFull(BPlusNode node, String key, Song song) {
        int i = node.keys.size() - 1;
        if (node.isLeaf) {
            node.keys.add(key);
            node.children.add(song);
            sortLeaf(node);
        } else {
            while (i >= 0 && key.compareTo(node.keys.get(i)) < 0) i--;
            i++;
            BPlusNode child = (BPlusNode) node.children.get(i);

            if (child.keys.size() == ORDER - 1) {
                split(node, i);
                if (key.compareTo(node.keys.get(i)) > 0) i++;
            }
            insertNonFull((BPlusNode) node.children.get(i), key, song);
        }
    }

    private void split(BPlusNode parent, int i) {
        BPlusNode child = (BPlusNode) parent.children.get(i);
        BPlusNode newNode = new BPlusNode(child.isLeaf);

        newNode.keys.add(child.keys.remove(1));
        newNode.children.add(child.children.remove(1));

        parent.keys.add(i, newNode.keys.get(0));
        parent.children.add(i + 1, newNode);
    }

    private void sortLeaf(BPlusNode leaf) {
        for (int i = 0; i < leaf.keys.size() - 1; i++) {
            for (int j = i + 1; j < leaf.keys.size(); j++) {
                if (leaf.keys.get(i).compareTo(leaf.keys.get(j)) > 0) {
                    String tempKey = leaf.keys.get(i);
                    Object tempChild = leaf.children.get(i);
                    leaf.keys.set(i, leaf.keys.get(j));
                    leaf.children.set(i, leaf.children.get(j));
                    leaf.keys.set(j, tempKey);
                    leaf.children.set(j, tempChild);
                }
            }
        }
    }

    public void printInOrder() {
        System.out.println("\n🎵 Listado en orden alfabético:");
        printRecursive(root);
    }

    private void printRecursive(BPlusNode node) {
        if (node.isLeaf) {
            for (Object obj : node.children) {
                System.out.println(" → " + obj.toString());
            }
        } else {
            for (Object child : node.children) {
                printRecursive((BPlusNode) child);
            }
        }
    }
}

// --------------------- Hash Table por Artista ---------------------
class ArtistHash {
    private HashMap<String, ArrayList<Song>> table = new HashMap<>();

    public void insert(Song song) {
        table.putIfAbsent(song.artist.toLowerCase(), new ArrayList<>());
        table.get(song.artist.toLowerCase()).add(song);
    }

    public void search(String artist) {
        artist = artist.toLowerCase();
        if (table.containsKey(artist)) {
            System.out.println("\n✅ Canciones encontradas de " + artist + ":");
            for (Song s : table.get(artist))
                System.out.println(" → " + s);
        } else {
            System.out.println("\n❌ No se encontraron canciones de ese artista.");
        }
    }

    public void remove(String artist, String title) {
        artist = artist.toLowerCase();
        if (table.containsKey(artist)) {
            table.get(artist).removeIf(s -> s.title.equalsIgnoreCase(title));
            System.out.println("✅ Canción eliminada del índice del artista");
        } else {
            System.out.println("❌ No encontrado");
        }
    }
}

// --------------------- Clase Principal ---------------------
public class ExploradorMultimedia {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        BPlusTree tree = new BPlusTree();
        ArtistHash hash = new ArtistHash();

        int op;
        do {
            System.out.println("\n===== EXPLORADOR DE MÚSICA =====");
            System.out.println("1. Registrar canción");
            System.out.println("2. Buscar por artista");
            System.out.println("3. Listar ordenado por título");
            System.out.println("4. Eliminar canción");
            System.out.println("5. Salir");
            System.out.print("Opción: ");
            op = sc.nextInt();
            sc.nextLine();

            switch(op) {
                case 1:
                    System.out.print("Título: ");
                    String title = sc.nextLine();
                    System.out.print("Artista: ");
                    String artist = sc.nextLine();
                    System.out.print("Género: ");
                    String genre = sc.nextLine();
                    System.out.print("Año: ");
                    int year = sc.nextInt();

                    Song s = new Song(title, artist, genre, year);
                    tree.insert(title, s);
                    hash.insert(s);

                    System.out.println("✅ Canción registrada!");
                    break;

                case 2:
                    System.out.print("Artista: ");
                    hash.search(sc.nextLine());
                    break;

                case 3:
                    tree.printInOrder();
                    break;

                case 4:
                    System.out.print("Artista: ");
                    String a = sc.nextLine();
                    System.out.print("Título: ");
                    String t = sc.nextLine();
                    hash.remove(a, t);
                    break;
            }

        } while (op != 5);

        System.out.println("\n🚀 Finalizado. Gracias!");
    }
}