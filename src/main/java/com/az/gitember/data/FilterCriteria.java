package com.az.gitember.data;

import com.fasterxml.jackson.annotation.JsonAutoDetect;

import java.util.Date;

@JsonAutoDetect(
        fieldVisibility = JsonAutoDetect.Visibility.ANY,
        getterVisibility = JsonAutoDetect.Visibility.NONE,
        setterVisibility = JsonAutoDetect.Visibility.NONE,
        creatorVisibility = JsonAutoDetect.Visibility.NONE
)
public class FilterCriteria {

    private String name;
    private String dateFrom;
    private String dateTo;
    private String author;
    private String filePath;
    private String messageRegex;
    private boolean regexEnabled;

    public FilterCriteria() {
        this.name = "";
        this.dateFrom = "";
        this.dateTo = "";
        this.author = "";
        this.filePath = "";
        this.messageRegex = "";
        this.regexEnabled = false;
    }

    public boolean isEmpty() {
        return (dateFrom == null || dateFrom.isBlank())
                && (dateTo == null || dateTo.isBlank())
                && (author == null || author.isBlank())
                && (filePath == null || filePath.isBlank())
                && (messageRegex == null || messageRegex.isBlank());
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDateFrom() {
        return dateFrom;
    }

    public void setDateFrom(String dateFrom) {
        this.dateFrom = dateFrom;
    }

    public String getDateTo() {
        return dateTo;
    }

    public void setDateTo(String dateTo) {
        this.dateTo = dateTo;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getMessageRegex() {
        return messageRegex;
    }

    public void setMessageRegex(String messageRegex) {
        this.messageRegex = messageRegex;
    }

    public boolean isRegexEnabled() {
        return regexEnabled;
    }

    public void setRegexEnabled(boolean regexEnabled) {
        this.regexEnabled = regexEnabled;
    }

    @Override
    public String toString() {
        return name != null && !name.isBlank() ? name : "Unnamed filter";
    }
}
