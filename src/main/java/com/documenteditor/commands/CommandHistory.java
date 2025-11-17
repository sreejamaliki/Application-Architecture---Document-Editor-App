package com.documenteditor.commands;

import java.util.Stack;
import com.documenteditor.singleton.Logger;

public class CommandHistory {
    private Stack<Command> undoStack;
    private Stack<Command> redoStack;
    private Logger logger;

    public CommandHistory() {
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
        this.logger = Logger.getInstance();
    }

    public void executeCommand(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear();
        logger.log("Command executed: " + command.getDescription());
    }

    public void undo() {
        if (!undoStack.isEmpty()) {
            Command command = undoStack.pop();
            command.undo();
            redoStack.push(command);
            logger.log("Undo performed: " + command.getDescription());
        }
    }

    public void redo() {
        if (!redoStack.isEmpty()) {
            Command command = redoStack.pop();
            command.execute();
            undoStack.push(command);
            logger.log("Redo performed: " + command.getDescription());
        }
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public int getUndoSize() {
        return undoStack.size();
    }

    public int getRedoSize() {
        return redoStack.size();
    }
}