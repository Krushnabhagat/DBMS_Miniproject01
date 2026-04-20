package jobtracker;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

public class MainFrame extends JFrame {

    // ── Palette (dark navy like the VMS) ─────────────────────────────────────
    static final Color BG_DARK   = new Color(12, 14, 23);
    static final Color BG_CARD   = new Color(20, 24, 38);
    static final Color BG_INPUT  = new Color(30, 35, 55);
    static final Color ACCENT    = new Color(99, 202, 183);   // teal
    static final Color GREEN     = new Color(72, 199, 142);
    static final Color RED       = new Color(252, 100, 100);
    static final Color ORANGE    = new Color(251, 176, 59);
    static final Color PURPLE    = new Color(159, 122, 234);
    static final Color BLUE      = new Color(99, 155, 237);
    static final Color YELLOW    = new Color(255, 213, 79);
    static final Color TEXT_MAIN = new Color(225, 230, 255);
    static final Color TEXT_DIM  = new Color(120, 135, 170);
    static final Color ROW_ALT   = new Color(26, 32, 50);

    static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,  26);
    static final Font FONT_SUB    = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font FONT_TAB    = new Font("Segoe UI", Font.BOLD,  14);
    static final Font FONT_LABEL  = new Font("Segoe UI", Font.BOLD,  13);
    static final Font FONT_INPUT  = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font FONT_BTN    = new Font("Segoe UI", Font.BOLD,  12);
    static final Font FONT_TABLE  = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font FONT_THEAD  = new Font("Segoe UI", Font.BOLD,  13);
    static final Font FONT_STAT   = new Font("Segoe UI", Font.BOLD,  28);
    static final Font FONT_STAT_L = new Font("Segoe UI", Font.PLAIN, 12);

    // ── DAOs ──────────────────────────────────────────────────────────────────
    ApplicationDAO adao = new ApplicationDAO();
    InterviewDAO   idao = new InterviewDAO();

    // ── App panel fields ──────────────────────────────────────────────────────
    JTextField aCompany, aRole, aLocation, aApplyDate, aDeadline, aNotes, aSearch;
    JComboBox<String> aType, aStatus, aSource;
    JTable aTable; DefaultTableModel aModel;

    // ── Interview panel fields ────────────────────────────────────────────────
    JComboBox<String> iAppCombo, iRound, iMode, iResult;
    JTextField iDate, iInterviewer, iNotes, iSearch;
    JTable iTable; DefaultTableModel iModel;

    // ── Dashboard labels ──────────────────────────────────────────────────────
    JLabel dTotal, dApplied, dInterview, dOffer, dRejected;

    // ── Dropdowns ─────────────────────────────────────────────────────────────
    static final String[] APP_TYPES = {
        "Select Type", "Full-Time Job", "Internship", "Part-Time", "Contract",
        "Freelance", "Remote", "Graduate Program", "Apprenticeship"
    };
    static final String[] APP_STATUSES = {
        "Select Status", "Bookmarked", "Applied", "OA Received", "Interview Scheduled",
        "Interview Done", "Offer Received", "Accepted", "Rejected", "Withdrawn", "No Response"
    };
    static final String[] ROUNDS = {
        "Select Round", "HR Screening", "Technical Round 1", "Technical Round 2",
        "System Design", "Managerial", "Group Discussion", "Final HR", "Offer Discussion"
    };
    static final String[] MODES = {
        "Select Mode", "Online", "In-Person", "Phone Call", "Video Call", "Hybrid"
    };
    static final String[] RESULTS = {
        "Select Result", "Pending", "Cleared", "Not Cleared", "On Hold", "Offer Made"
    };
    static final String[] SOURCES = {
        "Select Source", "LinkedIn", "Naukri", "Internshala", "Company Website",
        "Referral", "Campus Placement", "Indeed", "AngelList", "Glassdoor", "Other"
    };

    // ── Status colors ─────────────────────────────────────────────────────────
    static Color statusColor(String s) {
        if (s == null) return TEXT_DIM;
        return switch (s) {
            case "Offer Received", "Accepted"         -> GREEN;
            case "Rejected", "Withdrawn"              -> RED;
            case "Interview Scheduled", "Interview Done" -> YELLOW;
            case "OA Received"                        -> ORANGE;
            case "Applied"                            -> BLUE;
            default                                   -> TEXT_DIM;
        };
    }

    public MainFrame() {
        setTitle("Internship & Job Application Tracker");
        setSize(1200, 760);
        setMinimumSize(new Dimension(950, 640));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());

        // ── Header ────────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_CARD);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT));
        JPanel headerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 22, 12));
        headerLeft.setOpaque(false);
        JLabel ico   = new JLabel("💼");
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        JLabel title = new JLabel("Internship & Job Application Tracker");
        title.setFont(FONT_TITLE);
        title.setForeground(ACCENT);
        headerLeft.add(ico); headerLeft.add(title);
        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 16));
        headerRight.setOpaque(false);
        JLabel date = new JLabel("📅  " + LocalDate.now());
        date.setFont(FONT_SUB);
        date.setForeground(TEXT_DIM);
        headerRight.add(date);
        header.add(headerLeft,  BorderLayout.WEST);
        header.add(headerRight, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Tabs ──────────────────────────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(FONT_TAB);
        tabs.setBackground(BG_DARK);
        tabs.setForeground(TEXT_MAIN);
        tabs.addTab("  📊 Dashboard  ",   buildDashboard());
        tabs.addTab("  📋 Applications  ", buildApplicationPanel());
        tabs.addTab("  🎯 Interviews   ",  buildInterviewPanel());

        for (int i = 0; i < tabs.getTabCount(); i++) {
            JLabel lbl = new JLabel(tabs.getTitleAt(i));
            lbl.setFont(FONT_TAB);
            lbl.setForeground(i == 0 ? ACCENT : TEXT_MAIN);
            lbl.setBorder(new EmptyBorder(7, 14, 7, 14));
            tabs.setTabComponentAt(i, lbl);
        }
        tabs.addChangeListener(e -> {
            for (int i = 0; i < tabs.getTabCount(); i++) {
                JLabel lbl = (JLabel) tabs.getTabComponentAt(i);
                lbl.setForeground(i == tabs.getSelectedIndex() ? ACCENT : TEXT_MAIN);
            }
            if (tabs.getSelectedIndex() == 0) refreshDashboard();
        });
        add(tabs, BorderLayout.CENTER);

        // ── Status bar ────────────────────────────────────────────────────────
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 5));
        statusBar.setBackground(BG_CARD);
        JLabel conn = new JLabel("🟢  Connected to job_tracker  •  MySQL");
        conn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        conn.setForeground(GREEN);
        statusBar.add(conn);
        add(statusBar, BorderLayout.SOUTH);

        setVisible(true);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  DASHBOARD TAB
    // ═══════════════════════════════════════════════════════════════════════════
    JPanel buildDashboard() {
        JPanel root = makePanel(new BorderLayout(0, 20));
        root.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Stat cards row
        JPanel statsRow = new JPanel(new GridLayout(1, 5, 14, 0));
        statsRow.setOpaque(false);
        dTotal     = new JLabel("0");
        dApplied   = new JLabel("0");
        dInterview = new JLabel("0");
        dOffer     = new JLabel("0");
        dRejected  = new JLabel("0");

        statsRow.add(statCard("Total Applications", dTotal,  ACCENT,  "📋"));
        statsRow.add(statCard("Applied",            dApplied, BLUE,   "📨"));
        statsRow.add(statCard("In Interview",        dInterview, YELLOW,"🎯"));
        statsRow.add(statCard("Offers",              dOffer,  GREEN,   "🎉"));
        statsRow.add(statCard("Rejected",            dRejected, RED,   "❌"));
        root.add(statsRow, BorderLayout.NORTH);

        // Recent applications table (read-only, last 10)
        JPanel tableCard = makeCard();
        tableCard.setLayout(new BorderLayout(0, 10));
        JLabel tLabel = sectionLabel("📌  Recent Applications");
        tableCard.add(tLabel, BorderLayout.NORTH);

        DefaultTableModel recentModel = new DefaultTableModel(
            new String[]{"Company", "Role", "Type", "Status", "Applied On", "Deadline"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable recentTable = styledTableWithStatusColor(recentModel);
        recentTable.getColumnModel().getColumn(3).setCellRenderer(new StatusCellRenderer());
        tableCard.add(makeScrollPane(recentTable), BorderLayout.CENTER);

        JButton refreshBtn = makeBtn("🔄  Refresh Dashboard", ACCENT);
        refreshBtn.addActionListener(e -> {
            refreshDashboard();
            recentModel.setRowCount(0);
            List<Object[]> all = adao.getAllApplications();
            int max = Math.min(10, all.size());
            for (int i = 0; i < max; i++) {
                Object[] r = all.get(i);
                recentModel.addRow(new Object[]{ r[1], r[2], r[3], r[7], r[5], r[6] });
            }
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnRow.setOpaque(false);
        btnRow.add(refreshBtn);
        tableCard.add(btnRow, BorderLayout.SOUTH);
        root.add(tableCard, BorderLayout.CENTER);

        refreshDashboard();
        // Pre-populate recent table
        SwingUtilities.invokeLater(() -> {
            recentModel.setRowCount(0);
            List<Object[]> all = adao.getAllApplications();
            int max = Math.min(10, all.size());
            for (int i = 0; i < max; i++) {
                Object[] r = all.get(i);
                recentModel.addRow(new Object[]{ r[1], r[2], r[3], r[7], r[5], r[6] });
            }
        });
        return root;
    }

    JPanel statCard(String label, JLabel valueLabel, Color accent, String emoji) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(accent.darker(), 1, true),
            new EmptyBorder(18, 20, 18, 20)
        ));
        JLabel emojiLbl = new JLabel(emoji + "  " + label);
        emojiLbl.setFont(FONT_STAT_L);
        emojiLbl.setForeground(TEXT_DIM);
        valueLabel.setFont(FONT_STAT);
        valueLabel.setForeground(accent);
        card.add(emojiLbl,   BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    void refreshDashboard() {
        Map<String, Integer> counts = adao.getStatusCounts();
        dTotal.setText(String.valueOf(adao.getTotalCount()));
        dApplied.setText(String.valueOf(counts.getOrDefault("Applied", 0)));
        int interviewCount =
            counts.getOrDefault("Interview Scheduled", 0) +
            counts.getOrDefault("Interview Done", 0) +
            counts.getOrDefault("OA Received", 0);
        dInterview.setText(String.valueOf(interviewCount));
        int offerCount =
            counts.getOrDefault("Offer Received", 0) +
            counts.getOrDefault("Accepted", 0);
        dOffer.setText(String.valueOf(offerCount));
        dRejected.setText(String.valueOf(counts.getOrDefault("Rejected", 0)));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  APPLICATIONS TAB
    // ═══════════════════════════════════════════════════════════════════════════
    JPanel buildApplicationPanel() {
        JPanel root = makePanel(new BorderLayout(0, 16));
        root.setBorder(new EmptyBorder(18, 18, 18, 18));

        // ── Form card ─────────────────────────────────────────────────────────
        JPanel card = makeCard();
        card.setLayout(new BorderLayout(0, 14));
        card.add(sectionLabel("📋  Application Details"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 5, 14, 14));
        grid.setOpaque(false);
        aCompany   = addField(grid, "Company Name");
        aRole      = addField(grid, "Role / Position");
        aType      = addCombo(grid, "Type",   APP_TYPES);
        aLocation  = addField(grid, "Location");
        aSource    = addCombo(grid, "Source", SOURCES);
        aApplyDate = addField(grid, "Apply Date (YYYY-MM-DD)");
        aDeadline  = addField(grid, "Deadline (YYYY-MM-DD)");
        aStatus    = addCombo(grid, "Status", APP_STATUSES);
        aNotes     = addField(grid, "Notes / Skills Required");
        // empty placeholder to balance 2×5 grid
        grid.add(new JLabel());

        // Auto-fill today's date
        aApplyDate.setText(LocalDate.now().toString());
        card.add(grid, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btns.setOpaque(false);
        JButton btnAdd    = makeBtn("➕  Add Application",  GREEN);
        JButton btnLoad   = makeBtn("📂  Load Selected",    PURPLE);
        JButton btnUpdate = makeBtn("✏️  Update Selected",  ORANGE);
        JButton btnDel    = makeBtn("🗑️  Delete Selected",  RED);
        JButton btnClear  = makeBtn("🧹  Clear Form",       new Color(60,70,100));

        btnAdd.addActionListener(e -> {
            String type   = comboVal(aType);
            String status = comboVal(aStatus);
            String source = comboVal(aSource);
            if (aCompany.getText().trim().isEmpty() || aRole.getText().trim().isEmpty()) {
                msg("Company Name and Role are required."); return;
            }
            if (type == null)   { msg("Please select a Type.");   return; }
            if (status == null) { msg("Please select a Status."); return; }
            if (adao.addApplication(
                    aCompany.getText().trim(), aRole.getText().trim(),
                    type, aLocation.getText().trim(),
                    aApplyDate.getText().trim(), aDeadline.getText().trim(),
                    status, source == null ? "" : source,
                    aNotes.getText().trim())) {
                msg("Application added successfully!");
                clearAppForm();
                loadApplications();
            } else { msg("Failed to add. Check DB connection."); }
        });

        btnLoad.addActionListener(e -> {
            int row = aTable.getSelectedRow();
            if (row < 0) { msg("Select a row first."); return; }
            aCompany.setText(str(aModel, row, 1));
            aRole.setText(str(aModel, row, 2));
            setCombo(aType,   str(aModel, row, 3));
            aLocation.setText(str(aModel, row, 4));
            aApplyDate.setText(str(aModel, row, 5));
            aDeadline.setText(str(aModel, row, 6));
            setCombo(aStatus, str(aModel, row, 7));
            setCombo(aSource, str(aModel, row, 8));
            aNotes.setText(str(aModel, row, 9));
        });

        btnUpdate.addActionListener(e -> {
            int row = aTable.getSelectedRow();
            if (row < 0) { msg("Select a row first."); return; }
            String type   = comboVal(aType);
            String status = comboVal(aStatus);
            if (type == null || status == null) { msg("Select Type and Status."); return; }
            int id = (int) aModel.getValueAt(row, 0);
            if (adao.updateApplication(id, aCompany.getText().trim(), aRole.getText().trim(),
                    type, aLocation.getText().trim(),
                    aApplyDate.getText().trim(), aDeadline.getText().trim(),
                    status, comboOrEmpty(aSource), aNotes.getText().trim())) {
                msg("Application updated!");
                clearAppForm(); loadApplications();
            } else { msg("Update failed."); }
        });

        btnDel.addActionListener(e -> {
            int row = aTable.getSelectedRow();
            if (row < 0) { msg("Select a row first."); return; }
            if (JOptionPane.showConfirmDialog(this,
                    "Delete this application?", "Confirm", JOptionPane.YES_NO_OPTION) != 0) return;
            if (adao.deleteApplication((int) aModel.getValueAt(row, 0))) {
                msg("Deleted!"); loadApplications();
            }
        });

        btnClear.addActionListener(e -> clearAppForm());
        btns.add(btnAdd); btns.add(btnLoad); btns.add(btnUpdate);
        btns.add(btnDel);  btns.add(btnClear);
        card.add(btns, BorderLayout.SOUTH);
        root.add(card, BorderLayout.NORTH);

        // ── Search + filter row ───────────────────────────────────────────────
        aSearch = new JTextField(22);
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchRow.setBackground(BG_DARK);
        styleSearchField(aSearch);
        JLabel lbl = new JLabel("Search:"); lbl.setFont(FONT_LABEL); lbl.setForeground(TEXT_DIM);
        JButton srch = makeBtn("🔍 Search",  ACCENT);
        JButton ref  = makeBtn("🔄 Refresh", new Color(60,70,100));
        srch.addActionListener(e -> fillTable(aModel, adao.searchApplications(aSearch.getText().trim())));
        ref.addActionListener(e -> loadApplications());
        // Quick-filter buttons
        JLabel filterLbl = new JLabel("   Filter:");
        filterLbl.setFont(FONT_LABEL); filterLbl.setForeground(TEXT_DIM);
        JButton fAll  = makeSmallBtn("All",       ACCENT);
        JButton fApp  = makeSmallBtn("Applied",   BLUE);
        JButton fInt  = makeSmallBtn("Interview", YELLOW);
        JButton fOff  = makeSmallBtn("Offers",    GREEN);
        JButton fRej  = makeSmallBtn("Rejected",  RED);
        fAll.addActionListener(e -> loadApplications());
        fApp.addActionListener(e -> fillTable(aModel, adao.filterByStatus("Applied")));
        fInt.addActionListener(e -> {
            List<Object[]> merged = new ArrayList<>();
            merged.addAll(adao.filterByStatus("Interview Scheduled"));
            merged.addAll(adao.filterByStatus("Interview Done"));
            fillTable(aModel, merged);
        });
        fOff.addActionListener(e -> {
            List<Object[]> merged = new ArrayList<>();
            merged.addAll(adao.filterByStatus("Offer Received"));
            merged.addAll(adao.filterByStatus("Accepted"));
            fillTable(aModel, merged);
        });
        fRej.addActionListener(e -> fillTable(aModel, adao.filterByStatus("Rejected")));
        searchRow.add(lbl); searchRow.add(aSearch); searchRow.add(srch); searchRow.add(ref);
        searchRow.add(filterLbl);
        searchRow.add(fAll); searchRow.add(fApp); searchRow.add(fInt);
        searchRow.add(fOff); searchRow.add(fRej);

        // ── Table ─────────────────────────────────────────────────────────────
        aModel = new DefaultTableModel(
            new String[]{"ID","Company","Role","Type","Location","Applied","Deadline","Status","Source","Notes"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        aTable = styledTableWithStatusColor(aModel);
        aTable.getColumnModel().getColumn(7).setCellRenderer(new StatusCellRenderer());
        aTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        aTable.getColumnModel().getColumn(9).setPreferredWidth(180);

        JPanel bottom = makePanel(new BorderLayout(0, 8));
        bottom.add(searchRow, BorderLayout.NORTH);
        bottom.add(makeScrollPane(aTable), BorderLayout.CENTER);
        root.add(bottom, BorderLayout.CENTER);

        loadApplications();
        return root;
    }

    void clearAppForm() {
        aCompany.setText(""); aRole.setText(""); aLocation.setText("");
        aApplyDate.setText(LocalDate.now().toString());
        aDeadline.setText(""); aNotes.setText("");
        aType.setSelectedIndex(0); aStatus.setSelectedIndex(0); aSource.setSelectedIndex(0);
    }

    void loadApplications() { fillTable(aModel, adao.getAllApplications()); }

    // ═══════════════════════════════════════════════════════════════════════════
    //  INTERVIEWS TAB
    // ═══════════════════════════════════════════════════════════════════════════
    JPanel buildInterviewPanel() {
        JPanel root = makePanel(new BorderLayout(0, 16));
        root.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel card = makeCard();
        card.setLayout(new BorderLayout(0, 14));
        card.add(sectionLabel("🎯  Interview Details"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 4, 14, 14));
        grid.setOpaque(false);
        iAppCombo   = addCombo(grid, "Application (Company — Role)", idao.getAppOptions());
        iRound      = addCombo(grid, "Round",           ROUNDS);
        iDate       = addField(grid, "Interview Date (YYYY-MM-DD)");
        iMode       = addCombo(grid, "Mode",            MODES);
        iInterviewer = addField(grid, "Interviewer Name");
        iResult     = addCombo(grid, "Result",          RESULTS);
        iNotes      = addField(grid, "Notes / Questions Asked");
        // balance grid
        grid.add(new JLabel());
        iDate.setText(LocalDate.now().toString());
        card.add(grid, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btns.setOpaque(false);
        JButton btnAdd    = makeBtn("➕  Add Interview",   GREEN);
        JButton btnLoad   = makeBtn("📂  Load Selected",   PURPLE);
        JButton btnUpdate = makeBtn("✏️  Update Selected", ORANGE);
        JButton btnDel    = makeBtn("🗑️  Delete Selected", RED);
        JButton btnClear  = makeBtn("🧹  Clear Form",      new Color(60,70,100));
        JButton btnRefApp = makeBtn("🔄  Reload Apps",     BLUE);

        btnRefApp.addActionListener(e -> {
            String[] opts = idao.getAppOptions();
            iAppCombo.removeAllItems();
            for (String o : opts) iAppCombo.addItem(o);
        });

        btnAdd.addActionListener(e -> {
            String appSel = (String) iAppCombo.getSelectedItem();
            if (appSel == null || appSel.startsWith("Select")) {
                msg("Please select an Application first."); return;
            }
            String round  = comboVal(iRound);
            String mode   = comboVal(iMode);
            String result = comboVal(iResult);
            if (round == null) { msg("Please select a Round."); return; }
            if (mode  == null) { msg("Please select a Mode.");  return; }
            if (result == null) { msg("Please select a Result."); return; }
            try {
                int appId = Integer.parseInt(appSel.split(":")[0].trim());
                if (idao.addInterview(appId, round, iDate.getText().trim(),
                        mode, iInterviewer.getText().trim(), result, iNotes.getText().trim())) {
                    msg("Interview added!");
                    clearInterviewForm();
                    loadInterviews();
                }
            } catch (Exception ex) { msg("Error: " + ex.getMessage()); }
        });

        btnLoad.addActionListener(e -> {
            int row = iTable.getSelectedRow();
            if (row < 0) { msg("Select a row first."); return; }
            // set combo to matching app
            String appLabel = str(iModel, row, 1);
            for (int j = 0; j < iAppCombo.getItemCount(); j++) {
                String item = iAppCombo.getItemAt(j);
                if (item != null && item.contains(appLabel)) {
                    iAppCombo.setSelectedIndex(j); break;
                }
            }
            setCombo(iRound,  str(iModel, row, 2));
            iDate.setText(str(iModel, row, 3));
            setCombo(iMode,   str(iModel, row, 4));
            iInterviewer.setText(str(iModel, row, 5));
            setCombo(iResult, str(iModel, row, 6));
            iNotes.setText(str(iModel, row, 7));
        });

        btnUpdate.addActionListener(e -> {
            int row = iTable.getSelectedRow();
            if (row < 0) { msg("Select a row first."); return; }
            String round  = comboVal(iRound);
            String mode   = comboVal(iMode);
            String result = comboVal(iResult);
            if (round == null || mode == null || result == null) {
                msg("Please select Round, Mode and Result."); return;
            }
            if (idao.updateInterview((int) iModel.getValueAt(row, 0), round,
                    iDate.getText().trim(), mode, iInterviewer.getText().trim(),
                    result, iNotes.getText().trim())) {
                msg("Interview updated!"); clearInterviewForm(); loadInterviews();
            } else { msg("Update failed."); }
        });

        btnDel.addActionListener(e -> {
            int row = iTable.getSelectedRow();
            if (row < 0) { msg("Select a row first."); return; }
            if (JOptionPane.showConfirmDialog(this, "Delete this interview record?", "Confirm",
                    JOptionPane.YES_NO_OPTION) != 0) return;
            if (idao.deleteInterview((int) iModel.getValueAt(row, 0))) {
                msg("Deleted!"); loadInterviews();
            }
        });

        btnClear.addActionListener(e -> clearInterviewForm());
        btns.add(btnAdd); btns.add(btnLoad); btns.add(btnUpdate);
        btns.add(btnDel);  btns.add(btnClear); btns.add(btnRefApp);
        card.add(btns, BorderLayout.SOUTH);
        root.add(card, BorderLayout.NORTH);

        // ── Search ────────────────────────────────────────────────────────────
        iSearch = new JTextField(22);
        styleSearchField(iSearch);
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchRow.setBackground(BG_DARK);
        JLabel lbl = new JLabel("Search:"); lbl.setFont(FONT_LABEL); lbl.setForeground(TEXT_DIM);
        JButton srch = makeBtn("🔍 Search",  ACCENT);
        JButton ref  = makeBtn("🔄 Refresh", new Color(60,70,100));
        srch.addActionListener(e -> fillTable(iModel, idao.searchInterviews(iSearch.getText().trim())));
        ref.addActionListener(e -> loadInterviews());
        searchRow.add(lbl); searchRow.add(iSearch); searchRow.add(srch); searchRow.add(ref);

        // ── Table ─────────────────────────────────────────────────────────────
        iModel = new DefaultTableModel(
            new String[]{"ID","Application","Round","Date","Mode","Interviewer","Result","Notes"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        iTable = styledTableWithStatusColor(iModel);
        iTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        iTable.getColumnModel().getColumn(1).setPreferredWidth(220);

        JPanel bottom = makePanel(new BorderLayout(0, 8));
        bottom.add(searchRow, BorderLayout.NORTH);
        bottom.add(makeScrollPane(iTable), BorderLayout.CENTER);
        root.add(bottom, BorderLayout.CENTER);

        loadInterviews();
        return root;
    }

    void clearInterviewForm() {
        iAppCombo.setSelectedIndex(0); iRound.setSelectedIndex(0);
        iDate.setText(LocalDate.now().toString()); iMode.setSelectedIndex(0);
        iInterviewer.setText(""); iResult.setSelectedIndex(0); iNotes.setText("");
    }

    void loadInterviews() { fillTable(iModel, idao.getAllInterviews()); }

    // ═══════════════════════════════════════════════════════════════════════════
    //  STATUS CELL RENDERER
    // ═══════════════════════════════════════════════════════════════════════════
    class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            String s = value == null ? "" : value.toString();
            setForeground(isSelected ? Color.WHITE : statusColor(s));
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setBackground(isSelected ? new Color(60, 100, 160) : (row % 2 == 0 ? BG_CARD : ROW_ALT));
            return this;
        }
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  UI FACTORY HELPERS (same style as VMS)
    // ═══════════════════════════════════════════════════════════════════════════
    JPanel makePanel(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(BG_DARK);
        return p;
    }

    JPanel makeCard() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(BG_INPUT, 1, true),
            new EmptyBorder(16, 18, 16, 18)
        ));
        return p;
    }

    JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 15));
        l.setForeground(ACCENT);
        l.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BG_INPUT),
            new EmptyBorder(0, 0, 8, 0)
        ));
        return l;
    }

    JTextField addField(JPanel p, String label) {
        JPanel wrap = new JPanel(new BorderLayout(0, 4));
        wrap.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_LABEL); lbl.setForeground(TEXT_DIM);
        JTextField tf = new JTextField();
        tf.setFont(FONT_INPUT);
        tf.setBackground(BG_INPUT); tf.setForeground(TEXT_MAIN); tf.setCaretColor(ACCENT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(55, 65, 95), 1, true),
            new EmptyBorder(7, 10, 7, 10)
        ));
        wrap.add(lbl, BorderLayout.NORTH); wrap.add(tf, BorderLayout.CENTER);
        p.add(wrap);
        return tf;
    }

    JComboBox<String> addCombo(JPanel p, String label, String[] items) {
        JPanel wrap = new JPanel(new BorderLayout(0, 4));
        wrap.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_LABEL); lbl.setForeground(TEXT_DIM);
        JComboBox<String> cb = styledCombo(items);
        wrap.add(lbl, BorderLayout.NORTH); wrap.add(cb, BorderLayout.CENTER);
        p.add(wrap);
        return cb;
    }

    JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(FONT_INPUT);
        cb.setBackground(BG_INPUT); cb.setForeground(TEXT_MAIN);
        cb.setBorder(new LineBorder(new Color(55, 65, 95), 1, true));
        cb.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? ACCENT.darker() : BG_INPUT);
                setForeground(isSelected ? Color.WHITE : TEXT_MAIN);
                setBorder(new EmptyBorder(5, 8, 5, 8));
                return this;
            }
        });
        return cb;
    }

    JButton makeBtn(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(FONT_BTN); b.setForeground(Color.WHITE);
        b.setBackground(color.darker()); b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 16, 9, 16));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(color); }
            public void mouseExited(MouseEvent e)  { b.setBackground(color.darker()); }
        });
        return b;
    }

    JButton makeSmallBtn(String text, Color color) {
        JButton b = makeBtn(text, color);
        b.setBorder(new EmptyBorder(6, 12, 6, 12));
        b.setFont(new Font("Segoe UI", Font.BOLD, 11));
        return b;
    }

    void styleSearchField(JTextField tf) {
        tf.setFont(FONT_INPUT);
        tf.setBackground(BG_INPUT); tf.setForeground(TEXT_MAIN); tf.setCaretColor(ACCENT);
        tf.setPreferredSize(new Dimension(260, 34));
        tf.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(55, 65, 95), 1, true),
            new EmptyBorder(5, 10, 5, 10)
        ));
    }

    JTable styledTableWithStatusColor(DefaultTableModel model) {
        JTable t = new JTable(model) {
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? BG_CARD : ROW_ALT);
                    c.setForeground(TEXT_MAIN);
                } else {
                    c.setBackground(new Color(60, 100, 160));
                    c.setForeground(Color.WHITE);
                }
                return c;
            }
        };
        t.setFont(FONT_TABLE); t.setRowHeight(30);
        t.setBackground(BG_CARD); t.setForeground(TEXT_MAIN);
        t.setGridColor(BG_INPUT); t.setShowGrid(true);
        t.setSelectionBackground(new Color(60, 100, 160));
        t.setSelectionForeground(Color.WHITE);
        t.setIntercellSpacing(new Dimension(1, 1));
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JTableHeader th = t.getTableHeader();
        th.setFont(FONT_THEAD);
        th.setBackground(new Color(22, 30, 55)); th.setForeground(ACCENT);
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT));
        th.setReorderingAllowed(false);
        return t;
    }

    JScrollPane makeScrollPane(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.getViewport().setBackground(BG_CARD);
        sp.setBorder(new LineBorder(BG_INPUT, 1));
        return sp;
    }

    // ── Generic helpers ───────────────────────────────────────────────────────
    String comboVal(JComboBox<String> cb) {
        String v = (String) cb.getSelectedItem();
        return (v == null || v.startsWith("Select")) ? null : v;
    }

    String comboOrEmpty(JComboBox<String> cb) {
        String v = comboVal(cb);
        return v == null ? "" : v;
    }

    void setCombo(JComboBox<String> cb, String value) {
        if (value == null) { cb.setSelectedIndex(0); return; }
        for (int i = 0; i < cb.getItemCount(); i++) {
            if (value.equalsIgnoreCase(cb.getItemAt(i))) { cb.setSelectedIndex(i); return; }
        }
    }

    String str(DefaultTableModel m, int row, int col) {
        Object v = m.getValueAt(row, col);
        return v == null ? "" : v.toString();
    }

    void fillTable(DefaultTableModel model, List<Object[]> rows) {
        model.setRowCount(0);
        for (Object[] r : rows) model.addRow(r);
    }

    void msg(String m) {
        JOptionPane.showMessageDialog(this, m, "Job Tracker", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(MainFrame::new);
    }
}
