package com.udacity.jwdnd.course1.cloudstorage;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.util.List;

public class NotesTab {
    public record NoteContent(String title, String description) {}

    @FindBy(id = "btn-new-note")
    private WebElement buttonNewNote;

    @FindBy(id = "userTable")
    private WebElement tableNotes;

    @FindBy(id = "noteModal")
    private WebElement divNoteModal;

    @FindBy(id = "note-title")
    private WebElement inputNoteTitle;

    @FindBy(id = "note-description")
    private WebElement textAreaNoteDescription;

    @FindBy(id = "note-form")
    private WebElement formNote;

    NotesTab(WebDriver driver) {
        PageFactory.initElements(driver, this);
    }

    public void createNote(WebDriverWait wait, String title, String description) {
        wait.until(ExpectedConditions.visibilityOf(buttonNewNote));
        buttonNewNote.click();
        wait.until(ExpectedConditions.visibilityOf(divNoteModal));
        inputNoteTitle.sendKeys(title);
        textAreaNoteDescription.sendKeys(description);
        formNote.submit();
    }

    private List<WebElement> getNotes() {
        return tableNotes.findElements(By.xpath("tbody/tr"));
    }

    private NoteContent getNoteContentFromRow(WebElement row) {
        var titleElement = row.findElement(By.xpath("th"));
        var descriptionElement = row.findElement(By.xpath("td[2]"));
        var currentTitle = titleElement.getText();
        var currentDescription = descriptionElement.getText();
        return new NoteContent(currentTitle, currentDescription);
    }

    public boolean noteExists(WebDriverWait wait, String title, String description) {
        boolean noteExists = false;
        wait.until(ExpectedConditions.visibilityOf(tableNotes));
        List<WebElement> rows = getNotes();
        if (rows != null && !rows.isEmpty()) {
            for (WebElement row : rows) {
                NoteContent noteContent= getNoteContentFromRow(row);
                if (noteContent.title.equals(title) && noteContent.description.equals(description)) {
                    noteExists = true;
                    break;
                }
            }
        }
        return noteExists;
    }

    public void editNote(WebDriverWait wait, String title, String description) {
        wait.until(ExpectedConditions.visibilityOf(tableNotes));
        List<WebElement> rows = getNotes();
        if (rows != null && !rows.isEmpty()) {
            var firstRow = rows.getFirst();
            var editButton = firstRow.findElement(By.xpath("td[1]/button"));
            editButton.click();
        }
        wait.until(ExpectedConditions.visibilityOf(divNoteModal));
        inputNoteTitle.clear();
        inputNoteTitle.sendKeys(title);
        textAreaNoteDescription.clear();
        textAreaNoteDescription.sendKeys(description);
        formNote.submit();
    }

    public NoteContent deleteNote(WebDriverWait wait) {
        NoteContent noteContent= null;
        wait.until(ExpectedConditions.visibilityOf(tableNotes));
        List<WebElement> rows = getNotes();
        if (rows != null && !rows.isEmpty()) {
            var firstRow = rows.getFirst();
            noteContent = getNoteContentFromRow(firstRow);
            var deleteAnchor = firstRow.findElement(By.xpath("td[1]/a"));
            deleteAnchor.click();
        }
        return noteContent;
    }
}
