package utils;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.toedter.calendar.JDateChooser;
import java.awt.AWTEvent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.ComponentEvent;
import java.awt.event.HierarchyEvent;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.AbstractButton;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

public class LanguageManager {

    public enum Lang {
        VI, JA
    }

    private static Lang currentLang = Lang.VI;
    private static boolean hookInstalled = false;
    private static final List<Runnable> listeners = new CopyOnWriteArrayList<>();

    private static final Map<Window, String> windowViTitles = new WeakHashMap<>();
    private static final Map<Window, String> windowLastTitles = new WeakHashMap<>();

    private static final Map<String, String> VI_TO_JA = new HashMap<>();
    private static final Map<String, String> COMBO_VI_TO_JA = new HashMap<>();

    private static final Pattern PATTERN_IMPORT_ROWS = Pattern.compile("^Có (\\d+) dòng dữ liệu không được thêm vào!$");
    private static final Pattern PATTERN_IMPORT_ITEMS = Pattern.compile("^Có (\\d+) dữ liệu không được thêm vào!$");
    private static final Pattern PATTERN_BIRTH_YEAR = Pattern.compile("^Năm sinh phải >= 1900 và <= (\\d+)$");
    private static final Pattern PATTERN_DAY_RANGE = Pattern.compile("^Ngày (\\d+) - (\\d+)$");
    private static final Pattern PATTERN_MONTH_NUM = Pattern.compile("^Tháng (\\d+)$");
    private static final Pattern PATTERN_YEAR_NUM = Pattern.compile("^Năm (\\d+)$");

    static {
        initDictionary();
    }

    private static void initDictionary() {
        // App & Login & Sidebar
        put("Hệ thống quản lý hiệu thuốc tây", "薬局管理システム");
        put("Đăng Nhập", "ログイン");
        put("ĐĂNG NHẬP", "ログイン");
        put("Đăng nhập", "ログイン");
        put("Tài khoản", "アカウント");
        put("Mật khẩu", "パスワード");
        put("Đăng Xuất", "ログアウト");
        put("Đăng xuẩt", "ログアウト");
        put("Bạn có chắc chắn muốn đăng xuất không?", "ログアウトしてもよろしいですか？");

        put("Thống kê", "統計");
        put("Hóa đơn", "請求書");
        put("Khách hàng", "顧客");
        put("Thuốc", "医薬品");
        put("Phiếu nhập", "仕入伝票");
        put("Nhà cung cấp", "仕入先");
        put("Nhân viên", "従業員");
        put("Phân quyền", "権限管理");

        // Role labels on profile panel (DB table cells are untouched)
        put("Admin", "管理者");
        put("Nhân viên Quản Lý", "管理スタッフ");
        put("Nhân viên Quản lý sản phẩm", "商品管理スタッフ");
        put("Nhân viên Quản lý Sản phẩm", "商品管理スタッフ");
        put("Nhân viên Bán hàng", "販売スタッフ");

        // Action & Common Buttons
        put("THÊM", "追加");
        put("SỬA", "編集");
        put("XÓA", "削除");
        put("Xóa", "削除");
        put("INFO", "詳細");
        put("Info", "情報");
        put("Warning!", "警告");
        put("Error!", "エラー");
        put("IMPORT", "取込");
        put("EXPORT", "出力");
        put("THUỘC TÍNH", "属性管理");
        put("HỦY BỎ", "キャンセル");
        put("CẬP NHẬP", "更新");
        put("Cập nhập", "更新");
        put("CẬP NHẬT", "更新");
        put("LƯU", "保存");
        put("THANH TOÁN", "会計する");
        put("Làm mới", "リセット");
        put("Tìm kiếm", "検索");
        put("Tìm kiếm...", "検索...");
        put("Chọn ảnh", "画像選択");
        put("In hóa đơn", "請求書印刷");
        put("In phiếu nhập", "仕入伝票印刷");
        put("Xuất excel", "Excel出力");
        put("Xuất pdf", "PDF出力");
        put("Open file", "ファイルを開く");
        put("Chọn đường dẫn lưu file Excel", "Excelファイルの保存先を選択");
        put("Chọn khách hàng", "顧客を選択");
        put("CHỌN KHÁCH HÀNG", "顧客を選択");
        put("CHỌN", "選択");
        put("Thêm khách mới", "新規顧客追加");
        put("Thêm khách hàng mới", "新規顧客を追加");
        put("Mở danh sách khách hàng", "顧客一覧から検索・選択");
        put("Tìm khách hàng:", "顧客検索:");
        put("Nhập tên, SĐT hoặc mã KH...", "名前・電話番号・コードで検索...");
        put("Tên / SĐT / Mã KH...", "名前・電話番号・コード...");
        put("Không tìm thấy khách hàng phù hợp", "該当する顧客が見つかりません");
        put("Không tìm thấy khách hàng! Vui lòng tìm hoặc thêm khách hàng mới.", "顧客が見つかりません！顧客を検索するか新規追加してください。");

        // Page Banners & Dialog Titles
        put("DANH SÁCH THÔNG TIN THUỐC", "医薬品情報一覧");
        put("DANH SÁCH THÔNG TIN HÓA ĐƠN", "請求書情報一覧");
        put("DANH SÁCH THÔNG TIN KHÁCH HÀNG", "顧客情報一覧");
        put("DANH SÁCH THÔNG TIN NHÀ CUNG CẤP", "仕入先情報一覧");
        put("DANH SÁCH THÔNG TIN NHÂN VIÊN", "従業員情報一覧");
        put("DANH SÁCH THÔNG TIN PHIẾU NHẬP", "仕入伝票情報一覧");
        put("DANH SÁCH THÔNG TIN TÀI KHOẢN", "アカウント情報一覧");
        put("DANH SÁCH THÔNG TIN VAI TRÒ", "権限（ロール）情報一覧");
        put(" THÔNG TIN THUỐC", "医薬品情報");
        put("Thông tin thuốc", "医薬品情報");
        put("THÔNG TIN NHÂN VIÊN", "従業員情報");
        put("THÔNG TIN TÀI KHOẢN", "アカウント情報");
        put("THÔNG TIN VAI TRÒ", "権限情報");
        put("THÔNG TIN CÁ NHÂN", "個人情報");
        put("THÔNG TIN HÓA ĐƠN", "請求書情報");
        put("THÔNG TIN PHIẾU NHẬP", "仕入伝票情報");
        put("ĐỔI MẬT KHẨU", "パスワード変更");
        put("Đổi mật khẩu", "パスワード変更");
        put("THÊM THUỐC", "医薬品追加");
        put("CẬP NHẬP THUỐC", "医薬品更新");
        put("CHI TIẾT THUỐC", "医薬品詳細");
        put("CHI TIẾT HÓA ĐƠN", "請求書詳細");
        put("CHI TIẾT PHIẾU NHẬP", "仕入伝票詳細");
        put("Chi tiết phiếu nhập", "仕入伝票詳細");
        put("THÊM KHÁCH HÀNG", "顧客追加");
        put("CẬP NHẬP KHÁCH HÀNG", "顧客更新");
        put("THÊM NHÀ CUNG CẤP", "仕入先追加");
        put("CẬP NHẬP NHÀ CUNG CẤP", "仕入先更新");
        put("THÊM NHÂN VIÊN", "従業員追加");
        put("CẬP NHẬP NHÂN VIÊN", "従業員更新");
        put("THÊM TÀI KHOẢN", "アカウント追加");
        put("CẬP NHẬP TÀI KHOẢN", "アカウント更新");
        put("THÊM VAI TRÒ", "権限追加");
        put("CẬP NHẬP VAI TRÒ", "権限更新");
        put("DANH MỤC THUỐC", "医薬品カテゴリ");
        put("ĐƠN VỊ TÍNH", "単位");
        put("XUẤT XỨ", "原産国");

        // Table Headers & Form Labels
        put("STT", "番号");
        put("Mã", "コード");
        put("Tên", "名前");
        put("Mã thuốc", "薬品コード");
        put("Mã thuốc:", "薬品コード:");
        put("Tên thuốc", "薬品名");
        put("Tên thuốc:", "薬品名:");
        put("Danh mục", "カテゴリ");
        put("Danh mục thuốc", "医薬品カテゴリ");
        put("Mã danh mục thuốc", "カテゴリコード");
        put("Tên danh mục thuốc", "カテゴリ名");
        put("Xuất xứ", "原産国");
        put("Mã xuất xứ", "原産国コード");
        put("Tên xuất xứ", "原産国名");
        put("Đơn vị tính", "単位");
        put("Mã đơn vị tính", "単位コード");
        put("Tên đơn vị tính", "単位名");
        put("Thành phần", "成分");
        put("Thành phần:", "成分:");
        put("Số lượng", "数量");
        put("Số lượng tồn", "在庫数");
        put("Số lượng...", "数量...");
        put("Giá nhập", "仕入価格");
        put("Đơn giá", "単価");
        put("Đơn giá:", "単価:");
        put("Thành tiền", "金額");
        put("Hạn sử dụng", "使用期限");
        put("Hạn sử dụng còn", "残り日数");
        put("Nhập số ngày...", "日数入力...");
        put("Giỏ hàng", "カート");
        put("Mã hóa đơn", "請求書番号");
        put("Mã hóa đơn ", "請求書番号");
        put("Mã phiếu nhập", "仕入伝票番号");
        put("Mã khách hàng", "顧客コード");
        put("Mã nhà cung cấp", "仕入先コード");
        put("Mã nhân viên", "従業員コード");
        put("Mã tài khoản", "アカウントID");
        put("Mã vai trò", "権限コード");
        put("Tên vai trò", "権限名");
        put("Vai trò", "権限");
        put("Vai Trò", "権限");
        put("Họ tên", "氏名");
        put("Giới tính", "性別");
        put("Năm sinh", "生年");
        put("Ngày vào làm", "入社日");
        put("Ngày tham gia", "登録日");
        put("Số điện thoại", "電話番号");
        put("Số điện thoại:", "電話番号:");
        put("Địa chỉ", "住所");
        put("Tên nhà cung cấp", "仕入先名");
        put("Tên nhà cung cấp:", "仕入先名:");
        put("Tên khách hàng", "顧客名");
        put("Tên nhân viên", "従業員名");
        put("Thời gian", "日時");
        put("Tổng hóa đơn", "合計金額");
        put("Tổng hóa đơn:", "合計金額:");
        put("Tổng tiền", "合計金額");
        put("Tổng tiền:", "合計金額:");
        put("Tiền khách đưa:", "預り金額:");
        put("Tiền thừa:", "お釣り:");
        put("Hình thức thanh toán:", "支払方法:");
        put("Từ số tiền", "金額（下限）");
        put("Đến số tiền:", "金額（上限）:");
        put("Password", "パスワード");
        put("Username", "ユーザー名");
        put("Mật khẩu hiện tại", "現在のパスワード");
        put("Mật khẩu mới", "新しいパスワード");
        put("Nhập lại mật khẩu mới", "パスワード（確認）");

        // Statistics Page
        put("Tổng quan", "概要");
        put("Doanh thu", "売上");
        put("Chi phí", "費用");
        put("Lợi nhuận", "利益");
        put("Thuốc hiện có trong kho", "在庫医薬品数");
        put("Khách hàng từ trước đến nay", "累計顧客数");
        put("Nhân viên đang hoạt động", "在籍従業員数");
        put("THỐNG KÊ DOANH THU 7 NGÀY GẦN NHẤT", "直近7日間の売上統計");
        put("Thống kê từng ngày", "日別統計");
        put("Thống kê theo tháng", "月別統計");
        put("Thống kê theo năm", "年別統計");
        put("Tháng", "月");
        put("Năm", "年");
        put("Từ năm", "開始年");
        put("Đến năm", "終了年");

        // PDF labels
        put("Hiệu thuốc tây AE 6", "AE J6 薬局");
        put("Hiệu thuốc tây AE J6", "AE J6 薬局");
        put("Thời gian in phiếu: ", "印刷日時: ");
        put("Mã phiếu: ", "伝票番号: ");
        put("Nhà cung cấp: ", "仕入先: ");
        put("Khách hàng: ", "顧客名: ");
        put("Người thực hiện: ", "担当者: ");
        put("Thời gian: ", "日時: ");
        put("Tổng thành tiền: ", "合計金額: ");
        put("Người lập phiếu", "作成者");
        put("Người giao", "配送者");
        put("(Ký và ghi rõ họ tên)", "(署名・氏名記入)");

        // Validation, Confirmation & Notification Messages
        put("Không được để trống!", "空欄にしないでください！");
        put("Tài khoản không tồn tại!", "アカウントが存在しません！");
        put("Tài khoản hoặc mật khẩu không chính xác. Vui lòng kiểm tra lại!", "アカウントまたはパスワードが正しくありません。再度ご確認ください！");
        put("Thêm thành công!", "追加しました！");
        put("Cập nhập thành công!", "更新しました！");
        put("Sửa thành công!", "更新しました！");
        put("Xóa thành công!", "削除しました！");
        put("Nhập dữ liệu thành công!", "データの取込が完了しました！");
        put("Lập hóa đơn", "請求書作成");
        put("Lập hóa đơn thành công!", "請求書を作成しました！");
        put("Lập phiếu nhập", "仕入伝票作成");
        put("Lập phiếu nhập thành công!", "仕入伝票を作成しました！");
        put("Hủy hóa đơn", "キャンセル確認");
        put("Xác nhận hủy hóa đơn?", "作成中の伝票を破棄してもよろしいですか？");
        put("Xác nhận thanh toán?", "会計を確定してもよろしいですか？");
        put("Xác nhận thanh toán và lập phiếu nhập?", "仕入伝票を確定してもよろしいですか？");
        put("Xác nhận thanh toán và in hóa đơn?", "会計を確定して印刷しますか？");
        put("Bạn có muốn in hóa đơn không?", "請求書を印刷しますか？");
        put("Bạn có muốn in phiếu nhập không?", "仕入伝票を印刷しますか？");
        put("Bạn có chắc chắn xóa dòng này?", "選択した行を削除してもよろしいですか？");
        put("Bạn có chắc muốn xóa khỏi giỏ hàng?", "カートから削除してもよろしいですか？");
        put("Bạn có chắc muốc xóa khỏi giỏ hàng?", "カートから削除してもよろしいですか？");
        put("Xóa thuốc khỏi giỏ hàng", "カートから削除");
        put("Vui lòng chọn dòng cần thực hiện!", "対象の行を選択してください！");
        put("Vui lòng chọn sản phẩm", "商品を選択してください！");
        put("Vui lòng chọn sản phẩm!", "商品を選択してください！");
        put("Vui lòng chọn thuốc trong giỏ hàng cần xóa!", "削除する商品をカートから選択してください！");
        put("Không có sản phẩm trong giỏ hàng!", "カートに商品がありません！");
        put("Thuốc đã tồn tại trong giỏ hàng!", "この医薬品は既にカートに入っています！");
        put("Vui lòng chọn khách hàng!", "顧客を選択してください！");
        put("Không tìm thấy khách hàng!", "顧客が見つかりません！");
        put("Vui lòng chọn nhà cung cấp!", "仕入先を選択してください！");
        put("Vui lòng chọn nhân viên!", "従業員を選択してください！");
        put("Không đủ số lượng!", "在庫数が不足しています！");
        put("Không đủ tiền thanh toán!", "預り金額が不足しています！");
        put("Tiền khách đưa phải >= 0", "預り金額は0以上で入力してください！");
        put("Tiền khách đưa phải là số!", "預り金額は数値で入力してください！");
        put("Số lượng không được để trống!", "数量を入力してください！");
        put("Số lượng không để trống!", "数量を入力してください！");
        put("Số lượng phải >= 0", "数量は0以上で入力してください！");
        put("Số lượng phải là số!", "数量は数値で入力してください！");
        put("Số lượng đưa phải >= 0", "数量は0以上で入力してください！");
        put("Số lượng đưa phải là số!", "数量は数値で入力してください！");
        put("Số tiền phải >= 0", "金額は0以上で入力してください！");
        put("Số tiền phải là số!", "金額は数値で入力してください！");
        put("Tên thuốc không được để trống!", "薬品名を入力してください！");
        put("Tên thuốc không được rỗng!", "薬品名を入力してください！");
        put("Hình ảnh không được để trống!", "画像を選択してください！");
        put("Hình ảnh không được rỗng!", "画像を選択してください！");
        put("Thành phần không được để trống!", "成分を入力してください！");
        put("Giá nhập không được để trống!", "仕入価格を入力してください！");
        put("Giá nhập phải >= 0", "仕入価格は0以上で入力してください！");
        put("Giá nhập phải là số!", "仕入価格は数値で入力してください！");
        put("Đơn giá không được rỗng!", "単価を入力してください！");
        put("Đơn giá không được để trống!", "単価を入力してください！");
        put("Đơn giá phải >= 0", "単価は0以上で入力してください！");
        put("Đơn giá phải là số!", "単価は数値で入力してください！");
        put("Đon giá phải lớn hơn giá nhập!", "単価は仕入価格より大きく設定してください！");
        put("Hạn sử dụng không được để trống và có kiểu dd/MM/yyyy", "使用期限を dd/MM/yyyy 形式で入力してください！");
        put("Hạn sử dụng phải sau ngày hiện tại", "使用期限は本日以降の日付を指定してください！");
        put("Họ tên không được rỗng!", "氏名を入力してください！");
        put("Tên nhân viên không được để trống!", "従業員名を入力してください！");
        put("Tên nhân viên không được rỗng!", "従業員名を入力してください！");
        put("Số điện thoại không được rỗng và có 10 ký tự sô!", "電話番号は10桁の数字で入力してください！");
        put("Số điện thoại không được để trống và có 10 ký tự sô!", "電話番号は10桁の数字で入力してください！");
        put("Năm sinh không được rỗng!", "生年を入力してください！");
        put("Năm sinh phải có 4 ký tự số!", "生年は4桁の数字で入力してください！");
        put("Nhân viên phải đủ 18 tuổi", "従業員は18歳以上である必要があります！");
        put("Ngày vào làm không được rỗng và có kiểu dd/MM/yyyy", "入社日を dd/MM/yyyy 形式で入力してください！");
        put("Ngày vào làm phải trước ngày hiện tại", "入社日は本日以前の日付を指定してください！");
        put("Ngày tham gia không được rỗng và có kiểu dd/MM/yyyy", "登録日を dd/MM/yyyy 形式で入力してください！");
        put("Ngày tham gia phải trước ngày hiện tại", "登録日は本日以前の日付を指定してください！");
        put("Tên Nhà cung cấp không được rỗng!", "仕入先名を入力してください！");
        put("Địa chỉ Nhà cung cấp không được rỗng!", "仕入先の住所を入力してください！");
        put("Tên đăng nhập đã tồn tại!", "このユーザー名は既に使用されています！");
        put("Username không được để trống và có ít nhất 3 ký tự!", "ユーザー名は3文字以上で入力してください！");
        put("Password không được để trống và có ít nhất 6 ký tự!", "パスワードは6文字以上で入力してください！");
        put("Mật khẩu hiện tại không được rỗng và có ít nhất 6 kí tự!", "現在のパスワードを6文字以上で入力してください！");
        put("Mật khẩu hiện tại không chính xác!", "現在のパスワードが正しくありません！");
        put("Mật khẩu mới không được rỗng và có ít nhất 6 kí tự!", "新しいパスワードを6文字以上で入力してください！");
        put("Nhập lại mật khẩu mới không được rỗng và có ít nhất 6 kí tự!", "確認用パスワードを6文字以上で入力してください！");
        put("Nhập lại mật khẩu mới không chính xác!", "確認用パスワードが一致しません！");
        put("Mã vai trò không được rỗng!", "権限コードを入力してください！");
        put("Tên vai trò không được rỗng!", "権限名を入力してください！");
        put("Trùng mã!", "コードが重複しています！");
        put("Tên danh mục không được rỗng!", "カテゴリ名を入力してください！");
        put("Tên đơn vị tính không được rỗng!", "単位名を入力してください！");
        put("Tên xuất xứ không được rỗng!", "原産国名を入力してください！");
        put("Khoảng năm không hợp lệ!", "年の範囲が無効です！");
        put("Năm phải là số nguyên hợp lệ!", "有効な年（整数）を入力してください！");
        put("Lỗi đọc file", "ファイルの読み込みエラー！");
        put("Lỗi đọc file!", "ファイルの読み込みエラー！");
        put("Lỗi nhập file!", "ファイルの取込エラー！");
        put("Lỗi chọn file!", "ファイルの選択エラー！");

        // UI-only ComboBox options (DB product/category/supplier/employee items are intentionally NOT here)
        COMBO_VI_TO_JA.put("Tất cả", "すべて");
        COMBO_VI_TO_JA.put("Mã", "コード");
        COMBO_VI_TO_JA.put("Tên", "名前");
        COMBO_VI_TO_JA.put("Tên khách hàng", "顧客名");
        COMBO_VI_TO_JA.put("Tên nhà cung cấp", "仕入先名");
        COMBO_VI_TO_JA.put("Tên nhân viên", "従業員名");
        COMBO_VI_TO_JA.put("Số điện thoại", "電話番号");
        COMBO_VI_TO_JA.put("Năm sinh", "生年");
        COMBO_VI_TO_JA.put("Username", "ユーザー名");
        COMBO_VI_TO_JA.put("Nam", "男性");
        COMBO_VI_TO_JA.put("Nữ", "女性");
        COMBO_VI_TO_JA.put("Tiền mặt", "現金");
        COMBO_VI_TO_JA.put("Chuyển khoản", "銀行振込");
        for (int m = 1; m <= 12; m++) {
            COMBO_VI_TO_JA.put("Tháng " + m, m + "月");
        }
    }

    private static void put(String vi, String ja) {
        VI_TO_JA.put(vi, ja);
    }

    public static Lang getCurrentLang() {
        return currentLang;
    }

    public static boolean isJapanese() {
        return currentLang == Lang.JA;
    }

    public static void addListener(Runnable listener) {
        listeners.add(listener);
    }

    public static void installGlobalHook() {
        if (hookInstalled) {
            return;
        }
        hookInstalled = true;
        updateOptionPaneDefaults();

        Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
            @Override
            public void eventDispatched(AWTEvent event) {
                if (event instanceof HierarchyEvent he
                        && (he.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0
                        && he.getComponent() instanceof Window w
                        && w.isShowing()) {
                    apply(w);
                    return;
                }
                Object src = event.getSource();
                if (src instanceof Window w) {
                    int id = event.getID();
                    if (id == WindowEvent.WINDOW_OPENED || id == ComponentEvent.COMPONENT_SHOWN) {
                        apply(w);
                    }
                }
            }
        }, AWTEvent.WINDOW_EVENT_MASK | AWTEvent.COMPONENT_EVENT_MASK | AWTEvent.HIERARCHY_EVENT_MASK);
    }

    public static void toggleLanguage() {
        setLanguage(currentLang == Lang.VI ? Lang.JA : Lang.VI);
    }

    public static void setLanguage(Lang lang) {
        if (lang == null || lang == currentLang) {
            return;
        }
        currentLang = lang;
        updateOptionPaneDefaults();

        for (Window w : Window.getWindows()) {
            if (w.isDisplayable()) {
                apply(w);
                w.revalidate();
                w.repaint();
            }
        }
        for (Runnable r : listeners) {
            try {
                r.run();
            } catch (Exception ignored) {
            }
        }
    }

    private static void updateOptionPaneDefaults() {
        if (isJapanese()) {
            Font jpPlain = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
            Font jpBtn = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
            UIManager.put("OptionPane.okButtonText", "OK");
            UIManager.put("OptionPane.cancelButtonText", "キャンセル");
            UIManager.put("OptionPane.yesButtonText", "はい");
            UIManager.put("OptionPane.noButtonText", "いいえ");
            UIManager.put("OptionPane.messageFont", jpPlain);
            UIManager.put("OptionPane.buttonFont", jpBtn);
        } else {
            Font viPlain = new Font("Roboto", Font.PLAIN, 14);
            Font viBtn = new Font("Roboto", Font.PLAIN, 13);
            UIManager.put("OptionPane.okButtonText", "OK");
            UIManager.put("OptionPane.cancelButtonText", "Hủy");
            UIManager.put("OptionPane.yesButtonText", "Có");
            UIManager.put("OptionPane.noButtonText", "Không");
            UIManager.put("OptionPane.messageFont", viPlain);
            UIManager.put("OptionPane.buttonFont", viBtn);
        }
    }

    public static String tr(String text) {
        if (text == null || !isJapanese()) {
            return text;
        }
        String direct = VI_TO_JA.get(text);
        if (direct != null) {
            return direct;
        }

        Matcher mRows = PATTERN_IMPORT_ROWS.matcher(text);
        if (mRows.matches()) {
            return "データ " + mRows.group(1) + " 行を追加できませんでした！";
        }
        Matcher mItems = PATTERN_IMPORT_ITEMS.matcher(text);
        if (mItems.matches()) {
            return "データ " + mItems.group(1) + " 件を追加できませんでした！";
        }
        Matcher mBirth = PATTERN_BIRTH_YEAR.matcher(text);
        if (mBirth.matches()) {
            return "生年は 1900 以上 " + mBirth.group(1) + " 以下で入力してください！";
        }
        Matcher mDayRange = PATTERN_DAY_RANGE.matcher(text);
        if (mDayRange.matches()) {
            return mDayRange.group(1) + "日〜" + mDayRange.group(2) + "日";
        }
        Matcher mMonth = PATTERN_MONTH_NUM.matcher(text);
        if (mMonth.matches()) {
            return mMonth.group(1) + "月";
        }
        Matcher mYear = PATTERN_YEAR_NUM.matcher(text);
        if (mYear.matches()) {
            return mYear.group(1) + "年";
        }
        if (text.startsWith("Không tìm thấy đường dẫn ")) {
            return "パスが見つかりません: " + text.substring("Không tìm thấy đường dẫn ".length());
        }
        if (text.startsWith("Lỗi khi ghi file ")) {
            return "ファイル書き込みエラー: " + text.substring("Lỗi khi ghi file ".length());
        }

        return text;
    }

    public static JButton createToggleButton(boolean sidebarStyle) {
        JButton btn = new JButton();
        btn.putClientProperty("i18n.toggleBtn", Boolean.TRUE);
        btn.setIcon(new FlatSVGIcon("./icon/language.svg"));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        btn.setFocusable(false);

        if (sidebarStyle) {
            btn.setBackground(new Color(230, 248, 246));
            btn.setForeground(new Color(0, 130, 130));
            btn.setBorderPainted(false);
            btn.setHorizontalAlignment(SwingConstants.LEADING);
            btn.setIconTextGap(16);
            btn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 12");
        } else {
            btn.setBackground(new Color(235, 250, 248));
            btn.setForeground(new Color(0, 140, 140));
            btn.setIconTextGap(8);
            btn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 18");
        }

        updateToggleButtonState(btn);
        btn.addActionListener(e -> toggleLanguage());
        return btn;
    }

    private static void updateToggleButtonState(AbstractButton btn) {
        if (isJapanese()) {
            btn.setText("Tiếng Việt (VN)");
            btn.setToolTipText("ベトナム語に切り替え / Chuyển sang tiếng Việt");
        } else {
            btn.setText("日本語 (JP)");
            btn.setToolTipText("Chuyển sang tiếng Nhật / 日本語に切り替え");
        }
        Font f = btn.getFont();
        int style = f != null ? f.getStyle() : Font.BOLD;
        int size = f != null ? f.getSize() : 13;
        btn.setFont(new Font(Font.SANS_SERIF, style, size));
    }

    public static void apply(Component root) {
        if (root == null) {
            return;
        }
        if (root instanceof Window w) {
            applyWindowTitle(w);
        }
        applyComponent(root);
        if (root instanceof Container container) {
            for (Component child : container.getComponents()) {
                apply(child);
            }
        }
    }

    private static void applyWindowTitle(Window w) {
        String title = null;
        if (w instanceof Frame f) {
            title = f.getTitle();
        } else if (w instanceof Dialog d) {
            title = d.getTitle();
        }
        if (title == null || title.isEmpty()) {
            return;
        }
        String last = windowLastTitles.get(w);
        if (last == null || !title.equals(last)) {
            if (VI_TO_JA.containsKey(title)) {
                windowViTitles.put(w, title);
            } else {
                windowViTitles.remove(w);
            }
        }
        String vi = windowViTitles.get(w);
        if (vi != null) {
            String target = isJapanese() ? VI_TO_JA.get(vi) : vi;
            if (w instanceof Frame f) {
                f.setTitle(target);
            } else if (w instanceof Dialog d) {
                d.setTitle(target);
            }
            windowLastTitles.put(w, target);
        }
    }

    private static void applyComponent(Component comp) {
        if (comp instanceof JDateChooser chooser) {
            chooser.setLocale(isJapanese() ? Locale.JAPAN : Locale.forLanguageTag("vi-VN"));
        }

        if (!(comp instanceof JComponent jc)) {
            return;
        }

        // Toggle button special handling
        if (jc instanceof AbstractButton ab && Boolean.TRUE.equals(jc.getClientProperty("i18n.toggleBtn"))) {
            updateToggleButtonState(ab);
            return;
        }

        // Preserve original font once, switch to composite SansSerif in JA mode (supports both JP & VI DB data)
        Font curFont = jc.getFont();
        if (curFont != null) {
            Font origFont = (Font) jc.getClientProperty("i18n.origFont");
            if (origFont == null) {
                origFont = curFont;
                jc.putClientProperty("i18n.origFont", origFont);
            }
            // Keep decorative logo font if it only displays ASCII ("AnhEmJ6")
            boolean keepLogoFont = (jc instanceof JLabel lbl) && "AnhEmJ6".equals(lbl.getText());
            if (!keepLogoFont) {
                if (isJapanese()) {
                    jc.setFont(new Font(Font.SANS_SERIF, origFont.getStyle(), origFont.getSize()));
                } else {
                    jc.setFont(origFont);
                }
            }
        }

        // Tooltip
        String tip = jc.getToolTipText();
        if (tip != null && !tip.isEmpty()) {
            String lastTip = (String) jc.getClientProperty("i18n.lastTip");
            if (lastTip == null || !tip.equals(lastTip)) {
                jc.putClientProperty("i18n.viTip", VI_TO_JA.containsKey(tip) ? tip : null);
            }
            String viTip = (String) jc.getClientProperty("i18n.viTip");
            if (viTip != null) {
                String targetTip = isJapanese() ? VI_TO_JA.get(viTip) : viTip;
                jc.setToolTipText(targetTip);
                jc.putClientProperty("i18n.lastTip", targetTip);
            }
        }

        // FlatLaf Placeholder
        Object phObj = jc.getClientProperty(FlatClientProperties.PLACEHOLDER_TEXT);
        if (phObj instanceof String ph && !ph.isEmpty()) {
            String lastPh = (String) jc.getClientProperty("i18n.lastPh");
            if (lastPh == null || !ph.equals(lastPh)) {
                jc.putClientProperty("i18n.viPh", VI_TO_JA.containsKey(ph) ? ph : null);
            }
            String viPh = (String) jc.getClientProperty("i18n.viPh");
            if (viPh != null) {
                String targetPh = isJapanese() ? VI_TO_JA.get(viPh) : viPh;
                jc.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, targetPh);
                jc.putClientProperty("i18n.lastPh", targetPh);
            }
        }

        // TitledBorder
        if (jc.getBorder() instanceof TitledBorder tb && tb.getTitle() != null) {
            String t = tb.getTitle();
            String lastBorder = (String) jc.getClientProperty("i18n.lastBorder");
            if (lastBorder == null || !t.equals(lastBorder)) {
                jc.putClientProperty("i18n.viBorder", VI_TO_JA.containsKey(t) ? t : null);
            }
            String viBorder = (String) jc.getClientProperty("i18n.viBorder");
            if (viBorder != null) {
                String target = isJapanese() ? VI_TO_JA.get(viBorder) : viBorder;
                tb.setTitle(target);
                jc.putClientProperty("i18n.lastBorder", target);
            }
        }

        // JLabel
        if (jc instanceof JLabel lbl) {
            String txt = lbl.getText();
            if (txt != null && !txt.isEmpty()) {
                String last = (String) lbl.getClientProperty("i18n.lastText");
                if (last == null || !txt.equals(last)) {
                    lbl.putClientProperty("i18n.viText", VI_TO_JA.containsKey(txt) ? txt : null);
                }
                String vi = (String) lbl.getClientProperty("i18n.viText");
                if (vi != null) {
                    String target = isJapanese() ? VI_TO_JA.get(vi) : vi;
                    lbl.setText(target);
                    lbl.putClientProperty("i18n.lastText", target);
                }
            }
        }

        // AbstractButton (JButton, JToggleButton, JCheckBox, JRadioButton, JMenuItem)
        if (jc instanceof AbstractButton btn) {
            String txt = btn.getText();
            if (txt != null && !txt.isEmpty()) {
                String last = (String) btn.getClientProperty("i18n.lastText");
                if (last == null || !txt.equals(last)) {
                    btn.putClientProperty("i18n.viText", VI_TO_JA.containsKey(txt) ? txt : null);
                }
                String vi = (String) btn.getClientProperty("i18n.viText");
                if (vi != null) {
                    String target = isJapanese() ? VI_TO_JA.get(vi) : vi;
                    btn.setText(target);
                    btn.putClientProperty("i18n.lastText", target);
                }
            }
        }

        // JTabbedPane
        if (jc instanceof JTabbedPane tabs) {
            int count = tabs.getTabCount();
            String[] viTabs = (String[]) tabs.getClientProperty("i18n.viTabs");
            String[] lastTabs = (String[]) tabs.getClientProperty("i18n.lastTabs");
            if (viTabs == null || viTabs.length != count) {
                viTabs = new String[count];
                lastTabs = new String[count];
                tabs.putClientProperty("i18n.viTabs", viTabs);
                tabs.putClientProperty("i18n.lastTabs", lastTabs);
            }
            for (int i = 0; i < count; i++) {
                String cur = tabs.getTitleAt(i);
                if (cur != null) {
                    if (lastTabs[i] == null || !cur.equals(lastTabs[i])) {
                        viTabs[i] = VI_TO_JA.containsKey(cur) ? cur : null;
                    }
                    if (viTabs[i] != null) {
                        String target = isJapanese() ? VI_TO_JA.get(viTabs[i]) : viTabs[i];
                        tabs.setTitleAt(i, target);
                        lastTabs[i] = target;
                    }
                }
            }
        }

        // JTable column headers (table row values from DB are intentionally NOT translated)
        if (jc instanceof JTable table) {
            JTableHeader th = table.getTableHeader();
            if (th != null) {
                Font hf = th.getFont();
                if (hf != null) {
                    Font origHf = (Font) th.getClientProperty("i18n.origFont");
                    if (origHf == null) {
                        origHf = hf;
                        th.putClientProperty("i18n.origFont", origHf);
                    }
                    th.setFont(isJapanese()
                            ? new Font(Font.SANS_SERIF, origHf.getStyle(), origHf.getSize())
                            : origHf);
                }
            }

            TableColumnModel cm = table.getColumnModel();
            int count = cm.getColumnCount();
            String[] viHeaders = (String[]) table.getClientProperty("i18n.viHeaders");
            String[] lastHeaders = (String[]) table.getClientProperty("i18n.lastHeaders");
            if (viHeaders == null || viHeaders.length != count) {
                viHeaders = new String[count];
                lastHeaders = new String[count];
                table.putClientProperty("i18n.viHeaders", viHeaders);
                table.putClientProperty("i18n.lastHeaders", lastHeaders);
            }
            for (int i = 0; i < count; i++) {
                TableColumn col = cm.getColumn(i);
                Object hv = col.getHeaderValue();
                if (hv != null) {
                    String cur = hv.toString();
                    if (lastHeaders[i] == null || !cur.equals(lastHeaders[i])) {
                        viHeaders[i] = VI_TO_JA.containsKey(cur) ? cur : null;
                    }
                    if (viHeaders[i] != null) {
                        String target = isJapanese() ? VI_TO_JA.get(viHeaders[i]) : viHeaders[i];
                        col.setHeaderValue(target);
                        lastHeaders[i] = target;
                    }
                }
            }
            if (th != null) {
                th.repaint();
            }
        }

        // JComboBox: translate UI option strings at render-time only so underlying values & DB values stay intact
        if (jc instanceof JComboBox<?> combo && javax.swing.SwingUtilities.getAncestorOfClass(javax.swing.JFileChooser.class, jc) == null) {
            if (!Boolean.TRUE.equals(combo.getClientProperty("i18n.rendererInstalled"))) {
                combo.putClientProperty("i18n.rendererInstalled", Boolean.TRUE);
                @SuppressWarnings("unchecked")
                JComboBox<Object> rawCombo = (JComboBox<Object>) combo;
                ListCellRenderer<? super Object> baseRenderer = rawCombo.getRenderer();
                rawCombo.setRenderer(new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                            boolean isSelected, boolean cellHasFocus) {
                        Object displayValue = value;
                        if (isJapanese() && value instanceof String s) {
                            String mapped = COMBO_VI_TO_JA.get(s);
                            if (mapped != null) {
                                displayValue = mapped;
                            }
                        }
                        Component c;
                        if (baseRenderer != null) {
                            c = baseRenderer.getListCellRendererComponent(list, displayValue, index, isSelected, cellHasFocus);
                        } else {
                            c = super.getListCellRendererComponent(list, displayValue, index, isSelected, cellHasFocus);
                        }
                        if (c.getFont() != null && isJapanese()) {
                            Font rf = c.getFont();
                            c.setFont(new Font(Font.SANS_SERIF, rf.getStyle(), rf.getSize()));
                        }
                        return c;
                    }
                });
            }
            combo.repaint();
        }
    }
}
