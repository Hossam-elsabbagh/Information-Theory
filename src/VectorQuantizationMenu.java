import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class VectorQuantizationMenu {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Vector Quantization =====");
            System.out.println("1- Run a custom configuration");
            System.out.println("2- Gradient sample: block 4x4, K=16");
            System.out.println("3- Checker sample: block 4x4, K=8");
            System.out.println("0- Back to the main project list");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            try {
                if (choice.equals("1")) {
                    String input = prompt(scanner, "Input image", "input/test_gradient.png");
                    String output = prompt(scanner, "Output image", "output/reconstructed_custom.png");
                    int blockH = readPositiveInt(scanner, "Block height", 4);
                    int blockW = readPositiveInt(scanner, "Block width", 4);
                    int k = readPositiveInt(scanner, "Number of codebook vectors K", 16);
                    int iterations = readPositiveInt(scanner, "Maximum K-Means iterations", 100);
                    createParent(output);
                    VectorQuantization.main(new String[]{input, output, String.valueOf(blockH),
                            String.valueOf(blockW), String.valueOf(k), String.valueOf(iterations)});
                } else if (choice.equals("2")) {
                    String output = "output/gradient_b4_k16.png";
                    createParent(output);
                    VectorQuantization.main(new String[]{"input/test_gradient.png", output, "4", "4", "16", "100"});
                } else if (choice.equals("3")) {
                    String output = "output/checker_b4_k8.png";
                    createParent(output);
                    VectorQuantization.main(new String[]{"input/test_checker.png", output, "4", "4", "8", "100"});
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

    private static String prompt(Scanner scanner, String label, String defaultValue) {
        System.out.print(label + " [" + defaultValue + "]: ");
        String value = scanner.nextLine().trim();
        return value.isEmpty() ? defaultValue : value;
    }

    private static int readPositiveInt(Scanner scanner, String label, int defaultValue) {
        System.out.print(label + " [" + defaultValue + "]: ");
        String value = scanner.nextLine().trim();
        if (value.isEmpty()) return defaultValue;
        int number = Integer.parseInt(value);
        if (number <= 0) throw new IllegalArgumentException(label + " must be positive.");
        return number;
    }

    private static void createParent(String outputPath) throws Exception {
        Path parent = Paths.get(outputPath).toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
    }
}
