import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class LZ78 {

    static class Tag {
        int position;
        char next;

        Tag(int position, char next) {
            this.position = position;
            this.next = next;
        }
    }

    public static int bitsNeeded(int number) {
        if (number <= 0) return 1;
        return 32 - Integer.numberOfLeadingZeros(number);
    }

    public static String toBinary(int number, int bits) {
        String binary = Integer.toBinaryString(number);
        if (binary.length() < bits) {
            binary = "0".repeat(bits - binary.length()) + binary;
        }
        return binary;
    }

    public static String binarizeTag(int position, int positionBits, char nextChar) {
        return toBinary(position, positionBits) + toBinary(nextChar & 0xFF, 8);
    }

    public static void compress(String inputPath, String outputPath) throws Exception {
        String text = Files.readString(Path.of(inputPath), StandardCharsets.UTF_8);
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Input file is empty.");
        }

        Map<String, Integer> dictionary = new HashMap<>();
        List<Tag> tags = new ArrayList<>();
        int nextIndex = 1;
        String current = "";

        System.out.println("\nGenerated Tags:");
        for (char c : text.toCharArray()) {
            String candidate = current + c;
            if (dictionary.containsKey(candidate)) {
                current = candidate;
            } else {
                int position = current.isEmpty() ? 0 : dictionary.get(current);
                tags.add(new Tag(position, c));
                dictionary.put(candidate, nextIndex++);
                System.out.println("Tag: <" + position + ", " + printable(c) + ">");
                current = "";
            }
        }

        // If the input ends with a phrase already in the dictionary, store an EOF tag.
        if (!current.isEmpty()) {
            int position = dictionary.get(current);
            tags.add(new Tag(position, '\0'));
            System.out.println("Tag: <" + position + ", EOF>");
        }

        int maximumPosition = 0;
        for (Tag tag : tags) maximumPosition = Math.max(maximumPosition, tag.position);
        int positionBits = bitsNeeded(maximumPosition);
        int tagSize = positionBits + 8;

        StringBuilder binaryString = new StringBuilder(tags.size() * tagSize);
        System.out.println("\nBinary Representation:");
        for (Tag tag : tags) {
            String binaryTag = binarizeTag(tag.position, positionBits, tag.next);
            System.out.println("<" + tag.position + "," + printable(tag.next) + "> -> " + binaryTag);
            binaryString.append(binaryTag);
        }

        while (binaryString.length() % 8 != 0) binaryString.append('0');
        byte[] packed = new byte[binaryString.length() / 8];
        for (int i = 0; i < packed.length; i++) {
            packed[i] = (byte) Integer.parseInt(binaryString.substring(i * 8, (i + 1) * 8), 2);
        }

        try (DataOutputStream output = new DataOutputStream(new FileOutputStream(outputPath))) {
            output.writeByte(positionBits);
            output.writeInt(tags.size());
            output.write(packed);
        }

        long originalBytes = Files.size(Path.of(inputPath));
        long compressedBytes = Files.size(Path.of(outputPath));
        System.out.println("\nCompression finished.");
        System.out.println("Original size: " + originalBytes + " bytes");
        System.out.println("Compressed size: " + compressedBytes + " bytes");
    }

    public static void decompress(String inputPath, String outputPath) throws Exception {
        int positionBits;
        int tagCount;
        byte[] packed;

        try (DataInputStream input = new DataInputStream(new FileInputStream(inputPath))) {
            positionBits = input.readUnsignedByte();
            tagCount = input.readInt();
            packed = input.readAllBytes();
        }

        if (positionBits <= 0 || positionBits > 31 || tagCount < 0) {
            throw new IllegalArgumentException("Invalid LZ78 file header.");
        }

        StringBuilder binary = new StringBuilder(packed.length * 8);
        for (byte value : packed) {
            binary.append(String.format("%8s", Integer.toBinaryString(value & 0xFF)).replace(' ', '0'));
        }

        int tagSize = positionBits + 8;
        if ((long) tagCount * tagSize > binary.length()) {
            throw new IllegalArgumentException("Compressed file is incomplete.");
        }

        List<String> dictionary = new ArrayList<>();
        dictionary.add("");
        StringBuilder result = new StringBuilder();

        System.out.println("\nReading Tags:");
        for (int tagIndex = 0; tagIndex < tagCount; tagIndex++) {
            int start = tagIndex * tagSize;
            int position = Integer.parseInt(binary.substring(start, start + positionBits), 2);
            char next = (char) Integer.parseInt(binary.substring(start + positionBits, start + tagSize), 2);

            if (position < 0 || position >= dictionary.size()) {
                throw new IllegalArgumentException("Invalid dictionary position: " + position);
            }

            if (next == '\0') {
                String entry = dictionary.get(position);
                result.append(entry);
                System.out.println("Tag: <" + position + ", EOF>");
            } else {
                String entry = dictionary.get(position) + next;
                result.append(entry);
                dictionary.add(entry);
                System.out.println("Tag: <" + position + ", " + printable(next) + ">");
            }
        }

        Files.writeString(Path.of(outputPath), result.toString(), StandardCharsets.UTF_8);
        System.out.println("\nDecompression finished.");
    }

    private static String printable(char c) {
        if (c == '\0') return "EOF";
        if (c == '\n') return "\\n";
        if (c == '\r') return "\\r";
        if (c == '\t') return "\\t";
        if (c == ' ') return "space";
        return Character.toString(c);
    }

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== LZ78 Program =====");
            System.out.println("1- Compress");
            System.out.println("2- Decompress");
            System.out.println("0- Back to the main project list");
            System.out.print("Enter choice: ");
            String choice = scanner.nextLine().trim();

            try {
                if (choice.equals("1")) {
                    System.out.print("Enter input text file: ");
                    String input = scanner.nextLine().trim();
                    System.out.print("Enter output binary file: ");
                    String output = scanner.nextLine().trim();
                    compress(input, output);
                } else if (choice.equals("2")) {
                    System.out.print("Enter input binary file: ");
                    String input = scanner.nextLine().trim();
                    System.out.print("Enter output text file: ");
                    String output = scanner.nextLine().trim();
                    decompress(input, output);
                } else if (choice.equals("0")) {
                    return;
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
