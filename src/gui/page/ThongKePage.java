package gui.page;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import controller.KhachHangController;
import controller.NhanVienController;
import controller.ThongKeController;
import controller.ThuocController;
import entities.ThongKe;
import entities.ThongKeTheoNam;
import entities.ThongKeTheoThang;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import utils.Formatter;
import utils.JTableExporter;
import utils.LanguageManager;
import utils.MessageDialog;

public class ThongKePage extends JPanel {

    private final ThongKeController tkController = new ThongKeController();
    private final ThuocController thuocController = new ThuocController();
    private final KhachHangController khachHangController = new KhachHangController();
    private final NhanVienController nhanVienController = new NhanVienController();

    private DefaultTableModel overviewModel;
    private JTable overviewTable;
    private BarChartPanel overviewChart;

    private JComboBox<String> cboxMonth;
    private JSpinner spinYearForDay;
    private DefaultTableModel dayModel;
    private JTable dayTable;
    private BarChartPanel dayChart;

    private JSpinner spinYearForMonth;
    private DefaultTableModel monthModel;
    private JTable monthTable;
    private BarChartPanel monthChart;

    private JTextField txtFromYear;
    private JTextField txtToYear;
    private DefaultTableModel yearModel;
    private JTable yearTable;
    private BarChartPanel yearChart;

    public ThongKePage() {
        setBackground(new Color(230, 245, 245));
        setBorder(BorderFactory.createLineBorder(new Color(230, 245, 245), 6, true));
        setMinimumSize(new Dimension(1130, 800));
        setPreferredSize(new Dimension(1130, 800));
        setLayout(new BorderLayout());

        JTabbedPane mainTabs = new JTabbedPane();
        mainTabs.setFont(new Font("Roboto Medium", Font.PLAIN, 14));
        mainTabs.addTab("Tổng quan", buildOverviewPanel());
        mainTabs.addTab("Doanh thu", buildRevenuePanel());

        add(mainTabs, BorderLayout.CENTER);

        loadOverviewData();
        loadDayData();
        loadMonthData();
        loadYearData();
    }

    private JPanel buildOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(new Color(230, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 4, 4, 4));

        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 14, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.setPreferredSize(new Dimension(1100, 110));

        cardsPanel.add(createSummaryCard(
                "./icon/medicine_52.svg",
                String.valueOf(thuocController.getSoLuongThuoc()),
                "Thuốc hiện có trong kho"));
        cardsPanel.add(createSummaryCard(
                "./icon/customer_52.svg",
                String.valueOf(khachHangController.getSoLuongKH()),
                "Khách hàng từ trước đến nay"));
        cardsPanel.add(createSummaryCard(
                "./icon/man_52.svg",
                String.valueOf(nhanVienController.getSoLuongNV()),
                "Nhân viên đang hoạt động"));

        panel.add(cardsPanel, BorderLayout.NORTH);

        JPanel centerSplit = new JPanel(new BorderLayout(0, 10));
        centerSplit.setOpaque(false);

        JPanel chartWrapper = new JPanel(new BorderLayout());
        chartWrapper.setBackground(Color.WHITE);
        chartWrapper.setBorder(BorderFactory.createLineBorder(new Color(232, 232, 232), 1, true));
        chartWrapper.setPreferredSize(new Dimension(1100, 340));

        JLabel chartTitle = new JLabel("THỐNG KÊ DOANH THU 7 NGÀY GẦN NHẤT", SwingConstants.CENTER);
        chartTitle.setFont(new Font("Roboto", Font.BOLD, 16));
        chartTitle.setBorder(BorderFactory.createEmptyBorder(12, 0, 4, 0));
        chartWrapper.add(chartTitle, BorderLayout.NORTH);

        overviewChart = new BarChartPanel();
        chartWrapper.add(overviewChart, BorderLayout.CENTER);
        centerSplit.add(chartWrapper, BorderLayout.NORTH);

        overviewModel = createNonEditableModel(new String[]{"STT", "Thời gian", "Doanh thu", "Chi phí", "Lợi nhuận"});
        overviewTable = createStyledTable(overviewModel);
        JScrollPane scroll = new JScrollPane(overviewTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(232, 232, 232), 1, true));
        centerSplit.add(scroll, BorderLayout.CENTER);

        panel.add(centerSplit, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createSummaryCard(String svgPath, String value, String subtitle) {
        JPanel card = new JPanel(new BorderLayout(16, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(232, 232, 232), 1, true),
                BorderFactory.createEmptyBorder(16, 24, 16, 16)));

        JLabel iconLabel = new JLabel(new FlatSVGIcon(svgPath));
        iconLabel.setPreferredSize(new Dimension(64, 64));
        card.add(iconLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        textPanel.setOpaque(false);

        JLabel valLabel = new JLabel(value);
        valLabel.setFont(new Font("Roboto", Font.BOLD, 32));
        valLabel.setForeground(new Color(40, 40, 40));

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(new Font("Roboto", Font.ITALIC, 14));
        subLabel.setForeground(new Color(90, 90, 90));

        textPanel.add(valLabel);
        textPanel.add(subLabel);
        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildRevenuePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(230, 245, 245));

        JTabbedPane subTabs = new JTabbedPane();
        subTabs.setFont(new Font("Roboto", Font.PLAIN, 13));
        subTabs.addTab("Thống kê từng ngày", buildByDayTab());
        subTabs.addTab("Thống kê theo tháng", buildByMonthTab());
        subTabs.addTab("Thống kê theo năm", buildByYearTab());

        panel.add(subTabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildByDayTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(new Color(230, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(6, 4, 4, 4));

        int currentYear = LocalDate.now().getYear();
        int currentMonth = LocalDate.now().getMonthValue();

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        filterBar.setBackground(Color.WHITE);
        filterBar.setBorder(BorderFactory.createLineBorder(new Color(232, 232, 232), 1, true));

        filterBar.add(new JLabel("Tháng"));
        String[] months = new String[12];
        for (int i = 0; i < 12; i++) {
            months[i] = "Tháng " + (i + 1);
        }
        cboxMonth = new JComboBox<>(months);
        cboxMonth.setSelectedIndex(currentMonth - 1);
        cboxMonth.setPreferredSize(new Dimension(110, 32));
        filterBar.add(cboxMonth);

        filterBar.add(new JLabel("Năm"));
        spinYearForDay = new JSpinner(new SpinnerNumberModel(2025, 2000, Math.max(2030, currentYear + 5), 1));
        spinYearForDay.setEditor(new JSpinner.NumberEditor(spinYearForDay, "#"));
        spinYearForDay.setPreferredSize(new Dimension(90, 32));
        filterBar.add(spinYearForDay);

        JButton btnFilter = createActionButton("Thống kê", new Color(64, 158, 255), Color.WHITE);
        JButton btnReset = createActionButton("Làm mới", new Color(245, 245, 245), new Color(50, 50, 50));
        JButton btnExport = createActionButton("Xuất excel", new Color(16, 156, 96), Color.WHITE);

        btnFilter.addActionListener(e -> loadDayData());
        btnReset.addActionListener(e -> {
            cboxMonth.setSelectedIndex(2); // Tháng 3
            spinYearForDay.setValue(2025);
            loadDayData();
        });
        btnExport.addActionListener(e -> JTableExporter.exportJTableToExcel(dayTable));

        filterBar.add(btnFilter);
        filterBar.add(btnReset);
        filterBar.add(btnExport);
        panel.add(filterBar, BorderLayout.NORTH);

        dayChart = new BarChartPanel();
        dayChart.setPreferredSize(new Dimension(1100, 320));

        dayModel = createNonEditableModel(new String[]{"Thời gian", "Doanh thu", "Chi phí", "Lợi nhuận"});
        dayTable = createStyledTable(dayModel);

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.add(wrapWhitePanel(dayChart), BorderLayout.NORTH);
        body.add(new JScrollPane(dayTable), BorderLayout.CENTER);

        panel.add(body, BorderLayout.CENTER);
        cboxMonth.setSelectedIndex(2); // Default Tháng 3/2025 (sample data)
        return panel;
    }

    private JPanel buildByMonthTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(new Color(230, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(6, 4, 4, 4));

        int currentYear = LocalDate.now().getYear();

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        filterBar.setBackground(Color.WHITE);
        filterBar.setBorder(BorderFactory.createLineBorder(new Color(232, 232, 232), 1, true));

        filterBar.add(new JLabel("Năm"));
        spinYearForMonth = new JSpinner(new SpinnerNumberModel(2025, 2000, Math.max(2030, currentYear + 5), 1));
        spinYearForMonth.setEditor(new JSpinner.NumberEditor(spinYearForMonth, "#"));
        spinYearForMonth.setPreferredSize(new Dimension(90, 32));
        filterBar.add(spinYearForMonth);

        JButton btnFilter = createActionButton("Thống kê", new Color(64, 158, 255), Color.WHITE);
        JButton btnReset = createActionButton("Làm mới", new Color(245, 245, 245), new Color(50, 50, 50));
        JButton btnExport = createActionButton("Xuất excel", new Color(16, 156, 96), Color.WHITE);

        btnFilter.addActionListener(e -> loadMonthData());
        btnReset.addActionListener(e -> {
            spinYearForMonth.setValue(2025);
            loadMonthData();
        });
        btnExport.addActionListener(e -> JTableExporter.exportJTableToExcel(monthTable));

        filterBar.add(btnFilter);
        filterBar.add(btnReset);
        filterBar.add(btnExport);
        panel.add(filterBar, BorderLayout.NORTH);

        monthChart = new BarChartPanel();
        monthChart.setPreferredSize(new Dimension(1100, 320));

        monthModel = createNonEditableModel(new String[]{"Tháng", "Doanh thu", "Chi phí", "Lợi nhuận"});
        monthTable = createStyledTable(monthModel);

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.add(wrapWhitePanel(monthChart), BorderLayout.NORTH);
        body.add(new JScrollPane(monthTable), BorderLayout.CENTER);

        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildByYearTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(new Color(230, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(6, 4, 4, 4));

        int currentYear = LocalDate.now().getYear();

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        filterBar.setBackground(Color.WHITE);
        filterBar.setBorder(BorderFactory.createLineBorder(new Color(232, 232, 232), 1, true));

        filterBar.add(new JLabel("Từ năm"));
        txtFromYear = new JTextField(String.valueOf(Math.min(2021, currentYear - 4)));
        txtFromYear.setPreferredSize(new Dimension(80, 32));
        filterBar.add(txtFromYear);

        filterBar.add(new JLabel("Đến năm"));
        txtToYear = new JTextField(String.valueOf(currentYear));
        txtToYear.setPreferredSize(new Dimension(80, 32));
        filterBar.add(txtToYear);

        JButton btnFilter = createActionButton("Thống kê", new Color(64, 158, 255), Color.WHITE);
        JButton btnReset = createActionButton("Làm mới", new Color(245, 245, 245), new Color(50, 50, 50));
        JButton btnExport = createActionButton("Xuất excel", new Color(16, 156, 96), Color.WHITE);

        btnFilter.addActionListener(e -> loadYearData());
        btnReset.addActionListener(e -> {
            txtFromYear.setText("2021");
            txtToYear.setText(String.valueOf(currentYear));
            loadYearData();
        });
        btnExport.addActionListener(e -> JTableExporter.exportJTableToExcel(yearTable));

        filterBar.add(btnFilter);
        filterBar.add(btnReset);
        filterBar.add(btnExport);
        panel.add(filterBar, BorderLayout.NORTH);

        yearChart = new BarChartPanel();
        yearChart.setPreferredSize(new Dimension(1100, 320));

        yearModel = createNonEditableModel(new String[]{"Năm", "Doanh thu", "Chi phí", "Lợi nhuận"});
        yearTable = createStyledTable(yearModel);

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.add(wrapWhitePanel(yearChart), BorderLayout.NORTH);
        body.add(new JScrollPane(yearTable), BorderLayout.CENTER);

        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JPanel wrapWhitePanel(JPanel inner) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(BorderFactory.createLineBorder(new Color(232, 232, 232), 1, true));
        wrapper.add(inner, BorderLayout.CENTER);
        return wrapper;
    }

    private JButton createActionButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Roboto Medium", Font.PLAIN, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(105, 32));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 16");
        return btn;
    }

    private DefaultTableModel createNonEditableModel(String[] headers) {
        return new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable tbl = new JTable(model);
        tbl.setRowHeight(36);
        tbl.setFocusable(false);
        tbl.setShowHorizontalLines(true);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        tbl.setDefaultRenderer(Object.class, center);
        return tbl;
    }

    private void loadOverviewData() {
        overviewModel.setRowCount(0);
        List<ThongKe> list = tkController.getStatistic7DaysAgo();
        List<String> labels = new ArrayList<>();
        List<double[]> values = new ArrayList<>();
        int stt = 1;
        for (ThongKe item : list) {
            String dateStr = Formatter.FormatDate(item.getThoiGian());
            overviewModel.addRow(new Object[]{
                stt++,
                dateStr,
                Formatter.FormatVND(item.getDoanhThu()),
                Formatter.FormatVND(item.getChiPhi()),
                Formatter.FormatVND(item.getLoiNhuan())
            });
            labels.add(dateStr);
            values.add(new double[]{item.getDoanhThu(), item.getChiPhi(), item.getLoiNhuan()});
        }
        overviewChart.setData(labels, values);
    }

    private void loadDayData() {
        int month = cboxMonth.getSelectedIndex() + 1;
        int year = (Integer) spinYearForDay.getValue();
        dayModel.setRowCount(0);

        List<ThongKe> list = tkController.getStatisticDaysByMonthYear(month, year);
        List<String> labels = new ArrayList<>();
        List<double[]> values = new ArrayList<>();

        for (int i = 0; i < list.size(); i++) {
            ThongKe item = list.get(i);
            dayModel.addRow(new Object[]{
                Formatter.FormatDate(item.getThoiGian()),
                Formatter.FormatVND(item.getDoanhThu()),
                Formatter.FormatVND(item.getChiPhi()),
                Formatter.FormatVND(item.getLoiNhuan())
            });
        }

        // Group into 3-day buckets for clean chart readability (just like the design)
        for (int start = 0; start < list.size(); start += 3) {
            int end = Math.min(start + 3, list.size());
            double dt = 0, cp = 0, ln = 0;
            for (int j = start; j < end; j++) {
                dt += list.get(j).getDoanhThu();
                cp += list.get(j).getChiPhi();
                ln += list.get(j).getLoiNhuan();
            }
            labels.add("Ngày " + (start + 1) + " - " + end);
            values.add(new double[]{dt, cp, ln});
        }
        dayChart.setData(labels, values);
    }

    private void loadMonthData() {
        int year = (Integer) spinYearForMonth.getValue();
        monthModel.setRowCount(0);

        List<ThongKeTheoThang> list = tkController.getStatisticMonthByYear(year);
        List<String> labels = new ArrayList<>();
        List<double[]> values = new ArrayList<>();

        for (ThongKeTheoThang item : list) {
            monthModel.addRow(new Object[]{
                item.getThang(),
                Formatter.FormatVND(item.getDoanhThu()),
                Formatter.FormatVND(item.getChiPhi()),
                Formatter.FormatVND(item.getLoiNhuan())
            });
            labels.add("Tháng " + item.getThang());
            values.add(new double[]{item.getDoanhThu(), item.getChiPhi(), item.getLoiNhuan()});
        }
        monthChart.setData(labels, values);
    }

    private void loadYearData() {
        int fromYear;
        int toYear;
        try {
            fromYear = Integer.parseInt(txtFromYear.getText().trim());
            toYear = Integer.parseInt(txtToYear.getText().trim());
            if (fromYear > toYear || fromYear < 1990 || toYear > 2100) {
                MessageDialog.warring(this, "Khoảng năm không hợp lệ!");
                return;
            }
        } catch (NumberFormatException ex) {
            MessageDialog.warring(this, "Năm phải là số nguyên hợp lệ!");
            return;
        }

        yearModel.setRowCount(0);
        List<ThongKeTheoNam> list = tkController.getStatisticFromYearToYear(fromYear, toYear);
        List<String> labels = new ArrayList<>();
        List<double[]> values = new ArrayList<>();

        for (ThongKeTheoNam item : list) {
            yearModel.addRow(new Object[]{
                item.getNam(),
                Formatter.FormatVND(item.getDoanhThu()),
                Formatter.FormatVND(item.getChiPhi()),
                Formatter.FormatVND(item.getLoiNhuan())
            });
            labels.add("Năm " + item.getNam());
            values.add(new double[]{item.getDoanhThu(), item.getChiPhi(), item.getLoiNhuan()});
        }
        yearChart.setData(labels, values);
    }

    private static class BarChartPanel extends JPanel {
        private static final Color COLOR_REVENUE = new Color(115, 179, 245);
        private static final Color COLOR_COST = new Color(242, 184, 128);
        private static final Color COLOR_PROFIT = new Color(129, 218, 191);

        private List<String> categories = new ArrayList<>();
        private List<double[]> seriesValues = new ArrayList<>();
        private final DecimalFormat numFmt = new DecimalFormat("#,###", DecimalFormatSymbols.getInstance(Locale.US));

        public BarChartPanel() {
            setBackground(Color.WHITE);
        }

        public void setData(List<String> categories, List<double[]> seriesValues) {
            this.categories = categories;
            this.seriesValues = seriesValues;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int leftPad = 90;
            int rightPad = 30;
            int topPad = 20;
            int bottomPad = 60;

            int plotW = Math.max(100, w - leftPad - rightPad);
            int plotH = Math.max(80, h - topPad - bottomPad);

            double maxVal = 1_000_000;
            for (double[] arr : seriesValues) {
                for (double v : arr) {
                    if (v > maxVal) {
                        maxVal = v;
                    }
                }
            }
            double step = Math.pow(10, Math.floor(Math.log10(maxVal)));
            maxVal = Math.ceil(maxVal / step) * step;
            if (maxVal <= 0) {
                maxVal = 1_000_000;
            }

            g2.setFont(new Font(LanguageManager.isJapanese() ? Font.SANS_SERIF : "Roboto", Font.PLAIN, 11));
            FontMetrics fm = g2.getFontMetrics();

            int gridLines = 5;
            for (int i = 0; i <= gridLines; i++) {
                int y = topPad + plotH - (int) ((double) i / gridLines * plotH);
                g2.setColor(new Color(235, 235, 235));
                g2.setStroke(new BasicStroke(1f));
                g2.drawLine(leftPad, y, leftPad + plotW, y);

                double labelVal = (maxVal / gridLines) * i;
                String yText = numFmt.format(Math.round(labelVal));
                g2.setColor(new Color(120, 120, 120));
                g2.drawString(yText, leftPad - fm.stringWidth(yText) - 10, y + 4);
            }

            int n = categories.size();
            if (n > 0) {
                double groupWidth = (double) plotW / n;
                int barWidth = Math.max(6, Math.min(20, (int) (groupWidth * 0.2)));
                int gap = 3;
                Color[] colors = {COLOR_REVENUE, COLOR_COST, COLOR_PROFIT};

                for (int i = 0; i < n; i++) {
                    int centerX = leftPad + (int) ((i + 0.5) * groupWidth);
                    double[] vals = seriesValues.get(i);
                    int totalBarsW = 3 * barWidth + 2 * gap;
                    int startX = centerX - totalBarsW / 2;

                    for (int s = 0; s < 3; s++) {
                        double val = Math.max(0, vals[s]);
                        int barH = (int) ((val / maxVal) * plotH);
                        int bx = startX + s * (barWidth + gap);
                        int by = topPad + plotH - barH;
                        g2.setColor(colors[s]);
                        if (barH > 0) {
                            g2.fillRoundRect(bx, by, barWidth, barH, 4, 4);
                        }
                    }

                    String cat = LanguageManager.tr(categories.get(i));
                    g2.setColor(new Color(100, 100, 100));
                    g2.drawString(cat, centerX - fm.stringWidth(cat) / 2, topPad + plotH + 20);
                }
            }

            // Legend
            String[] legendNames = {
                LanguageManager.tr("Doanh thu"),
                LanguageManager.tr("Chi phí"),
                LanguageManager.tr("Lợi nhuận")
            };
            Color[] legendColors = {COLOR_REVENUE, COLOR_COST, COLOR_PROFIT};
            int lx = w / 2 - 130;
            int ly = h - 16;
            for (int i = 0; i < 3; i++) {
                g2.setColor(legendColors[i]);
                g2.fillOval(lx, ly - 10, 10, 10);
                g2.setColor(new Color(90, 90, 90));
                g2.drawString(legendNames[i], lx + 15, ly - 1);
                lx += 95;
            }

            g2.dispose();
        }
    }
}
