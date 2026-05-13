package utils;

public class Helper {

    private Helper() {}

    public static void printSection(String title) {
        System.out.println("\n" + "*".repeat(65));
        System.out.println("  " + title);
        System.out.println("*".repeat(65));
    }

    public static void runTest(String testName, Runnable action) {
        try {
            action.run();
            System.out.println("[FAIL] " + testName + " – expected an exception but none was thrown.");
        } catch (Exception e) {
            System.out.println("[EXPECTED] " + testName + " → " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}