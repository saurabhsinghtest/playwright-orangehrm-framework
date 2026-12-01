// =====================================================================
// Jenkins pipeline: build the test Docker image, run the Playwright
// tests inside it, publish the Allure report, and email the result.
// =====================================================================
pipeline {

    // Run on any available Jenkins node (here: the EC2 server itself)
    agent any

    // ---- Build parameters: shown on "Build with Parameters" ----------
    parameters {
        // Which TestNG suite to run (maps to -Dsuite=smoke | regression)
        choice(name: 'SUITE',   choices: ['smoke', 'regression'],          description: 'TestNG suite to run')
        // Which browser to run on (passed to the container as BROWSER)
        choice(name: 'BROWSER', choices: ['chromium', 'firefox', 'webkit'], description: 'Browser to run on')
    }

    // ---- Automatic triggers ------------------------------------------
    triggers {
        // Nightly regression, Mon-Fri around 06:00 (server time = UTC).
        // 'H' picks a stable random minute so jobs don't all start at once.
        // '%SUITE=regression' overrides the parameter for these scheduled runs.
        // Needs the "Parameterized Scheduler" plugin.
        parameterizedCron('H 6 * * 1-5 %SUITE=regression')
    }

    // ---- Job-wide options --------------------------------------------
    options {
        timeout(time: 45, unit: 'MINUTES')             // kill a stuck build after 45 minutes
        buildDiscarder(logRotator(numToKeepStr: '20')) // keep only the last 20 builds (saves disk)
        timestamps()                                   // add a time to every console log line
    }

    // ---- Variables available to every stage --------------------------
    environment {
        // Unique image tag per build, e.g. orangehrm-tests:42
        IMAGE        = "orangehrm-tests:${env.BUILD_NUMBER}"

        // UPDATED: read the build parameters via 'params' (always set),
        // with safe defaults as a fallback. Fixes the empty "testng-.xml".
        TEST_SUITE   = "${params.SUITE ?: 'smoke'}"
        TEST_BROWSER = "${params.BROWSER ?: 'chromium'}"
    }

    stages {

        // Note: before this, Jenkins automatically checks out the repo
        // using the 'github-token' credential.

        // ---- Stage 1: build the same Docker image you use locally ----
        stage('Build test image') {
            steps {
                // Uses the Dockerfile in the repo root; cached layers make rebuilds fast
                sh 'docker build -t "$IMAGE" .'
            }
        }

        // ---- Stage 2: run the tests inside the container -------------
        stage('Run tests') {
            steps {
                // Inject the OrangeHRM login from Jenkins Credentials as env variables.
                // Values are masked (****) in the console log.
                withCredentials([usernamePassword(credentialsId: 'orangehrm-creds',
                                                  usernameVariable: 'APP_USERNAME',
                                                  passwordVariable: 'APP_PASSWORD')]) {
                    sh '''
                        # Start clean so old results don't mix into this report
                        rm -rf target && mkdir -p target

                        # --rm        : delete the container when it finishes
                        # --init      : clean up finished browser processes
                        # --ipc=host  : enough shared memory for Chromium
                        # -e NAME     : pass the variable through from Jenkins (value never printed)
                        # -v ...      : container's /tests/target = workspace's target (reports come out)
                        docker run --rm --init --ipc=host \
                          -e APP_USERNAME -e APP_PASSWORD \
                          -e BROWSER="$TEST_BROWSER" -e HEADLESS=true \
                          -v "$WORKSPACE/target:/tests/target" \
                          "$IMAGE" mvn -B test -Dsuite="$TEST_SUITE" --no-transfer-progress
                    '''
                    // UPDATED: the two lines above use $TEST_BROWSER and $TEST_SUITE
                }
            }
        }
    }

    // ---- After the stages: always runs, even if tests failed ---------
    post {
        always {
            // The container writes files as root; hand them back to the jenkins user,
            // otherwise the next build can't delete the old target folder.
            sh 'docker run --rm -v "$WORKSPACE/target:/tests/target" "$IMAGE" chown -R "$(id -u):$(id -g)" /tests/target || true'

            // UPDATED: build the Allure report, but never let a report problem
            // stop the steps below (email, cleanup) from running.
            script {
                try {
                    allure results: [[path: 'target/allure-results']]
                } catch (err) {
                    echo "Allure report skipped: ${err.message}"
                }
            }

            // Keep failure screenshots and Playwright traces downloadable from the build page
            archiveArtifacts artifacts: 'target/screenshots/**, target/traces/**', allowEmptyArchive: true

            // Email the result. Recipient comes from Jenkins settings (Default Recipients),
            // so no email address is stored in the code.
            // UPDATED: subject and body use TEST_SUITE / TEST_BROWSER.
            emailext(
                to: '$DEFAULT_RECIPIENTS',
                subject: "${currentBuild.currentResult}: OrangeHRM ${env.TEST_SUITE} on ${env.TEST_BROWSER} #${env.BUILD_NUMBER}",
                body: """<p><b>${currentBuild.currentResult}</b> - suite <b>${env.TEST_SUITE}</b>, browser <b>${env.TEST_BROWSER}</b></p>
                         <p><a href="${env.BUILD_URL}">Open the build</a> | <a href="${env.BUILD_URL}allure">Allure report</a></p>""",
                mimeType: 'text/html'
            )

            // Remove this build's image tag to save disk (layer cache stays for fast rebuilds)
            sh 'docker rmi "$IMAGE" || true'
        }
    }
}