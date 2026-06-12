import java.util.Scanner;

public class AdaptiveHuffman {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Adaptive Huffman Coding Project");
        System.out.println("1) Encode a plain text message");
        System.out.println("2) Decode a binary stream");
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice == 1) {
            System.out.print("Enter the text to encode: ");
            String input = scanner.nextLine();

            Encoder encoder = new Encoder();
            String encoded = encoder.encode(input);

            System.out.println("\nFinal encoded stream: " + encoded);
            System.out.println("Original size = " + (input.length() * 8) + " bits");
            System.out.println("Compressed size = " + encoded.length() + " bits");
        } else if (choice == 2) {
            System.out.print("Enter the binary stream to decode: ");
            String input = scanner.nextLine();

            Decoder decoder = new Decoder();
            String decoded = decoder.decode(input);

            System.out.println("\nFinal decoded text: " + decoded);
        } else {
            System.out.println("Invalid choice.");
        }

        scanner.close();
    }
}
