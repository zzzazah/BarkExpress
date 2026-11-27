package com.barkexpress.input;

import java.awt.event.ActionEvent;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

public class KeyInputHandler {
    private final Set<String> activeActions = new HashSet<>();
    private final Set<String> justPressedActions = new HashSet<>();

    public void bindTo(JComponent component) {
        InputMap inputMap = component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = component.getActionMap();

        registerKey(inputMap, actionMap, "W", "MOVE_FORWARD");
        registerKey(inputMap, actionMap, "A", "MOVE_LEFT");
        registerKey(inputMap, actionMap, "S", "MOVE_BACKWARD");
        registerKey(inputMap, actionMap, "D", "MOVE_RIGHT");
        registerKey(inputMap, actionMap, "E", "INTERACT");
        registerKey(inputMap, actionMap, "ESCAPE", "PAUSE");
    }

    private void registerKey(InputMap inputMap, ActionMap actionMap, String keyName, String actionName) {
        String pressKey = actionName + "_PRESSED";
        String releaseKey = actionName + "_RELEASED";

        inputMap.put(KeyStroke.getKeyStroke("pressed " + keyName), pressKey);
        inputMap.put(KeyStroke.getKeyStroke("released " + keyName), releaseKey);

        actionMap.put(pressKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!activeActions.contains(actionName)) {
                    justPressedActions.add(actionName);
                }
                activeActions.add(actionName);
            }
        });

        actionMap.put(releaseKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                activeActions.remove(actionName);
            }
        });
    }

    public boolean isHeld(String actionName) {
        return activeActions.contains(actionName);
    }

    public boolean consumeJustPressed(String actionName) {
        return justPressedActions.remove(actionName);
    }

    public Set<String> getActiveActions() {
        return Collections.unmodifiableSet(activeActions);
    }
}