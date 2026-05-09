import java.util.Scanner;

public class Main {

    enum Command {
        EXIT, ECHO, UNKNOWN;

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

            String parts[] = line.split("\\s", 2);
            Command cmd = Command.from(parts[0]);

            switch (cmd) {
                case EXIT -> System.exit(0);
                case ECHO -> System.out.println(parts[1]);
                case UNKNOWN -> System.out.println(parts[0] + ": " + "command not found");
            }
            System.out.print("$ ");
//            if(command.equalsIgnoreCase("exit")) {
//                break;
//            }
//            System.out.println(command + ": " + "command not found");
        }
    }
}
