# Official Playwright Java image: Ubuntu 24.04 (noble) + Java + Maven + Chromium/Firefox/WebKit
# The version MUST match <playwright.version> in pom.xml
FROM mcr.microsoft.com/playwright/java:v1.61.0-noble

# Folder inside the container where the project lives
WORKDIR /tests

# 1) Copy only pom.xml and download dependencies (cached layer)
COPY pom.xml .
RUN mvn -B dependency:go-offline --no-transfer-progress

# 2) Copy the source code (changes often, so it comes AFTER the dependencies)
COPY src ./src

# Default settings (override with: docker run -e BROWSER=firefox ...)
ENV HEADLESS=true \
    BROWSER=chromium \
    PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1

# What runs when the container starts
CMD ["mvn", "-B", "test", "--no-transfer-progress"]