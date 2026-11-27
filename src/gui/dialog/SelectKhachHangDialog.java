package gui.dialog;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import controller.KhachHangController;
import entities.KhachHang;
import gui.page.KhachHangPage;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import utils.Formatter;
import utils.LanguageManager;
import utils.MessageDialog;

public class SelectKhachHangDialog extends JDialog {

    private final KhachHangController khController = new KhachHangController();
    private List<KhachHang> allCustomers = new ArrayList<>();
    private List<KhachHang> filteredCustomers = new ArrayList<>();
    private KhachHang selectedCustomer;

    private JComboBox<String> cboxSearchType;
    private JTextField txtSearch;
    private JTable table;
    private DefaultTableModel tableModel;

    public SelectKhachHangDialog(Frame parent, boolean modal, String initialQuery) {
        super(parent, modal);
        setTitle("Chọn khách hàng");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setPreferredSize(new Dimension(820, 540));
        getContentPane().setBackground(Color.WHITE);
        getContentPane().setLayout(new BorderLayout(0, 8));

        initUI();
        reloadData();

        if (initialQuery != null && !initialQuery.trim().isEmpty()) {
            txtSearch.setText(initialQuery.trim());
            filterTable();
        }

        pack();
        setLocationRelativeTo(parent);
        LanguageManager.apply(this);
    }

    private void initUI() {
        // Header banner
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(new Color(0, 153, 153));
        banner.setPreferredSize(new Dimension(820, 48));
        JLabel lblTitle = new JLabel("CHỌN KHÁCH HÀNG", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Roboto Medium", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        banner.add(lblTitle, BorderLayout.CENTER);
        getContentPane().add(banner, BorderLayout.NORTH);

        // Center area: search bar + table
        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(8, 14, 4, 14));

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setBackground(Color.WHITE);

        JPanel leftSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftSearch.setBackground(Color.WHITE);

        cboxSearchType = new JComboBox<>(new DefaultComboBoxModel<>(
                new String[]{"Tất cả", "Tên", "Số điện thoại", "Mã"}));
        cboxSearchType.setPreferredSize(new Dimension(130, 38));
        cboxSearchType.addActionListener(e -> filterTable());
        leftSearch.add(cboxSearchType);

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(340, 38));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nhập tên, SĐT hoặc mã KH...");
        txtSearch.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, new FlatSVGIcon("./icon/search.svg"));
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && table.getRowCount() > 0) {
                    if (table.getSelectedRow() < 0) {
                        table.setRowSelectionInterval(0, 0);
                    }
                    confirmSelection();
                    return;
                }
                filterTable();
            }
        });
        leftSearch.add(txtSearch);

        JButton btnReload = new JButton(new FlatSVGIcon("./icon/reload.svg"));
        btnReload.setToolTipText("Làm mới");
        btnReload.setPreferredSize(new Dimension(38, 38));
        btnReload.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReload.setFocusPainted(false);
        btnReload.putClientProperty(FlatClientProperties.STYLE, "arc: 12");
        btnReload.addActionListener(e -> {
            txtSearch.setText("");
            cboxSearchType.setSelectedIndex(0);
            reloadData();
        });
        leftSearch.add(btnReload);

        searchBar.add(leftSearch, BorderLayout.WEST);

        JButton btnNewCustomer = new JButton("Thêm khách mới", new FlatSVGIcon("./icon/add-customer.svg"));
        btnNewCustomer.setBackground(new Color(230, 248, 246));
        btnNewCustomer.setForeground(new Color(0, 130, 130));
        btnNewCustomer.setFont(new Font("Roboto Medium", Font.BOLD, 13));
        btnNewCustomer.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnNewCustomer.setFocusPainted(false);
        btnNewCustomer.setPreferredSize(new Dimension(180, 38));
        btnNewCustomer.putClientProperty(FlatClientProperties.STYLE, "arc: 12");
        btnNewCustomer.addActionListener(e -> createNewCustomer());
        searchBar.add(btnNewCustomer, BorderLayout.EAST);

        centerPanel.add(searchBar, BorderLayout.NORTH);

        String[] headers = {"STT", "Mã khách hàng", "Họ tên", "Số điện thoại", "Giới tính", "Ngày tham gia"};
        tableModel = new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(38);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowHorizontalLines(true);
        table.setFocusable(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.setDefaultRenderer(Object.class, centerRenderer);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    confirmSelection();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true));
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        getContentPane().add(centerPanel, BorderLayout.CENTER);

        // Footer buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        footer.setBackground(Color.WHITE);

        JButton btnCancel = new JButton("HỦY BỎ");
        btnCancel.setBackground(new Color(255, 102, 102));
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setFont(new Font("Roboto Mono Medium", Font.PLAIN, 15));
        btnCancel.setPreferredSize(new Dimension(180, 40));
        btnCancel.setBorderPainted(false);
        btnCancel.setFocusPainted(false);
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancel.addActionListener(e -> dispose());

        JButton btnSelect = new JButton("CHỌN");
        btnSelect.setBackground(new Color(0, 204, 102));
        btnSelect.setForeground(Color.WHITE);
        btnSelect.setFont(new Font("Roboto Mono Medium", Font.PLAIN, 15));
        btnSelect.setPreferredSize(new Dimension(180, 40));
        btnSelect.setBorderPainted(false);
        btnSelect.setFocusPainted(false);
        btnSelect.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSelect.addActionListener(e -> confirmSelection());

        footer.add(btnCancel);
        footer.add(btnSelect);
        getContentPane().add(footer, BorderLayout.SOUTH);
    }

    private void reloadData() {
        allCustomers = khController.getAllList();
        filterTable();
    }

    private void filterTable() {
        String query = normalize(txtSearch.getText());
        String type = cboxSearchType.getSelectedItem() != null ? cboxSearchType.getSelectedItem().toString() : "Tất cả";

        filteredCustomers = new ArrayList<>();
        for (KhachHang kh : allCustomers) {
            if (query.isEmpty()) {
                filteredCustomers.add(kh);
                continue;
            }
            String normId = normalize(kh.getId());
            String normName = normalize(kh.getHoTen());
            String normPhone = normalize(kh.getSdt());

            boolean match = switch (type) {
                case "Tên" -> normName.contains(query);
                case "Số điện thoại" -> normPhone.contains(query);
                case "Mã" -> normId.contains(query);
                default -> normName.contains(query) || normPhone.contains(query) || normId.contains(query);
            };
            if (match) {
                filteredCustomers.add(kh);
            }
        }

        tableModel.setRowCount(0);
        int stt = 1;
        for (KhachHang kh : filteredCustomers) {
            tableModel.addRow(new Object[]{
                stt++,
                kh.getId(),
                kh.getHoTen(),
                kh.getSdt(),
                kh.getGioiTinh(),
                Formatter.FormatDate(kh.getNgayThamGia())
            });
        }
        if (!filteredCustomers.isEmpty()) {
            table.setRowSelectionInterval(0, 0);
        }
    }

    private void createNewCustomer() {
        List<String> existingIds = new ArrayList<>();
        for (KhachHang kh : khController.getAllList()) {
            existingIds.add(kh.getId());
        }

        CreateKhachHangDialog dialog = new CreateKhachHangDialog((Frame) getOwner(), true, new KhachHangPage());
        dialog.setVisible(true);

        List<KhachHang> updated = khController.getAllList();
        for (KhachHang kh : updated) {
            if (!existingIds.contains(kh.getId())) {
                selectedCustomer = kh;
                dispose();
                return;
            }
        }
        reloadData();
    }

    private void confirmSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= filteredCustomers.size()) {
            MessageDialog.warring(this, "Vui lòng chọn khách hàng!");
            return;
        }
        selectedCustomer = filteredCustomers.get(row);
        dispose();
    }

    public KhachHang getSelectedCustomer() {
        return selectedCustomer;
    }

    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        String nfd = Normalizer.normalize(input.trim().toLowerCase(), Normalizer.Form.NFD);
        return nfd.replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'd');
    }
}
