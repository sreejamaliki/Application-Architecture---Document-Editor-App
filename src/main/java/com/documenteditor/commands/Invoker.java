package com.documenteditor.commands;

public class Invoker {
    private CommandHistory history;

    public Invoker() {
        this.history = new CommandHistory();
    }

    public void executeCommand(Command command) {
        history.executeCommand(command);
    }

    public void undo() {
        history.undo();
    }

    public void redo() {
        history.redo();
    }

    public boolean canUndo() {
        return history.canUndo();
    }

    public boolean canRedo() {
        return history.canRedo();
    }

    public CommandHistory getHistory() {
        return history;
    }
}