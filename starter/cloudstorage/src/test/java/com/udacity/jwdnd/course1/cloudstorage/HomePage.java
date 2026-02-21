package com.udacity.jwdnd.course1.cloudstorage;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;

public class HomePage {

    private enum Tab {
        Files,
        Notes,
        Credentials
    }

    private final NotesTab notesTab;
    private final CredentialsTab credentialsTab;

    @FindBy(id = "button-logout")
    private WebElement logoutButton;

    @FindBy(id = "nav-files-tab")
    private WebElement anchorFilesTab;

    @FindBy(id = "nav-notes-tab")
    private WebElement anchorNotesTab;

    @FindBy(id = "nav-credentials-tab")
    private WebElement anchorCredentialsTab;


    public HomePage(WebDriver driver) {
        PageFactory.initElements(driver, this);
        this.notesTab = new NotesTab(driver);
        this.credentialsTab = new CredentialsTab(driver);
    }

    public void logOut() {
        logoutButton.click();
    }

    private void NavigateToTab(Tab tab) {
        WebElement tabElement = null;
        switch (tab) {
            case Files:
                tabElement = anchorFilesTab;
                break;
            case Notes:
                tabElement = anchorNotesTab;
                break;
            case Credentials:
                tabElement = anchorCredentialsTab;
                break;
            default:
                break;
        }
        if (tabElement != null && tabElement.getAttribute("aria-selected").equals("false")) {
            tabElement.click();
        }
    }

    public void createNote(WebDriverWait wait,String title, String content) {
        NavigateToTab(HomePage.Tab.Notes);
        notesTab.createNote(wait, title, content);
    }

    public boolean noteExists(WebDriverWait wait, String title, String description) {
        NavigateToTab(HomePage.Tab.Notes);
        return notesTab.noteExists(wait, title, description);
    }

    public void editNote(WebDriverWait wait, String title, String content) {
        NavigateToTab(HomePage.Tab.Notes);
        notesTab.editNote(wait, title, content);
    }

    public NotesTab.NoteContent deleteNote(WebDriverWait wait) {
        NavigateToTab(HomePage.Tab.Notes);
        return this.notesTab.deleteNote(wait);
    }

    public void createCredential(WebDriverWait wait,String url, String userName, String password) {
        NavigateToTab(Tab.Credentials);
        credentialsTab.createCredential(wait, url, userName, password);
    }

    public boolean credentialExists(WebDriverWait wait, String url, String userName, String password) {
        NavigateToTab(Tab.Credentials);
        return credentialsTab.credentialExists(wait, url,userName, password);
    }

    public void editCredential(WebDriverWait wait, String url, String userName, String password) {
        NavigateToTab(Tab.Credentials);
        credentialsTab.editCredential(wait, url, userName, password);
    }

    public CredentialsTab.CredentialContent deleteCredential(WebDriverWait wait) {
        NavigateToTab(Tab.Credentials);
        return this.credentialsTab.deleteCredential(wait);
    }
}
