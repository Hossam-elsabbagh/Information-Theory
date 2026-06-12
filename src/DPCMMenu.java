import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class DPCMMenu {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== DPCM Image Compression =====");
            System.out.println("1- Run a custom configuration");
            System.out.println("2- Run all predictors and all supplied levels");
            System.out.println("0- Back to the main project list");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            try {
                if (choice.equals("1")) {
                    String input = prompt(scanner, "Input image", "input/test_gray.png");
                    String predictor = choosePredictor(scanner);
                    String levels = chooseLevels(scanner);
                    String output = prompt(scanner, "Output folder", "output/custom");
                    Files.createDirectories(Paths.get(output));
                    DPCM.main(new String[]{input, predictor, levels, output});
                } else if (choice.equals("2")) {
                    Path output = Paths.get("output/all_results");
                    Files.createDirectories(output);
                    DPCM.main(new String[]{"input/test_gray.png", "all", "all", output.toString()});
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

    private static String choosePredictor(Scanner scanner) {
        System.out.println("Predictor list:");
        System.out.println("1- Order-1");
        System.out.println("2- Order-2");
        System.out.println("3- Adaptive");
        System.out.println("4- All predictors");
        System.out.print("Choose predictor: ");
        switch (scanner.nextLine().trim()) {
            case "1": return "order1";
            case "2": return "order2";
            case "3": return "adaptive";
            default: return "all";
        }
    }

    private static String chooseLevels(Scanner scanner) {
        System.out.println("Quantization-level list:");
        System.out.println("1- 8 levels");
        System.out.println("2- 16 levels");
        System.out.println("3- 32 levels");
        System.out.println("4- All levels");
        System.out.print("Choose levels: ");
        switch (scanner.nextLine().trim()) {
            case "1": return "8";
            case "2": return "16";
            case "3": return "32";
            default: return "all";
        }
    }

    private static String prompt(Scanner scanner, String label, String defaultValue) {
        System.out.print(label + " [" + defaultValue + "]: ");
        String value = scanner.nextLine().trim();
        return value.isEmpty() ? defaultValue : value;
    }
}
