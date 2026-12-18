package tests;

import lending.config.ApiConfig;
import org.testng.annotations.BeforeSuite;

public abstract class BaseTest {

    @BeforeSuite(alwaysRun = true)
    public void configureRestAssured() {
        ApiConfig.init();
    }
}
