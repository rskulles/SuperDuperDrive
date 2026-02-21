package com.udacity.jwdnd.course1.cloudstorage;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class CredentialsTab {
    public record CredentialContent(String url, String userName, String password) {
    }

    @FindBy(id = "btn-new-credential")
    private WebElement buttonNewCredential;

    @FindBy(id = "credentialTable")
    private WebElement tableCredentials;

    @FindBy(id = "credentialModal")
    private WebElement divCredentialModal;

    @FindBy(id = "credential-url")
    private WebElement inputCredentialUrl;

    @FindBy(id = "credential-username")
    private WebElement inputCredentialUserName;

    @FindBy(id = "credential-password")
    private WebElement inputCredentialPassword;

    @FindBy(id = "credential-form")
    private WebElement formCredential;

    CredentialsTab(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    public void createCredential(WebDriverWait wait, String url, String userName, String password) {
        wait.until(ExpectedConditions.visibilityOf(buttonNewCredential));
        buttonNewCredential.click();
        wait.until(ExpectedConditions.visibilityOf(divCredentialModal));
        inputCredentialUrl.sendKeys(url);
        inputCredentialUserName.sendKeys(userName);
        inputCredentialPassword.sendKeys(password);
        formCredential.submit();
    }

    private List<WebElement> getCredentials() {
        return tableCredentials.findElements(By.xpath("tbody/tr"));
    }

    private CredentialContent getCredentialContentFromRow(WebElement row) {
        WebElement urlElement = row.findElement(By.xpath("th"));
        WebElement userNameElement = row.findElement(By.xpath("td[2]"));
        WebElement passwordElement= row.findElement(By.xpath("td[3]"));
        return new CredentialContent(urlElement.getText(),userNameElement.getText(),passwordElement.getText());
    }

    public boolean credentialExists(WebDriverWait wait, String url, String userName, String password) {
        boolean credentialExists = false;
        wait.until(ExpectedConditions.visibilityOf(tableCredentials));
        List<WebElement> rows = getCredentials();
        if (rows != null && !rows.isEmpty()) {
            for (WebElement row : rows) {
                CredentialContent credentialContent = getCredentialContentFromRow(row);
                // Everything should equal except the password
                // If the password is equal that means the clear text password is immediately visible, which is incorrect
                if (credentialContent.url.equals(url)
                        && credentialContent.userName.equals(userName)
                        && !credentialContent.password.equals(password)) {
                    credentialExists= true;
                    break;
                }
            }
        }

        return credentialExists;
    }

    public void editCredential(WebDriverWait wait, String url, String userName, String password) {
        wait.until(ExpectedConditions.visibilityOf(tableCredentials));
        List<WebElement> rows = getCredentials();
        if (rows != null && !rows.isEmpty()) {
            var firstRow = rows.getFirst();
            var editButton = firstRow.findElement(By.xpath("td[1]/button"));
            editButton.click();
        }
        wait.until(ExpectedConditions.visibilityOf(divCredentialModal));
        inputCredentialUrl.clear();
        inputCredentialUserName.clear();
        inputCredentialPassword.clear();
        inputCredentialUrl.sendKeys(url);
        inputCredentialUserName.sendKeys(userName);
        inputCredentialPassword.sendKeys(password);
        formCredential.submit();
    }

    public CredentialContent deleteCredential(WebDriverWait wait) {
        CredentialContent credentialContent = null;
        wait.until(ExpectedConditions.visibilityOf(tableCredentials));
        List<WebElement> rows = getCredentials();
        if (rows != null && !rows.isEmpty()) {
            var firstRow = rows.getFirst();
            credentialContent = getCredentialContentFromRow(firstRow);
            var deleteAnchor = firstRow.findElement(By.xpath("td[1]/a"));
            deleteAnchor.click();
        }
        return credentialContent;
    }
}
