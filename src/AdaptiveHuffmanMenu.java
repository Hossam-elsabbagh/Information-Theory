import java.awt.GraphicsEnvironment;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;
import javax.swing.SwingUtilities;

public class AdaptiveHuffmanMenu {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Path outputFolder = Paths.get("output");

        while (true) {
            System.out.println("\n===== Adaptive Huffman Coding =====");
            System.out.println("1- Encode a plain-text message");
            System.out.println("2- Decode a binary stream");
            System.out.println("3- Open the Huffman tree visualizer");
            System.out.println("0- Back to the main project list");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            try {
                Files.createDirectories(outputFolder);
                if (choice.equals("1")) {
                    System.out.print("Enter the text to encode: ");
                    String input = scanner.nextLine();
                    Encoder encoder = new Encoder();
                    String encoded = encoder.encode(input);
                    Files.writeString(outputFolder.resolve("encoded.txt"), encoded, StandardCharsets.UTF_8);
                    System.out.println("\nFinal encoded stream: " + encoded);
                    System.out.println("Original size   : " + (input.length() * 8) + " bits");
                    System.out.println("Compressed size : " + encoded.length() + " bits");
                    System.out.println("Saved to        : output/encoded.txt");
                } else if (choice.equals("2")) {
                    System.out.print("Enter the binary stream to decode: ");
                    String input = scanner.nextLine().trim();
                    Decoder decoder = new Decoder();
                    String decoded = decoder.decode(input);
                    Files.writeString(outputFolder.resolve("decoded.txt"), decoded, StandardCharsets.UTF_8);
                    System.out.println("\nFinal decoded text: " + decoded);
                    System.out.println("Saved to          : output/decoded.txt");
                } else if (choice.equals("3")) {
                    if (GraphicsEnvironment.isHeadless()) {
                        System.out.println("The visualizer needs a desktop graphical environment.");
                    } else {
                        SwingUtilities.invokeLater(() -> {
                            HuffmanTreeVisualizer visualizer = new HuffmanTreeVisualizer();
                            visualizer.setVisible(true);
                        });
                        System.out.println("Visualizer opened in a separate window.");
                    }
                } else if (choice.equals("0")) {
                    return;
                } else {
                    System.out.println("Invalid selection.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
