import java.util.Objects;
import java.util.Scanner;

public class Main {

    enum Command {
        EXIT, ECHO, TYPE, UNKNOWN;

        static Command from (String command) {
            try {
                return Command.valueOf(command.toUpperCase());
            } catch (IllegalArgumentException e) {
                return UNKNOWN;
            }
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.print("$ ");

        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {

            String line = scanner.nextLine();

            String parts[] = line.split("\\s+", 2);
            Command cmd = Command.from(parts[0]);

            switch (cmd) {
                case EXIT -> System.exit(0);
                case ECHO -> printEcho(parts);
                case TYPE -> typeBuiltInCommand(parts);
                case UNKNOWN -> System.out.println(line + ": " + "command not found");
            }
            System.out.print("$ ");
        }
    }

    private static void typeBuiltInCommand(String[] parts) {
        System.out.println(parts[1] + " is a shell builtin");
    }

    private static void printEcho(String[] parts){
        if(parts.length < 2 ) {
            System.out.println();
            return;
        }
        System.out.println(parts[1].trim());
    }
}
