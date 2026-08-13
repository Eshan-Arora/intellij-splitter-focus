package com.splitterfocus;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowAnchor;
import com.intellij.openapi.wm.ToolWindowManager;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Toggles IntelliJ's bottom-anchored tool windows as one conceptual panel.
 *
 * When the bottom area is visible, all visible bottom tool windows are hidden.
 * When it is hidden, the last bottom tool window closed by this action is
 * restored. Terminal is the initial fallback, followed by the first available
 * bottom tool window.
 */
public class ToggleBottomToolWindowAction extends AnAction {
    private static final String LAST_BOTTOM_TOOL_WINDOW_KEY =
            "com.splitterfocus.lastBottomToolWindow";
    private static final String TERMINAL_TOOL_WINDOW_ID = "Terminal";

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        if (project == null) return;

        ToolWindowManager manager = ToolWindowManager.getInstance(project);
        List<ToolWindow> bottomWindows = bottomWindows(manager);
        if (bottomWindows.isEmpty()) return;

        List<ToolWindow> visibleBottomWindows = bottomWindows.stream()
                .filter(ToolWindow::isVisible)
                .toList();

        if (!visibleBottomWindows.isEmpty()) {
            rememberPreferredWindow(project, manager, visibleBottomWindows);
            visibleBottomWindows.forEach(window -> window.hide(null));
            return;
        }

        ToolWindow window = rememberedWindow(project, manager);
        if (!isAvailableBottomWindow(window)) {
            window = manager.getToolWindow(TERMINAL_TOOL_WINDOW_ID);
        }
        if (!isAvailableBottomWindow(window)) {
            window = bottomWindows.stream()
                    .filter(ToolWindow::isAvailable)
                    .findFirst()
                    .orElse(null);
        }
        if (window != null) window.activate(null);
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        e.getPresentation().setEnabled(e.getProject() != null);
    }

    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }

    private List<ToolWindow> bottomWindows(ToolWindowManager manager) {
        List<ToolWindow> result = new ArrayList<>();
        for (String id : manager.getToolWindowIds()) {
            ToolWindow window = manager.getToolWindow(id);
            if (window != null && window.getAnchor() == ToolWindowAnchor.BOTTOM) {
                result.add(window);
            }
        }
        return result;
    }

    private void rememberPreferredWindow(
            Project project,
            ToolWindowManager manager,
            List<ToolWindow> visibleBottomWindows
    ) {
        String activeId = manager.getActiveToolWindowId();
        ToolWindow preferred = activeId == null ? null : manager.getToolWindow(activeId);
        if (preferred == null || !visibleBottomWindows.contains(preferred)) {
            preferred = visibleBottomWindows.get(0);
        }
        PropertiesComponent.getInstance(project)
                .setValue(LAST_BOTTOM_TOOL_WINDOW_KEY, preferred.getId());
    }

    private ToolWindow rememberedWindow(Project project, ToolWindowManager manager) {
        String id = PropertiesComponent.getInstance(project)
                .getValue(LAST_BOTTOM_TOOL_WINDOW_KEY);
        return id == null ? null : manager.getToolWindow(id);
    }

    private boolean isAvailableBottomWindow(ToolWindow window) {
        return window != null
                && window.getAnchor() == ToolWindowAnchor.BOTTOM
                && window.isAvailable();
    }
}
