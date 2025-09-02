
package Java.ecom.coding.stepDefinitions;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/feature",
        glue = {"Java.ecom.coding", "Java.ecom.coding.stepDefinitions"}
)
public class testRunners {

}
