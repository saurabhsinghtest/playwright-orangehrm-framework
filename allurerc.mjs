export default {
    name: "OrangeHRM UI Automation",
    output: "./target/allure-report",
    historyPath: "./allure-history.jsonl",
    plugins: {
        allure2: {
            options: {
                reportName: "OrangeHRM UI Automation",
                reportLanguage: "en",
                singleFile: true,
            },
        },
    },
};