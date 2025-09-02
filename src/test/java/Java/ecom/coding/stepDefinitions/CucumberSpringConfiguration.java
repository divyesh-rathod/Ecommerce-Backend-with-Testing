package Java.ecom.coding.stepDefinitions;

import Java.ecom.coding.CodingApplication;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

@CucumberContextConfiguration
@SpringBootTest(classes = CodingApplication.class)
public class CucumberSpringConfiguration {
    // This class can be empty. Its purpose is to load the Spring context for Cucumber.
}
