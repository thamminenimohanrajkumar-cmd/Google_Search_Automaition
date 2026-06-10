# Selenium Mini Project: Google Search Automation

This project is an automated test suite built using **Java**, **Selenium WebDriver**, and **TestNG**. It performs end-to-end UI testing of Google's search functionality, verifying search suggestions, navigating result tabs, and capturing screenshots along the way.

## 🚀 Features

* **Cross-Browser Testing:** Configured to support Google Chrome, Mozilla Firefox, and Microsoft Edge.
* **Human-Like Interaction:** Uses randomized thread sleeps during character input (`simulateHumanTyping()`) to mimic human behavior and reduce the likelihood of triggering anti-bot mechanisms.
* **Automated Screenshots:** Automatically captures and saves timestamped screenshots to a local directory at key steps.
* **Soft Assertions:** Utilizes TestNG's `SoftAssert` to ensure that a failure in one validation does not immediately halt the entire test method, logging all errors at the end of execution.
* **Dynamic Waits:** Implements `WebDriverWait` (Explicit Waits) to handle dynamic web elements like search suggestions and changing DOM elements.
* **CAPTCHA & Cookie Handling:** Includes basic detection for Google's CAPTCHA pages and automatically dismisses the European cookie consent banner if present.

---

## 🛠️ Tech Stack

* **Language:** Java
* **Automation Tool:** Selenium WebDriver (v4.43.0)
* **Testing Framework:** TestNG (v7.12.0)
* **Build Tool:** Maven

---

## 📂 Project Structure

Based on standard Maven architecture, the workspace is organized as follows:

```text
MiniProject_GoogleSearch_2495272/
├── .idea/                 # IntelliJ IDEA workspace configuration files
├── .settings/             # Eclipse workspace configuration files
├── screenshots/           # Auto-generated directory for test execution screenshots
├── src/
│   ├── main/java/         # Standard application source code (unused in this test-only project)
│   ├── main/resources/    # Standard application resources
│   ├── test/java/         # Test automation source code
│   │   └── com.selenium.miniproject/
│   │       └── GoogleSearch.java  # Core TestNG automation script
│   └── test/resources/    # Test-specific resources
├── target/                # Auto-generated folder containing compiled bytecode and Maven build outputs
├── .classpath             # Eclipse build path file
├── .project               # Eclipse project definition file
├── pom.xml                # Maven configuration containing dependencies (Selenium, TestNG)
├── Readme.md              # Project documentation (this file)
└── testng.xml             # TestNG suite configuration for test execution

```


## ⚙️ Working of the Project
The lifecycle of this automation project is broken down into four main phases: Setup, Implementation, Execution, and Analysis.

Phase 1: Project Setup and Configuration
The project is initialized as a Maven project to manage dependencies easily.

The pom.xml file is populated with the required libraries: Selenium WebDriver (for browser automation) and TestNG (for test structuring and assertions).

The directory structure is established, placing the core logic inside the src/test/java directory to adhere to Maven conventions.

Phase 2: Writing the Automation Script
The GoogleSearch.java class is created using TestNG annotations.

@BeforeClass handles the setup: identifying the browser type (Chrome, Firefox, or Edge) via parameters, initializing the respective WebDriver, maximizing the window, clearing cookies, and handling initial CAPTCHAs.

Sequential @Test methods (ordered by priority) execute the business logic: counting links, typing search queries character-by-character, and verifying tab navigation (All, Images, News, Videos).

Utility methods handle repetitive tasks like taking screenshots, waiting for dynamic elements, and simulating keystrokes.

@AfterClass ensures the browser session safely closes (driver.quit()), preventing memory leaks.

Phase 3: Running the Tests
Execution is primarily driven by the testng.xml file, which defines the test suite, execution order, parallel threading (if enabled), and browser parameters.

Via IDE: You right-click testng.xml and select "Run".

Via Maven: You execute mvn clean test in the terminal, triggering the Maven Surefire Plugin to read the testng.xml and execute the tests.

Phase 4: Analyzing the Output
Once the test suite finishes running, you can analyze the results through three main channels:

Console Logs: Review standard output prints showing the browser used, link counts, suggestion counts, active tab verifications, and any soft assertion failures.

Screenshots Directory: Open the screenshots/ folder to visually verify the state of the browser at specific execution points. Images are named dynamically (e.g., chrome_suggestions_20231027_101530.png).

TestNG Reports: Navigate to the target/surefire-reports/ or the IDE-generated test-output/ folder. Open emailable-report.html or index.html in a web browser for a detailed, color-coded breakdown of passed, failed, and skipped tests.

## 📋 Test Scenarios
The suite executes the following tests sequentially (enforced by @Test(priority = X)):

testLinksCount: Counts and verifies the presence of hyperlinked  tags on the Google homepage.

testSearchAndSuggestions: Simulates typing "Cognizant", counts the auto-complete suggestions, captures a screenshot, and submits the search.

testAllTab: Navigates to the "All" search results tab and verifies its active state.

testImagesTab: Navigates to the "Images" tab and verifies its active state.

testNewsTab: Navigates to the "News" tab and verifies its active state.

testVideosTab: Navigates to the "Videos" tab and verifies its active state.

## 💻 Configuration & Execution
Prerequisites
Java Development Kit (JDK) 11 or higher installed.

Maven installed and configured in your system path.

An IDE (IntelliJ IDEA, Eclipse) with TestNG plugins installed.

Enabling Multi-Browser Testing
To run the tests on Firefox and Edge in addition to Chrome, simply uncomment the respective <test> blocks inside your testng.xml file:

```text

XML
    <test name="ChromeRun">
        <parameter name="browserType" value="chrome"/>
        <classes>
            <class name="com.selenium.miniproject.GoogleSearch"/>
        </classes>
    </test>
    
    <test name="FirefoxRun">
        <parameter name="browserType" value="firefox"/>
        <classes>
            <class name="com.selenium.miniproject.GoogleSearch"/>
        </classes>
    </test>

    <test name="EdgeRun">
        <parameter name="browserType" value="edge"/>
        <classes>
            <class name="com.selenium.miniproject.GoogleSearch"/>
        </classes>
    </test>