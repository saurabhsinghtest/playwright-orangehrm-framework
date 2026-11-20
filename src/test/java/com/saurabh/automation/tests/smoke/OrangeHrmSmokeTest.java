package com.saurabh.automation.tests.smoke;

import com.saurabh.automation.base.BaseTest;
import com.saurabh.automation.config.TestConfig;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class OrangeHrmSmokeTest extends BaseTest {

    @Test
    public void shouldOpenOrangeHrmLoginPage() {
        page().navigate(TestConfig.baseUrl() + "/web/index.php/auth/login");

        assertThat(page().title())
                .containsIgnoringCase("OrangeHRM");
    }

}
