package com.udacity.jwdnd.course1.cloudstorage;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class ResultPage {
    @FindBy(id="success-continue")
    private WebElement anchorSuccessContinue;

    @FindBy(id="error-continue")
    private WebElement anchorErrorContinue;

    @FindBy(id="error-message-continue")
    private WebElement anchorErrorMessageContinue;

    ResultPage(WebDriver driver) {
        PageFactory.initElements(driver,this);
    }

    public void continueHome() {
        if( anchorSuccessContinue!= null && anchorSuccessContinue.isDisplayed()) {
            anchorSuccessContinue.click();
        }else if(anchorErrorContinue!=null && anchorErrorContinue.isDisplayed()) {
            anchorErrorContinue.click();
        }else if(anchorErrorMessageContinue!=null && anchorErrorMessageContinue.isDisplayed()) {
            anchorErrorMessageContinue.click();
        }
    }
}
