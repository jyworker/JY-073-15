package com.az.gitember.ui;

import com.az.gitember.data.FilterCriteria;
import com.az.gitember.data.Settings;
import com.az.gitember.service.Context;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AdvancedSearchPanel extends JPanel {

    private final JFormattedTextField dateFromField;
    private final JFormattedTextField dateToField;
    private final JTextField authorField;
    private final JTextField filePathField;
    private final JTextField messageRegexField;
    private final JCheckBox regexEnabledCheckBox;

    private final JComboBox<FilterCriteria> bookmarksCombo;
    private final DefaultComboBoxModel<FilterCriteria> bookmarksModel;

    private final JButton applyButton;
    private final JButton clearButton;
    private final JButton saveBookmarkButton;
    private final JButton deleteBookmarkButton;
    private final JButton toggleButton;

    private final JToolBar toolbar;
    private final JPanel filterPanel;
    private boolean expanded = true;

    private FilterCriteria appliedCriteria = new FilterCriteria();
    private final List<FilterListener> listeners = new ArrayList<>();

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    private static final DateTimeFormatter LOCAL_DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public interface FilterListener {
        void onFilterApplied(FilterCriteria criteria);
        void onFilterCleared();
    }

    public AdvancedSearchPanel() {
        setLayout(new BorderLayout());
        setBorder(new TitledBorder(new EmptyBorder(2, 2, 2, 2), "Advanced Search & Filters"));

        toolbar = new JToolBar();
        toolbar.setFloatable(false);
        toolbar.setBorder(new EmptyBorder(2, 4, 2, 4));

        toggleButton = createIconButton(FontAwesomeSolid.CARET_UP, "Collapse/Expand filters");
        toggleButton.addActionListener(e -> toggleExpanded());
        toolbar.add(toggleButton);
        toolbar.addSeparator();

        toolbar.add(new JLabel("Bookmark:"));
        bookmarksModel = new DefaultComboBoxModel<>();
        bookmarksCombo = new JComboBox<>(bookmarksModel);
        bookmarksCombo.setPrototypeDisplayValue(new FilterCriteriaWithLength());
        bookmarksCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof FilterCriteria fc) {
                    String name = fc.getName();
                    if (name == null || name.isBlank()) {
                        name = describeCriteria(fc);
                    }
                    setText(name);
                }
                return this;
            }
        });
        bookmarksCombo.addActionListener(e -> {
            Object sel = bookmarksCombo.getSelectedItem();
            if (sel instanceof FilterCriteria fc && bookmarksCombo.getSelectedIndex() >= 0) {
                populateFromCriteria(fc);
            }
        });
        toolbar.add(bookmarksCombo);

        saveBookmarkButton = createIconButton(FontAwesomeSolid.SAVE, "Save current filter as bookmark");
        saveBookmarkButton.addActionListener(e -> saveCurrentAsBookmark());
        toolbar.add(saveBookmarkButton);

        deleteBookmarkButton = createIconButton(FontAwesomeSolid.TRASH, "Delete selected bookmark");
        deleteBookmarkButton.addActionListener(e -> deleteSelectedBookmark());
        toolbar.add(deleteBookmarkButton);

        add(toolbar, BorderLayout.NORTH);

        filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setBorder(new EmptyBorder(6, 8, 6, 8));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 4, 2, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        filterPanel.add(new JLabel("Date from (yyyy-MM-dd):"), gbc);

        dateFromField = createDateField();
        gbc.gridx = 1;
        gbc.weightx = 1;
        filterPanel.add(dateFromField, gbc);

        JButton todayFromBtn = createIconButton(FontAwesomeSolid.CALENDAR, "Set to today");
        todayFromBtn.addActionListener(e -> dateFromField.setText(DATE_FORMAT.format(new Date())));
        gbc.gridx = 2;
        gbc.weightx = 0;
        filterPanel.add(todayFromBtn, gbc);

        gbc.gridx = 3;
        gbc.weightx = 0;
        filterPanel.add(new JLabel("Date to (yyyy-MM-dd):"), gbc);

        dateToField = createDateField();
        gbc.gridx = 4;
        gbc.weightx = 1;
        filterPanel.add(dateToField, gbc);

        JButton todayToBtn = createIconButton(FontAwesomeSolid.CALENDAR, "Set to today");
        todayToBtn.addActionListener(e -> dateToField.setText(DATE_FORMAT.format(new Date())));
        gbc.gridx = 5;
        gbc.weightx = 0;
        filterPanel.add(todayToBtn, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        filterPanel.add(new JLabel("Author (name or email):"), gbc);

        authorField = new JTextField(20);
        authorField.setToolTipText("Substring match in author name or email");
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        filterPanel.add(authorField, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 3;
        gbc.weightx = 0;
        filterPanel.add(new JLabel("File path:"), gbc);

        filePathField = new JTextField(20);
        filePathField.setToolTipText("Substring match in any changed file path");
        gbc.gridx = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        filterPanel.add(filePathField, gbc);
        gbc.gridwidth = 1;

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        filterPanel.add(new JLabel("Commit message:"), gbc);

        messageRegexField = new JTextField(30);
        messageRegexField.setToolTipText("Search text or regex pattern in commit message");
        gbc.gridx = 1;
        gbc.gridwidth = 4;
        gbc.weightx = 1;
        filterPanel.add(messageRegexField, gbc);
        gbc.gridwidth = 1;

        regexEnabledCheckBox = new JCheckBox("Use regex");
        regexEnabledCheckBox.setToolTipText("Treat message field as regular expression");
        gbc.gridx = 5;
        gbc.weightx = 0;
        filterPanel.add(regexEnabledCheckBox, gbc);

        row++;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        applyButton = new JButton("Apply Filter");
        applyButton.setIcon(com.az.gitember.ui.misc.Util.themeAwareIcon(FontAwesomeSolid.SEARCH, 14));
        applyButton.addActionListener(e -> fireFilterApplied());
        buttonPanel.add(applyButton);

        clearButton = new JButton("Clear");
        clearButton.setIcon(com.az.gitember.ui.misc.Util.themeAwareIcon(FontAwesomeSolid.TIMES, 14));
        clearButton.addActionListener(e -> clearFieldsAndFire());
        buttonPanel.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 6;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        filterPanel.add(buttonPanel, gbc);

        add(filterPanel, BorderLayout.CENTER);

        JPanel presetPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        presetPanel.setBorder(new EmptyBorder(0, 8, 0, 8));
        presetPanel.add(new JLabel("Quick range:"));
        String[] presets = {"Last 7 days", "Last 30 days", "Last 90 days", "This month", "This year"};
        JComboBox<String> presetCombo = new JComboBox<>(presets);
        presetCombo.setToolTipText("Set date range quickly");
        presetCombo.addActionListener(e -> {
            String sel = (String) presetCombo.getSelectedItem();
            if (sel == null) return;
            LocalDate today = LocalDate.now();
            LocalDate from = switch (sel) {
                case "Last 7 days"  -> today.minusDays(7);
                case "Last 30 days" -> today.minusDays(30);
                case "Last 90 days" -> today.minusDays(90);
                case "This month"   -> today.withDayOfMonth(1);
                case "This year"    -> today.withDayOfYear(1);
                default -> today;
            };
            dateFromField.setText(from.format(LOCAL_DATE_FMT));
            dateToField.setText(today.format(LOCAL_DATE_FMT));
        });
        presetPanel.add(presetCombo);
        add(presetPanel, BorderLayout.SOUTH);

        reloadBookmarks();
    }

    private void toggleExpanded() {
        expanded = !expanded;
        filterPanel.setVisible(expanded);
        Icon icon = com.az.gitember.ui.misc.Util.themeAwareIcon(
                expanded ? FontAwesomeSolid.CARET_UP : FontAwesomeSolid.CARET_DOWN, 14);
        toggleButton.setIcon(icon);
        revalidate();
    }

    private JFormattedTextField createDateField() {
        JFormattedTextField field = new JFormattedTextField(DATE_FORMAT);
        field.setColumns(10);
        field.setToolTipText("Date in yyyy-MM-dd format, e.g. 2024-01-31");
        return field;
    }

    private JButton createIconButton(org.kordamp.ikonli.Ikon ikon, String tooltip) {
        JButton btn = new JButton();
        btn.setIcon(com.az.gitember.ui.misc.Util.themeAwareIcon(ikon, 14));
        btn.setToolTipText(tooltip);
        btn.setFocusable(false);
        btn.setPreferredSize(new Dimension(28, 28));
        btn.setMargin(new Insets(2, 2, 2, 2));
        return btn;
    }

    public void addFilterListener(FilterListener listener) {
        listeners.add(listener);
    }

    public void removeFilterListener(FilterListener listener) {
        listeners.remove(listener);
    }

    private void fireFilterApplied() {
        FilterCriteria criteria = collectCriteria();
        appliedCriteria = criteria;
        for (FilterListener l : listeners) {
            l.onFilterApplied(criteria);
        }
    }

    private void fireFilterCleared() {
        appliedCriteria = new FilterCriteria();
        for (FilterListener l : listeners) {
            l.onFilterCleared();
        }
    }

    public FilterCriteria collectCriteria() {
        FilterCriteria fc = new FilterCriteria();
        fc.setDateFrom(normalize(dateFromField.getText()));
        fc.setDateTo(normalize(dateToField.getText()));
        fc.setAuthor(normalize(authorField.getText()));
        fc.setFilePath(normalize(filePathField.getText()));
        String msg = normalize(messageRegexField.getText());
        fc.setMessageRegex(msg);
        fc.setRegexEnabled(regexEnabledCheckBox.isSelected());
        return fc;
    }

    public void populateFromCriteria(FilterCriteria fc) {
        dateFromField.setText(fc.getDateFrom() != null ? fc.getDateFrom() : "");
        dateToField.setText(fc.getDateTo() != null ? fc.getDateTo() : "");
        authorField.setText(fc.getAuthor() != null ? fc.getAuthor() : "");
        filePathField.setText(fc.getFilePath() != null ? fc.getFilePath() : "");
        String msg = fc.getMessageRegex();
        if (msg != null && !msg.isEmpty()) {
            messageRegexField.setText(msg);
            regexEnabledCheckBox.setSelected(fc.isRegexEnabled() || isLikelyRegex(msg));
        } else {
            messageRegexField.setText("");
            regexEnabledCheckBox.setSelected(false);
        }
    }

    private boolean isLikelyRegex(String s) {
        if (s == null || s.isEmpty()) return false;
        String special = ".*+?^$(){}[]|\\[]";
        for (char c : special.toCharArray()) {
            if (s.indexOf(c) >= 0) return true;
        }
        return false;
    }

    private void clearFieldsAndFire() {
        dateFromField.setText("");
        dateToField.setText("");
        authorField.setText("");
        filePathField.setText("");
        messageRegexField.setText("");
        regexEnabledCheckBox.setSelected(false);
        fireFilterCleared();
    }

    public FilterCriteria getAppliedCriteria() {
        return appliedCriteria;
    }

    public boolean isRegexEnabled() {
        return regexEnabledCheckBox.isSelected();
    }

    public String getMessagePattern() {
        return normalize(messageRegexField.getText());
    }

    public String getAuthorPattern() {
        return normalize(authorField.getText());
    }

    public String getFilePathPattern() {
        return normalize(filePathField.getText());
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim();
    }

    private static String describeCriteria(FilterCriteria fc) {
        StringBuilder sb = new StringBuilder();
        boolean any = false;
        if (fc.getDateFrom() != null && !fc.getDateFrom().isBlank()) {
            sb.append("from ").append(fc.getDateFrom());
            any = true;
        }
        if (fc.getDateTo() != null && !fc.getDateTo().isBlank()) {
            if (any) sb.append(", ");
            sb.append("to ").append(fc.getDateTo());
            any = true;
        }
        if (fc.getAuthor() != null && !fc.getAuthor().isBlank()) {
            if (any) sb.append(", ");
            sb.append("author: ").append(fc.getAuthor());
            any = true;
        }
        if (fc.getFilePath() != null && !fc.getFilePath().isBlank()) {
            if (any) sb.append(", ");
            sb.append("path: ").append(fc.getFilePath());
            any = true;
        }
        if (fc.getMessageRegex() != null && !fc.getMessageRegex().isBlank()) {
            if (any) sb.append(", ");
            sb.append("msg: ").append(fc.getMessageRegex());
        }
        return sb.isEmpty() ? "(empty)" : sb.toString();
    }

    private void saveCurrentAsBookmark() {
        FilterCriteria current = collectCriteria();
        if (current.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No filter criteria set. Set at least one field before saving.",
                    "Save Bookmark", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String name = JOptionPane.showInputDialog(this,
                "Name for this filter bookmark:",
                "Save Filter Bookmark",
                JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.isBlank()) return;
        current.setName(name.trim());

        Settings settings = Context.getSettings();
        List<FilterCriteria> bookmarks = new ArrayList<>(settings.getFilterBookmarks());
        bookmarks.add(current);
        settings.setFilterBookmarks(bookmarks);
        Context.saveSettings();
        reloadBookmarks();

        bookmarksCombo.setSelectedItem(current);
        JOptionPane.showMessageDialog(this,
                "Bookmark '" + current.getName() + "' saved.",
                "Bookmark Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelectedBookmark() {
        Object sel = bookmarksCombo.getSelectedItem();
        if (!(sel instanceof FilterCriteria fc)) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete bookmark '" + fc + "'?",
                "Delete Bookmark", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        Settings settings = Context.getSettings();
        List<FilterCriteria> bookmarks = new ArrayList<>(settings.getFilterBookmarks());
        bookmarks.removeIf(b -> matchesBookmark(b, fc));
        settings.setFilterBookmarks(bookmarks);
        Context.saveSettings();
        reloadBookmarks();
    }

    private boolean matchesBookmark(FilterCriteria a, FilterCriteria b) {
        if (a == b) return true;
        if (!safeEq(a.getName(), b.getName())) return false;
        if (!safeEq(a.getDateFrom(), b.getDateFrom())) return false;
        if (!safeEq(a.getDateTo(), b.getDateTo())) return false;
        if (!safeEq(a.getAuthor(), b.getAuthor())) return false;
        if (!safeEq(a.getFilePath(), b.getFilePath())) return false;
        if (!safeEq(a.getMessageRegex(), b.getMessageRegex())) return false;
        return true;
    }

    private static boolean safeEq(String a, String b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }

    public void reloadBookmarks() {
        bookmarksModel.removeAllElements();
        Settings settings = Context.getSettings();
        if (settings != null && settings.getFilterBookmarks() != null) {
            for (FilterCriteria fc : settings.getFilterBookmarks()) {
                bookmarksModel.addElement(fc);
            }
        }
    }

    private static class FilterCriteriaWithLength extends FilterCriteria {
        @Override
        public String toString() {
            return "My custom bookmark with quite a long name";
        }
    }
}
