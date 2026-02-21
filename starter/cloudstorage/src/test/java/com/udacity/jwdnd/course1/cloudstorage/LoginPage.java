package com.udacity.jwdnd.course1.cloudstorage;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class LoginPage {
    @FindBy(id="inputUsername")
    private WebElement userName;

    @FindBy(id="inputPassword")
    private WebElement password;

    @FindBy(id="login-button")
    private WebElement loginButton;

    @FindBy(id="logout-message")
    private WebElement logoutMessage;

    public LoginPage(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    public void login(String username, String password) {
        this.userName.sendKeys(username);
        this.password.sendKeys(password);
        this.loginButton.click();
    }

    public boolean logoutMessageIsDisplayed(){
        return logoutMessage.isDisplayed();
    }
}
