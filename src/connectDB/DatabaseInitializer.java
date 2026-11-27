package connectDB;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void main(String[] args) {
        try {
            ensureDatabaseAndSeed();
            System.out.println("Database QLHT is ready.");
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    public static void ensureDatabaseAndSeed() throws Exception {
        String adminUrl = JDBCConnection.url.replaceFirst("/QLHT(\\?.*)?$", "/postgres$1");
        try (Connection adminConn = DriverManager.getConnection(adminUrl, JDBCConnection.user, JDBCConnection.password);
             Statement st = adminConn.createStatement()) {
            try (ResultSet rs = st.executeQuery("SELECT 1 FROM pg_database WHERE datname = 'QLHT'")) {
                if (!rs.next()) {
                    st.executeUpdate("CREATE DATABASE \"QLHT\" ENCODING 'UTF8'");
                    System.out.println("Created database QLHT.");
                }
            }
        }

        try (Connection conn = DriverManager.getConnection(JDBCConnection.url, JDBCConnection.user, JDBCConnection.password)) {
            boolean hasSchema = false;
            try (ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT 1 FROM information_schema.tables WHERE table_schema = 'public' AND table_name = 'taikhoan'")) {
                hasSchema = rs.next();
            }

            if (hasSchema) {
                try (ResultSet rs = conn.createStatement().executeQuery("SELECT count(*) FROM taikhoan")) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return;
                    }
                }
            }

            System.out.println("Initializing schema and sample data in QLHT...");
            File sqlFile = new File("database/oop database.sql");
            String fullSql = Files.readString(sqlFile.toPath(), StandardCharsets.UTF_8);

            // Split statements safely (no semicolons inside string literals in oop database.sql)
            String[] statements = fullSql.split(";");
            try (Statement st = conn.createStatement()) {
                for (String rawStmt : statements) {
                    String trimmed = stripLeadingComments(rawStmt).trim();
                    if (trimmed.isEmpty()) {
                        continue;
                    }
                    // Handle INSERT INTO thuoc separately so we load images from ./images without pg_read_binary_file
                    if (trimmed.toLowerCase().startsWith("insert into thuoc")) {
                        seedThuocWithImages(conn);
                    } else {
                        st.execute(trimmed);
                    }
                }
            }
            System.out.println("Seeded database QLHT successfully.");
        }
    }

    private static String stripLeadingComments(String sql) {
        StringBuilder sb = new StringBuilder();
        for (String line : sql.split("\\R")) {
            String t = line.trim();
            if (!t.startsWith("--")) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    private static void seedThuocWithImages(Connection conn) throws Exception {
        Object[][] rows = new Object[][]{
            {"X12IFO4BZ", "Hapacol 650 DHG", "images/hapacol.png", "Paracetamol", "CVB123ERT", "ZAQ321QWE", "XCVSDF123", 1021, 20000.0, 25000.0, "2027-02-15"},
            {"XRZXFO4BZ", "Bột pha hỗn dịch uống Smecta vị cam", "images/smecta.png", "Diosmectite", "CVB141ERT", "ZXC321QWE", "XCVSDF125", 1021, 3000.0, 4000.0, "2027-05-21"},
            {"XRBIFO4BZ", "Siro C.C Life 100mg/5ml Foripharm", "images/SiroC.png", "Vitamin C", "CV123GERT", "ZXC321QWE", "XCVSDF123", 1032, 25000.0, 30000.0, "2027-03-01"},
            {"VFZCHLHIE", "Panadol Extra đỏ", "images/panadolextra.png", "Caffeine, Paracetamol", "CVB123ERT", "ZAQ321QWE", "XCVSDF122", 1034, 235000.0, 250000.0, "2027-08-07"},
            {"MJ9AB7J1I", "Viên sủi Vitatrum C BRV", "images/vitatrumc.png", "Sỏi thận, Rối loạn chuyển hoá fructose, Bệnh Thalassemia, Tăng oxalat niệu, Rối loạn chuyển hoá oxalat", "CVB123ERT", "ZXC321QWE", "XCVSDF122", 1076, 20000.0, 24000.0, "2027-12-31"},
            {"ESMJMM7T1", "Bổ Gan Trường Phúc", "images/bogantruongphuc.png", "Diệp hạ châu, Đảng Sâm, Bạch truật, Cam thảo, Phục Linh, Nhân trần, Trần bì", "CVB123ERT", "ZXC321QWE", "XCVSDF123", 1034, 85000.0, 95000.0, "2027-02-15"},
            {"BV07519DS", "Bài Thạch Trường Phúc", "images/baithachtruongphuc.png", "Xa tiền tử, Bạch mao căn, Sinh Địa, Ý Dĩ, Kim tiền thảo", "CVB123ERT", "ZXC321QWE", "XCVSDF123", 1076, 85000.0, 95000.0, "2027-02-10"},
            {"798E63U16", "Đại Tràng Trường Phúc", "images/daitrangtruongphuc.png", "Hoàng liên, Mộc hương, Bạch truật, Bạch thược, Ngũ bội tử, Hậu phác, Cam thảo, Xa tiền tử, Hoạt thạch", "CVB123ERT", "ZXC321QWE", "XCVSDF123", 1021, 85000.0, 105000.0, "2027-09-03"},
            {"745KCI1KX", "Ninh Tâm Vương Hồng Bàng", "images/ninhtamvuong.png", "L-Carnitine, Taurine, Đan sâm, Khổ sâm bắc, Nattokinase, Hoàng đằng, Magie, Tá dược vừa đủ", "CVB123ERT", "ZXC311QWE", "XCVSDF124", 1054, 165000.0, 180000.0, "2027-08-15"}
        };

        String insertThuoc = "INSERT INTO thuoc (idthuoc, tenthuoc, hinhanh, thanhphan, iddvt, iddm, idxx, soluongton, gianhap, dongia, hansudung) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertThuoc)) {
            for (Object[] r : rows) {
                ps.setString(1, (String) r[0]);
                ps.setString(2, (String) r[1]);
                File imgFile = new File((String) r[2]);
                byte[] imgBytes = imgFile.exists() ? Files.readAllBytes(imgFile.toPath()) : null;
                ps.setBytes(3, imgBytes);
                ps.setString(4, (String) r[3]);
                ps.setString(5, (String) r[4]);
                ps.setString(6, (String) r[5]);
                ps.setString(7, (String) r[6]);
                ps.setDouble(8, ((Number) r[7]).doubleValue());
                ps.setDouble(9, (Double) r[8]);
                ps.setDouble(10, (Double) r[9]);
                ps.setDate(11, Date.valueOf((String) r[10]));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
