import org.junit.runner.JUnitCore;
import org.junit.runner.Result;
import org.junit.runner.notification.Failure;

public class RunTests {
    public static void main(String[] args) {
        Result result = JUnitCore.runClasses(LHMSystemTest.class);
        for (Failure f : result.getFailures()) {
            System.out.println("FAILED: " + f);
            System.out.println(f.getTrace());
        }
        System.out.println("Tests run: " + result.getRunCount()
                + ", Failed: " + result.getFailureCount()
                + ", Passed: " + (result.getRunCount() - result.getFailureCount()));
    }
}