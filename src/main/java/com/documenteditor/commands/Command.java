package com.documenteditor.commands;

public interface Command {
    void execute();
    void undo();
    String getDescription();
}