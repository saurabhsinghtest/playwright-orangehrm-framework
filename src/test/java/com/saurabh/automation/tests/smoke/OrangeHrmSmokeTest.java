package com.saurabh.automation.tests.smoke;

import com.saurabh.automation.base.BaseTest;
import com.saurabh.automation.config.TestConfig;
import io.qameta.allure.*;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("OrangeHRM")
@Feature("Smoke")
@Story("Application availability")
public class OrangeHrmSmokeTest extends BaseTest {

    @Test(groups = "smoke", description = "OrangeHRM login page opens")
    @Severity(SeverityLevel.BLOCKER)
    public void shouldOpenOrangeHrmLoginPage() {
        page().navigate(TestConfig.baseUrl() + "/web/index.php/auth/login");

        assertThat(page().title())
                .containsIgnoringCase("OrangeHRM");
    }

}
