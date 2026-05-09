import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        System.out.print("$ ");

        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {
            String command = scanner.nextLine();
            if(command.equalsIgnoreCase("exit")) {
                break;
            }
            System.out.println(command + ": " + "command not found");
            System.out.print("$ ");
        }
    }
}
