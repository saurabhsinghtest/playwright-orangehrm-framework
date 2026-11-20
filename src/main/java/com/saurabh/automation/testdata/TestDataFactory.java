package com.saurabh.automation.testdata;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static EmployeeData randomEmployee() {

        String uniqueSuffix =
                UUID.randomUUID().toString().substring(0, 8);

        String employeeId = String.valueOf(
                ThreadLocalRandom.current()
                        .nextInt(10000, 100000)
        );

        return new EmployeeData(
                "John",
                "",
                "Automation" + uniqueSuffix,
                employeeId
        );
    }
}
