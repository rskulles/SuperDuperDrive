package com.udacity.jwdnd.course1.cloudstorage;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.jdbc.Sql;

import java.time.Instant;
import java.io.File;
import java.time.Duration;

@Sql(scripts = "/delete-test-data.sql",executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CloudStorageApplicationTests {
    record TestUser(String firstName, String lastName, String username, String password) {
    }

    @LocalServerPort
    private int port;

    private String host;
    private String loginUrl;
    private String signupUrl;
    private String resultUrl;
    private String homeUrl;
    private WebDriver driver;
    private TestUser testUser;

    @BeforeAll
    static void beforeAll() {
        WebDriverManager.chromedriver().setup();
    }

    @BeforeEach
    public void beforeEach() {
        this.driver = new ChromeDriver();
        this.host = "http://localhost:" + port;
        this.loginUrl = this.host + "/login";
        this.signupUrl = this.host + "/signup";
        this.resultUrl = this.host + "/result";
        this.homeUrl = this.host + "/home";
        this.testUser = new TestUser("Test", "User", "tuser", "secure_password");
    }

    @AfterEach
    public void afterEach() {
        if (this.driver != null) {
            driver.quit();
        }

        this.host = null;
        this.loginUrl = null;
        this.signupUrl = null;
        this.resultUrl = null;
        this.homeUrl = null;
        this.testUser = null;
    }

    private static boolean navigationTest(WebDriver driver, String url, String expectedUrl) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        driver.get(url);

        // this appears to be a safe class to look for on each page
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));

        var currentUrl = driver.getCurrentUrl();
        return currentUrl.equals(expectedUrl);
    }

    // Test 1.1
    // Write a test that verifies that an unauthorized user can only access the login and signup pages.
    @Test
    public void verifyPageAuthorization() {

        // Home should redirect to log in if not signed in
        Assertions.assertTrue(navigationTest(driver, homeUrl, loginUrl));

        // Result should redirect to log in if not signed in
        Assertions.assertTrue(navigationTest(driver, resultUrl, loginUrl));

        // Sign up should not redirect
        Assertions.assertTrue(navigationTest(driver, signupUrl, signupUrl));
    }

    // Test 1.2
    //Write a test that signs up a new user, logs in, verifies that the home page is accessible, logs out, and verifies that the home page is no longer accessible.
    @Test
    public void createNewUser() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        // Navigate to sign up page and sign test user up
        driver.get(signupUrl);
        SignUpPage signUpPage = new SignUpPage(driver);
        signUpPage.SignUp(testUser.lastName(), testUser.firstName(), testUser.username(), testUser.password());
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));

        // Ensure continuing on the signup page directs us to login
        String currentPageUrl = driver.getCurrentUrl();
        Assertions.assertEquals(currentPageUrl, loginUrl);
        // Log test user in
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(testUser.username, testUser.password);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));

        // Ensure logging in goes to the home page
        currentPageUrl = driver.getCurrentUrl();
        Assertions.assertEquals(currentPageUrl, homeUrl);

        // Click the logout button on the home page
        HomePage homePage = new HomePage(driver);
        homePage.logOut();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));

        // Ensure we are back at the login page and that the logout message is visible
        currentPageUrl = driver.getCurrentUrl();
        Assertions.assertTrue(currentPageUrl.contains(loginUrl));
        Assertions.assertTrue(loginPage.logoutMessageIsDisplayed());

        // Ensure the home page is no longer accessible
        Assertions.assertTrue(navigationTest(driver, homeUrl, loginUrl));
    }

    @Test
    public void notes(){
        createNote();
        editNote();
        deleteNote();
    }

    // Test 2.1
    // Write a test that creates a note, and verifies it is displayed.
    public void createNote() {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        String noteTitle = "Test Title: " + port;
        String noteDescription = "Test Description: " + port;
        LoginPage loginPage = new LoginPage(driver);
        HomePage homePage = new HomePage(driver);
        ResultPage resultPage = new ResultPage(driver);
        driver.get(loginUrl);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        loginPage.login(testUser.username(), testUser.password());
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        homePage.createNote(wait, noteTitle, noteDescription);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        resultPage.continueHome();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        Assertions.assertTrue(homePage.noteExists(wait, noteTitle, noteDescription));
    }

    // Test 2.2
    // Write a test that updates a note, and verifies it is displayed.
    public void editNote() {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        String noteTitle = "Test Title: " + port;
        String noteDescription = "Updated Test Description: " + port;
        LoginPage loginPage = new LoginPage(driver);
        HomePage homePage = new HomePage(driver);
        ResultPage resultPage = new ResultPage(driver);
        driver.get(loginUrl);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        loginPage.login(testUser.username(), testUser.password());
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        homePage.editNote(wait, noteTitle, noteDescription);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        resultPage.continueHome();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        Assertions.assertTrue(homePage.noteExists(wait, noteTitle, noteDescription));
    }

    // Test 2.3
    // Write a test that deletes a note, and verifies it is not displayed.
    public void deleteNote() {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        LoginPage loginPage = new LoginPage(driver);
        HomePage homePage = new HomePage(driver);
        ResultPage resultPage = new ResultPage(driver);
        driver.get(loginUrl);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        loginPage.login(testUser.username(), testUser.password());
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        NotesTab.NoteContent noteContent = homePage.deleteNote(wait);
        Assertions.assertNotNull(noteContent);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        resultPage.continueHome();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        Assertions.assertFalse(homePage.noteExists(wait, noteContent.title(), noteContent.description()));
    }

    @Test
    public void credentials(){
       createCredential();
       editCredential();
       deleteCredential();
    }

    // Test 3.1
    // Write a test that creates a set of credentials, verifies that they are displayed, and verifies that the displayed password is encrypted
    public void createCredential() {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        String url = "example.com:" + port + "/" + Instant.now().getEpochSecond();
        String userName = "test_user_" + port + "_" + Instant.now().getEpochSecond();
        String password = "test_password_" + port;

        LoginPage loginPage = new LoginPage(driver);
        HomePage homePage = new HomePage(driver);
        ResultPage resultPage = new ResultPage(driver);

        driver.get(loginUrl);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        loginPage.login(testUser.username(), testUser.password());
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        homePage.createCredential(wait, url, userName, password);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        resultPage.continueHome();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        Assertions.assertTrue(homePage.credentialExists(wait, url, userName, password));
    }

    // Test 3.2
    // Write a test that views an existing set of credentials, verifies that the viewable password is unencrypted, edits the credentials, and verifies that the changes are displayed
    public void editCredential() {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        String url = "example.com:" + port + "/" + Instant.now().getEpochSecond();
        String userName = "test_user_" + port + "_" + Instant.now().getEpochSecond();
        String password = "test_password_" + port;

        LoginPage loginPage = new LoginPage(driver);
        HomePage homePage = new HomePage(driver);
        ResultPage resultPage = new ResultPage(driver);
        driver.get(loginUrl);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        loginPage.login(testUser.username(), testUser.password());
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        homePage.editCredential(wait, url, userName, password);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        resultPage.continueHome();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        Assertions.assertTrue(homePage.credentialExists(wait, url, userName, password));
    }

    // Test 3.3
    // Write a test that deletes an existing set of credentials and verifies that the credentials are no longer displayed.
    public void deleteCredential() {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        LoginPage loginPage = new LoginPage(driver);
        HomePage homePage = new HomePage(driver);
        ResultPage resultPage = new ResultPage(driver);
        driver.get(loginUrl);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        loginPage.login(testUser.username(), testUser.password());
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        CredentialsTab.CredentialContent credentialContent= homePage.deleteCredential(wait);
        Assertions.assertNotNull(credentialContent);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        resultPage.continueHome();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("container")));
        Assertions.assertFalse(homePage.credentialExists(wait, credentialContent.url(), credentialContent.userName(), credentialContent.password()));
    }

    @Test
    public void getLoginPage() {
        driver.get("http://localhost:" + this.port + "/login");
        Assertions.assertEquals("Login", driver.getTitle());
    }

    /**
     * PLEASE DO NOT DELETE THIS method.
     * Helper method for Udacity-supplied sanity checks.
     **/
    private void doMockSignUp(String firstName, String lastName, String userName, String password) {
        // Create a dummy account for logging in later.

        // Visit the sign-up page.
        WebDriverWait webDriverWait = new WebDriverWait(driver, Duration.ofSeconds(2));
        driver.get("http://localhost:" + this.port + "/signup");
        webDriverWait.until(ExpectedConditions.titleContains("Sign Up"));

        // Fill out credentials
        webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inputFirstName")));
        WebElement inputFirstName = driver.findElement(By.id("inputFirstName"));
        inputFirstName.click();
        inputFirstName.sendKeys(firstName);

        webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inputLastName")));
        WebElement inputLastName = driver.findElement(By.id("inputLastName"));
        inputLastName.click();
        inputLastName.sendKeys(lastName);

        webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inputUsername")));
        WebElement inputUsername = driver.findElement(By.id("inputUsername"));
        inputUsername.click();
        inputUsername.sendKeys(userName);

        webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inputPassword")));
        WebElement inputPassword = driver.findElement(By.id("inputPassword"));
        inputPassword.click();
        inputPassword.sendKeys(password);

        // Attempt to sign up.
        webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("buttonSignUp")));
        WebElement buttonSignUp = driver.findElement(By.id("buttonSignUp"));
        buttonSignUp.click();

        // Roy S.: This test was failing intermittently. Adding the wait to hopefully make the test pass 100% of the time.
        webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("success-msg")));
		/* Check that the sign up was successful.
		// You may have to modify the element "success-msg" and the sign-up 
		// success message below depending on the rest of your code.
		*/
        Assertions.assertTrue(driver.findElement(By.id("success-msg")).getText().contains("You successfully signed up!"));
    }


    /**
     * PLEASE DO NOT DELETE THIS method.
     * Helper method for Udacity-supplied sanity checks.
     **/
    private void doLogIn(String userName, String password) {
        // Log in to our dummy account.
        driver.get("http://localhost:" + this.port + "/login");
        WebDriverWait webDriverWait = new WebDriverWait(driver, Duration.ofSeconds(2));

        webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inputUsername")));
        WebElement loginUserName = driver.findElement(By.id("inputUsername"));
        loginUserName.click();
        loginUserName.sendKeys(userName);

        webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inputPassword")));
        WebElement loginPassword = driver.findElement(By.id("inputPassword"));
        loginPassword.click();
        loginPassword.sendKeys(password);

        webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("login-button")));
        WebElement loginButton = driver.findElement(By.id("login-button"));
        loginButton.click();

        webDriverWait.until(ExpectedConditions.titleContains("Home"));

    }

    /**
     * PLEASE DO NOT DELETE THIS TEST. You may modify this test to work with the
     * rest of your code.
     * This test is provided by Udacity to perform some basic sanity testing of
     * your code to ensure that it meets certain rubric criteria.
     * <p>
     * If this test is failing, please ensure that you are handling redirecting users
     * back to the login page after a succesful sign up.
     * Read more about the requirement in the rubric:
     * https://review.udacity.com/#!/rubrics/2724/view
     */
    @Test
    public void testRedirection() {
        // Create a test account
        doMockSignUp("Redirection", "Test", "RT", "123");

        // Check if we have been redirected to the log in page.
        Assertions.assertEquals("http://localhost:" + this.port + "/login", driver.getCurrentUrl());
    }

    /**
     * PLEASE DO NOT DELETE THIS TEST. You may modify this test to work with the
     * rest of your code.
     * This test is provided by Udacity to perform some basic sanity testing of
     * your code to ensure that it meets certain rubric criteria.
     * <p>
     * If this test is failing, please ensure that you are handling bad URLs
     * gracefully, for example with a custom error page.
     * <p>
     * Read more about custom error pages at:
     * https://attacomsian.com/blog/spring-boot-custom-error-page#displaying-custom-error-page
     */
    @Test
    public void testBadUrl() {
        // Create a test account
        doMockSignUp("URL", "Test", "UT", "123");
        doLogIn("UT", "123");

        // Try to access a random made-up URL.
        driver.get("http://localhost:" + this.port + "/some-random-page");
        Assertions.assertFalse(driver.getPageSource().contains("Whitelabel Error Page"));
    }


    /**
     * PLEASE DO NOT DELETE THIS TEST. You may modify this test to work with the
     * rest of your code.
     * This test is provided by Udacity to perform some basic sanity testing of
     * your code to ensure that it meets certain rubric criteria.
     * <p>
     * If this test is failing, please ensure that you are handling uploading large files (>1MB),
     * gracefully in your code.
     * <p>
     * Read more about file size limits here:
     * https://spring.io/guides/gs/uploading-files/ under the "Tuning File Upload Limits" section.
     */
    @Test
    public void testLargeUpload() {
        // Create a test account
        doMockSignUp("Large File", "Test", "LFT", "123");
        doLogIn("LFT", "123");

        // Try to upload an arbitrary large file
        WebDriverWait webDriverWait = new WebDriverWait(driver, Duration.ofSeconds(2));
        String fileName = "upload5m.zip";

        webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("fileUpload")));
        WebElement fileSelectButton = driver.findElement(By.id("fileUpload"));
        fileSelectButton.sendKeys(new File(fileName).getAbsolutePath());

        WebElement uploadButton = driver.findElement(By.id("uploadButton"));
        uploadButton.click();
        try {
            webDriverWait.until(ExpectedConditions.presenceOfElementLocated(By.id("success")));
        } catch (org.openqa.selenium.TimeoutException e) {
            System.out.println("Large File upload failed");
        }
        Assertions.assertFalse(driver.getPageSource().contains("HTTP Status 403 – Forbidden"));

    }


}
