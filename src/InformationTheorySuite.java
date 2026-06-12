import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class InformationTheorySuite {
    private static final Path ROOT = Paths.get("").toAbsolutePath().normalize();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            printMainMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": launch("LZ77", "workspace/01_LZ77"); break;
                case "2": launch("LZ78", "workspace/02_LZ78"); break;
                case "3": launch("HuffmanApp", "workspace/03_Standard_Huffman"); break;
                case "4": launch("ArithmeticCodingAssignment", "workspace/04_Arithmetic_Coding"); break;
                case "5": launch("AdaptiveHuffmanMenu", "workspace/05_Adaptive_Huffman"); break;
                case "6": launch("DPCMMenu", "workspace/06_DPCM"); break;
                case "7": launch("VectorQuantizationMenu", "workspace/07_Vector_Quantization"); break;
                case "0":
                    System.out.println("Information Theory Suite closed.");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid selection. Enter a number from 0 to 7.");
            }
        }
    }

    private static void printMainMenu() {
        System.out.println("\n====================================================");
        System.out.println("       INFORMATION THEORY - ALL PROJECTS");
        System.out.println("====================================================");
        System.out.println("1- LZ77");
        System.out.println("2- LZ78");
        System.out.println("3- Standard Huffman Coding");
        System.out.println("4- Arithmetic Coding");
        System.out.println("5- Adaptive Huffman Coding");
        System.out.println("6- 2-D Feed-Backward Predictive Coding (DPCM)");
        System.out.println("7- Vector Quantization for Image Compression");
        System.out.println("0- Exit");
        System.out.print("Choose a project: ");
    }

    private static void launch(String className, String workspaceRelativePath) {
        try {
            Path workspace = ROOT.resolve(workspaceRelativePath).normalize();
            Files.createDirectories(workspace);

            List<String> command = new ArrayList<>();
            command.add(javaExecutable());
            command.add("-cp");
            command.add(absoluteClassPath());
            command.add(className);

            ProcessBuilder builder = new ProcessBuilder(command);
            builder.directory(workspace.toFile());
            builder.inheritIO();

            int exitCode = builder.start().waitFor();
            if (exitCode != 0) {
                System.out.println("The selected project ended with exit code " + exitCode + ".");
            }
        } catch (Exception e) {
            System.out.println("Could not open the selected project: " + e.getMessage());
        }
    }

    private static String javaExecutable() {
        String executable = System.getProperty("os.name").toLowerCase().contains("win") ? "java.exe" : "java";
        return Paths.get(System.getProperty("java.home"), "bin", executable).toString();
    }

    private static String absoluteClassPath() {
        String[] entries = System.getProperty("java.class.path").split(java.util.regex.Pattern.quote(File.pathSeparator));
        List<String> absoluteEntries = new ArrayList<>();
        for (String entry : entries) {
            absoluteEntries.add(Paths.get(entry).toAbsolutePath().normalize().toString());
        }
        return String.join(File.pathSeparator, absoluteEntries);
    }
}
