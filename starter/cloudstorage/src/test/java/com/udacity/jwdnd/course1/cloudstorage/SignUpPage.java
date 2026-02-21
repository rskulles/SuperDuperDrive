package com.udacity.jwdnd.course1.cloudstorage;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class SignUpPage {
    @FindBy(id="inputLastName")
    private WebElement lastName;

    @FindBy(id="inputFirstName")
    private WebElement firstName;

    @FindBy(id="inputUsername")
    private WebElement userName;

    @FindBy(id="inputPassword")
    private WebElement password;

    @FindBy(id="buttonSignUp")
    private WebElement signUpButton;

    @FindBy(id="success-msg")
    private WebElement successMsg;

    @FindBy(css="#success-msg>a")
    private WebElement continueLink;

    public SignUpPage(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    public void SignUp(String lastName, String firstName, String userName, String password) {
        this.lastName.sendKeys(lastName);
        this.firstName.sendKeys(firstName);
        this.userName.sendKeys(userName);
        this.password.sendKeys(password);
        this.signUpButton.click();
    }

    public void Continue() {
        if(successMsg.isDisplayed()) {
            continueLink.click();
        }
    }
}
