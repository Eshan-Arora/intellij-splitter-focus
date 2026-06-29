package com.splitterfocus;

import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.fileEditor.ex.FileEditorManagerEx;
import com.intellij.openapi.fileEditor.impl.EditorWindow;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

import javax.swing.JComponent;
import javax.swing.SwingConstants;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Focuses the Nth editor split pane, 1-indexed, like VS Code's "Focus Nth Editor Group".
 *
 * One class backs all of FocusSplitter1..FocusSplitter9: each is registered separately in
 * plugin.xml, so {@link ActionManager#getId} returns this instance's own id, from which we
 * read the target index. Splits are ordered spatially (left-to-right, then top-to-bottom) so
 * index 1 is always the leftmost pane regardless of creation order. If the target index is
 * one past the last pane, the last pane is split to create it (VS-Code-style auto-create).
 */
public class FocusSplitterAction extends AnAction {

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        if (project == null) return;

        int target = indexFromId();
        if (target < 1) return;

        FileEditorManagerEx mgr = FileEditorManagerEx.getInstanceEx(project);
        List<EditorWindow> ordered = orderedWindows(mgr);
        if (ordered.isEmpty()) return;

        if (target <= ordered.size()) {
            ordered.get(target - 1).setAsCurrentWindow(true);
        } else if (target == ordered.size() + 1) {
            // VS-Code-like: pressing the next index splits to create that pane.
            EditorWindow last = ordered.get(ordered.size() - 1);
            EditorWindow created = last.split(SwingConstants.VERTICAL, true, null, true);
            if (created != null) created.setAsCurrentWindow(true);
        }
        // target further beyond existing+1: no-op (nothing sensible to focus/create).
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        e.getPresentation().setEnabled(e.getProject() != null);
    }

    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }

    private int indexFromId() {
        String id = ActionManager.getInstance().getId(this);
        if (id == null) return -1;
        String digits = id.replaceAll("\\D+", "");
        if (digits.isEmpty()) return -1;
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private List<EditorWindow> orderedWindows(FileEditorManagerEx mgr) {
        EditorWindow[] windows = mgr.getSplitters().getWindows();
        List<EditorWindow> list = new ArrayList<>(Arrays.asList(windows));
        list.sort((a, b) -> {
            Point pa = locationOf(a);
            Point pb = locationOf(b);
            if (pa == null || pb == null) return 0;
            if (pa.x != pb.x) return Integer.compare(pa.x, pb.x);
            return Integer.compare(pa.y, pb.y);
        });
        return list;
    }

    private Point locationOf(EditorWindow w) {
        try {
            JComponent c = w.getTabbedPane().getComponent();
            if (c != null && c.isShowing()) {
                return c.getLocationOnScreen();
            }
        } catch (Exception ignored) {
            // window not realized yet; leave it unsorted
        }
        return null;
    }
}
