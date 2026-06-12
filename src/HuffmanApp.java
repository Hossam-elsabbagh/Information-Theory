import java.io.*;
import java.util.*;

public class HuffmanApp {

    static class HuffmanNode implements Comparable<HuffmanNode> {
        char character;
        int frequency;
        HuffmanNode left, right;

        HuffmanNode(char character, int frequency) {
            this.character = character;
            this.frequency = frequency;
        }

        HuffmanNode(int frequency) {
            this.frequency = frequency;
        }

        public int compareTo(HuffmanNode node) {
            return Integer.compare(this.frequency, node.frequency);
        }
    }

    // حساب تكرار الحروف
    public static Map<Character, Integer> getFrequency(String text) {
        Map<Character, Integer> freq = new HashMap<>();
        for (char c : text.toCharArray()) {
            freq.put(c, freq.getOrDefault(c, 0) + 1);
        }
        return freq;
    }

    // بناء شجرة Huffman
    public static HuffmanNode buildHuffmanTree(Map<Character, Integer> frequencyMap) {
        PriorityQueue<HuffmanNode> pq = new PriorityQueue<>();
        for (var entry : frequencyMap.entrySet()) {
            pq.add(new HuffmanNode(entry.getKey(), entry.getValue()));
        }
        while (pq.size() > 1) {
            HuffmanNode left = pq.poll();
            HuffmanNode right = pq.poll();
            HuffmanNode parent = new HuffmanNode(left.frequency + right.frequency);
            parent.left = left;
            parent.right = right;
            pq.add(parent);
        }
        return pq.poll();
    }

    // توليد الأكواد
    public static void generateCodes(HuffmanNode root, String code, Map<Character, String> codes) {
        if (root == null) return;
        if (root.left == null && root.right == null) {
            codes.put(root.character, code.isEmpty() ? "0" : code);
        }
        generateCodes(root.left, code + "0", codes);
        generateCodes(root.right, code + "1", codes);
    }

    // تشفير النص
    public static String encode(String text, Map<Character, String> codes) {
        StringBuilder encoded = new StringBuilder();
        for (char c : text.toCharArray()) {
            encoded.append(codes.get(c));
        }
        return encoded.toString();
    }

    // فك التشفير
    public static String decode(HuffmanNode root, String encodedText) {
        StringBuilder decoded = new StringBuilder();
        HuffmanNode current = root;
        for (char bit : encodedText.toCharArray()) {
            current = (bit == '0') ? current.left : current.right;
            if (current.left == null && current.right == null) {
                decoded.append(current.character);
                current = root;
            }
        }
        return decoded.toString();
    }

    // Save the exact number of bits followed by packed binary data.
    // The length header prevents trailing zero bits from being lost.
    public static void saveBinary(String encodedText, String fileName) throws IOException {
        byte[] bytes = new byte[(encodedText.length() + 7) / 8];
        for (int i = 0; i < encodedText.length(); i++) {
            if (encodedText.charAt(i) == '1') {
                bytes[i / 8] |= (byte) (1 << (7 - (i % 8)));
            }
        }
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(fileName))) {
            out.writeInt(encodedText.length());
            out.write(bytes);
        }
    }

    // Read the exact bit length stored by saveBinary.
    public static String readBinary(String fileName) throws IOException {
        byte[] allBytes = java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(fileName));
        if (allBytes.length < 4) {
            throw new IOException("Invalid compressed Huffman file.");
        }
        int bitLength = java.nio.ByteBuffer.wrap(allBytes, 0, 4).getInt();
        int availableBits = (allBytes.length - 4) * 8;
        if (bitLength < 0 || bitLength > availableBits) {
            throw new IOException("Invalid Huffman bit-length header.");
        }
        StringBuilder bits = new StringBuilder(bitLength);
        for (int i = 0; i < bitLength; i++) {
            int value = allBytes[4 + i / 8] & 0xFF;
            bits.append(((value >> (7 - (i % 8))) & 1) == 1 ? '1' : '0');
        }
        return bits.toString();
    }

    // قراءة أي ملف نصي
    public static String readFile(String fileName) throws IOException {
        return new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(fileName)));
    }

    // حفظ أي ملف نصي
    public static void writeFile(String fileName, String content) throws IOException {
        FileOutputStream fos = new FileOutputStream(fileName);
        fos.write(content.getBytes());
        fos.close();
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Huffman Menu =====");
            System.out.println("1. Encode File (input.txt → compressed.bin)");
            System.out.println("2. Decode File (compressed.bin → output.txt)");
            System.out.println("3. Exit");
            System.out.print("Choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            if (choice == 1) {
                System.out.print("Enter input file name (e.g., input.txt): ");
                String inputFile = sc.nextLine();
                String text = readFile(inputFile);

                Map<Character, Integer> freq = getFrequency(text);
                HuffmanNode root = buildHuffmanTree(freq);
                Map<Character, String> codes = new HashMap<>();
                generateCodes(root, "", codes);

                String encoded = encode(text, codes);
                saveBinary(encoded, "compressed.bin");

                System.out.println("Encoding finished. File saved: compressed.bin");

            } else if (choice == 2) {
                System.out.print("Enter compressed file name (e.g., compressed.bin): ");
                String compressedFile = sc.nextLine();
                String encoded = readBinary(compressedFile);

                System.out.print("Enter original input file name (to rebuild Huffman tree): ");
                String originalFile = sc.nextLine();
                String text = readFile(originalFile);
                Map<Character, Integer> freq = getFrequency(text);
                HuffmanNode root = buildHuffmanTree(freq);

                String decoded = decode(root, encoded);
                writeFile("output.txt", decoded);

                System.out.println("Decoding finished. File saved: output.txt");

            } else if (choice == 3) {
                System.out.println("Exiting...");
                break;
            } else {
                System.out.println("Invalid choice. Try again.");
            }
        }

        sc.close();
    }
}