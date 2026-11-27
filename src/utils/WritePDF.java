package utils;

import java.awt.Desktop;
import java.awt.FileDialog;
import java.awt.Point;
import java.awt.Rectangle;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.FontSelector;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import entities.ChiTietHoaDon;
import entities.ChiTietPhieuNhap;
import entities.HoaDon;
import entities.PhieuNhap;

public class WritePDF {

	private DecimalFormat formatter = new DecimalFormat("###,###,###", DecimalFormatSymbols.getInstance(Locale.US));
	private SimpleDateFormat formatDate = new SimpleDateFormat("dd/MM/yyyy HH:mm");
	private Document document = new Document();
	private FileOutputStream file;
	private JFrame jf = new JFrame();
	private FileDialog fd = new FileDialog(jf, LanguageManager.tr("Xuất pdf"), FileDialog.SAVE);
	private FontSelector selectorNormal10 = new FontSelector();
	private FontSelector selectorBold15 = new FontSelector();
	private FontSelector selectorBold25 = new FontSelector();
	private FontSelector selectorBoldItalic15 = new FontSelector();

	public WritePDF() {
		try {
			BaseFont bfViNormal = BaseFont.createFont("lib/TimesNewRoman/SVN-Times New Roman.ttf",
					BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
			BaseFont bfViBold = BaseFont.createFont("lib/TimesNewRoman/SVN-Times New Roman Bold.ttf",
					BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
			BaseFont bfViBoldItalic = BaseFont.createFont("lib/TimesNewRoman/SVN-Times New Roman Bold Italic.ttf",
					BaseFont.IDENTITY_H, BaseFont.EMBEDDED);

			selectorNormal10.addFont(new Font(bfViNormal, 12, Font.NORMAL));
			selectorBold15.addFont(new Font(bfViBold, 15, Font.NORMAL));
			selectorBold25.addFont(new Font(bfViBold, 25, Font.NORMAL));
			selectorBoldItalic15.addFont(new Font(bfViBoldItalic, 15, Font.NORMAL));

			File jpFontFile = new File("C:/Windows/Fonts/msgothic.ttc");
			if (jpFontFile.exists()) {
				BaseFont bfJp = BaseFont.createFont("C:/Windows/Fonts/msgothic.ttc,0",
						BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
				selectorNormal10.addFont(new Font(bfJp, 11, Font.NORMAL));
				selectorBold15.addFont(new Font(bfJp, 14, Font.BOLD));
				selectorBold25.addFont(new Font(bfJp, 22, Font.BOLD));
				selectorBoldItalic15.addFont(new Font(bfJp, 13, Font.BOLDITALIC));
			}
		} catch (DocumentException | FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException ex) {
			Logger.getLogger(WritePDF.class.getName()).log(Level.SEVERE, null, ex);
		}
	}

	private Phrase pNormal(String text) {
		return selectorNormal10.process(text != null ? text : "");
	}

	private Phrase pBold15(String text) {
		return selectorBold15.process(text != null ? text : "");
	}

	private Phrase pBold25(String text) {
		return selectorBold25.process(text != null ? text : "");
	}

	private Phrase pBoldItalic15(String text) {
		return selectorBoldItalic15.process(text != null ? text : "");
	}

	public void chooseURL(String url) {
		try {
			document.close();
			document = new Document();
			file = new FileOutputStream(url);
			PdfWriter.getInstance(document, file);
			document.open();
		} catch (FileNotFoundException ex) {
			JOptionPane.showMessageDialog(null, LanguageManager.tr("Không tìm thấy đường dẫn " + url));
		} catch (DocumentException ex) {
			JOptionPane.showMessageDialog(null, LanguageManager.tr("Lỗi chọn file!"));
		}
	}

	public void setTitle(String title) {
		try {
			Paragraph pdfTitle = new Paragraph(pBold25(title));
			pdfTitle.setAlignment(Element.ALIGN_CENTER);
			document.add(pdfTitle);
			document.add(Chunk.NEWLINE);
		} catch (DocumentException ex) {
			ex.printStackTrace();
		}
	}

	public String getFile(String name) {
		fd.pack();
		fd.setSize(800, 600);
		fd.validate();
		Rectangle rect = jf.getContentPane().getBounds();
		double width = fd.getBounds().getWidth();
		double height = fd.getBounds().getHeight();
		double x = rect.getCenterX() - (width / 2);
		double y = rect.getCenterY() - (height / 2);
		Point leftCorner = new Point();
		leftCorner.setLocation(x, y);
		fd.setLocation(leftCorner);
		fd.setFile(name);
		fd.setVisible(true);
		String url = fd.getDirectory() + fd.getFile();
		if (url.equals("null")) {
			return null;
		}
		return url;
	}

	public void openFile(String file) {
		try {
			File path = new File(file);
			Desktop.getDesktop().open(path);
		} catch (IOException e) {
			System.out.println(e);
		}
	}

	public static Chunk createWhiteSpace(int length) {
		StringBuilder builder = new StringBuilder();
		for (int i = 0; i < length; i++) {
			builder.append(" ");
		}
		return new Chunk(builder.toString());
	}

	public void printPhieuNhap(PhieuNhap phieuNhap, List<ChiTietPhieuNhap> listCTPN) {
		String url = "";
		try {
			fd.setTitle(LanguageManager.tr("In phiếu nhập"));
			fd.setLocationRelativeTo(null);
			url = getFile(phieuNhap.getId());
			if (url == null || url.equals("nullnull")) {
				return;
			}
			url = url + ".pdf";
			file = new FileOutputStream(url);
			document = new Document();
			PdfWriter writer = PdfWriter.getInstance(document, file);
			document.open();

			Paragraph company = new Paragraph();
			company.add(pBold15(LanguageManager.tr("Hiệu thuốc tây AE 6")));
			company.add(createWhiteSpace(15));
			Date today = new Date(System.currentTimeMillis());
			company.add(pNormal(LanguageManager.tr("Thời gian in phiếu: ") + formatDate.format(today)));
			company.setAlignment(Element.ALIGN_LEFT);
			document.add(company);

			document.add(Chunk.NEWLINE);
			Paragraph header = new Paragraph(pBold25(LanguageManager.tr("THÔNG TIN PHIẾU NHẬP")));
			header.setAlignment(Element.ALIGN_CENTER);
			document.add(header);

			Paragraph paragraph1 = new Paragraph(pNormal(LanguageManager.tr("Mã phiếu: ") + phieuNhap.getId()));
			Paragraph paragraph2 = new Paragraph(pNormal(LanguageManager.tr("Nhà cung cấp: ") + phieuNhap.getNcc().getTen()));
			Paragraph paragraph3 = new Paragraph(pNormal(LanguageManager.tr("Người thực hiện: ") + phieuNhap.getNhanVien().getHoTen()));
			Paragraph paragraph4 = new Paragraph(pNormal(LanguageManager.tr("Thời gian: ") + formatDate.format(phieuNhap.getThoiGian())));
			document.add(paragraph1);
			document.add(paragraph2);
			document.add(paragraph3);
			document.add(paragraph4);
			document.add(Chunk.NEWLINE);

			PdfPTable table = new PdfPTable(5);
			table.setWidthPercentage(100);
			table.setWidths(new float[] { 40f, 20f, 20f, 20f, 20f });

			table.addCell(new PdfPCell(pBold15(LanguageManager.tr("Tên thuốc"))));
			table.addCell(new PdfPCell(pBold15(LanguageManager.tr("Đơn vị tính"))));
			table.addCell(new PdfPCell(pBold15(LanguageManager.tr("Đơn giá"))));
			table.addCell(new PdfPCell(pBold15(LanguageManager.tr("Số lượng"))));
			table.addCell(new PdfPCell(pBold15(LanguageManager.tr("Thành tiền"))));
			for (int i = 0; i < 5; i++) {
				table.addCell(new PdfPCell(new Phrase("")));
			}

			for (ChiTietPhieuNhap ctpn : listCTPN) {
				table.addCell(new PdfPCell(pNormal(ctpn.getThuoc().getTenThuoc())));
				table.addCell(new PdfPCell(pNormal(ctpn.getThuoc().getDonViTinh().toString())));
				table.addCell(new PdfPCell(pNormal(formatter.format(ctpn.getDonGia()) + "đ")));
				table.addCell(new PdfPCell(pNormal(String.valueOf(ctpn.getSoLuong()))));
				table.addCell(new PdfPCell(pNormal(formatter.format(ctpn.getDonGia() * ctpn.getSoLuong()) + "đ")));
			}

			document.add(table);
			document.add(Chunk.NEWLINE);

			Paragraph paraTongThanhToan = new Paragraph(
					pBold15(LanguageManager.tr("Tổng thành tiền: ") + formatter.format(phieuNhap.getTongTien()) + "đ"));
			paraTongThanhToan.setIndentationLeft(260);

			document.add(paraTongThanhToan);
			document.add(Chunk.NEWLINE);
			document.add(Chunk.NEWLINE);
			Paragraph paragraph = new Paragraph();
			paragraph.setIndentationLeft(22);
			paragraph.add(pBoldItalic15(LanguageManager.tr("Người lập phiếu")));
			paragraph.add(createWhiteSpace(30));
			paragraph.add(pBoldItalic15(LanguageManager.tr("Người giao")));
			paragraph.add(createWhiteSpace(30));
			paragraph.add(pBoldItalic15(LanguageManager.tr("Nhà cung cấp")));

			Paragraph sign = new Paragraph();
			sign.setIndentationLeft(20);
			sign.add(pNormal(LanguageManager.tr("(Ký và ghi rõ họ tên)")));
			sign.add(createWhiteSpace(25));
			sign.add(pNormal(LanguageManager.tr("(Ký và ghi rõ họ tên)")));
			sign.add(createWhiteSpace(23));
			sign.add(pNormal(LanguageManager.tr("(Ký và ghi rõ họ tên)")));

			document.add(paragraph);
			document.add(sign);
			document.close();
			writer.close();
			openFile(url);

		} catch (DocumentException | FileNotFoundException ex) {
			JOptionPane.showMessageDialog(null, LanguageManager.tr("Lỗi khi ghi file " + url));
		}
	}

	public void printHoaDon(HoaDon hoaDon, List<ChiTietHoaDon> listCTHD) {
		String url = "";
		try {
			fd.setTitle(LanguageManager.tr("In hóa đơn"));
			fd.setLocationRelativeTo(null);
			url = getFile(hoaDon.getId());
			if (url == null || url.equals("nullnull")) {
				return;
			}
			url = url + ".pdf";
			file = new FileOutputStream(url);
			document = new Document();
			PdfWriter writer = PdfWriter.getInstance(document, file);
			document.open();

			Paragraph company = new Paragraph();
			company.add(pBold15(LanguageManager.tr("Hiệu thuốc tây AE J6")));
			company.add(createWhiteSpace(15));
			Date today = new Date(System.currentTimeMillis());
			company.add(pNormal(LanguageManager.tr("Thời gian in phiếu: ") + formatDate.format(today)));
			company.setAlignment(Element.ALIGN_LEFT);
			document.add(company);

			document.add(Chunk.NEWLINE);
			Paragraph header = new Paragraph(pBold25(LanguageManager.tr("THÔNG TIN HÓA ĐƠN")));
			header.setAlignment(Element.ALIGN_CENTER);
			document.add(header);

			Paragraph paragraph1 = new Paragraph(pNormal(LanguageManager.tr("Mã phiếu: ") + hoaDon.getId()));
			Paragraph paragraph2 = new Paragraph(pNormal(LanguageManager.tr("Khách hàng: ") + hoaDon.getKhachHang().getHoTen()));
			Paragraph paragraph3 = new Paragraph(pNormal(LanguageManager.tr("Người thực hiện: ") + hoaDon.getNhanVien().getHoTen()));
			Paragraph paragraph4 = new Paragraph(pNormal(LanguageManager.tr("Thời gian: ") + formatDate.format(hoaDon.getThoiGian())));
			document.add(paragraph1);
			document.add(paragraph2);
			document.add(paragraph3);
			document.add(paragraph4);
			document.add(Chunk.NEWLINE);

			PdfPTable table = new PdfPTable(5);
			table.setWidthPercentage(100);
			table.setWidths(new float[] { 40f, 20f, 20f, 20f, 20f });

			table.addCell(new PdfPCell(pBold15(LanguageManager.tr("Tên thuốc"))));
			table.addCell(new PdfPCell(pBold15(LanguageManager.tr("Đơn vị tính"))));
			table.addCell(new PdfPCell(pBold15(LanguageManager.tr("Đơn giá"))));
			table.addCell(new PdfPCell(pBold15(LanguageManager.tr("Số lượng"))));
			table.addCell(new PdfPCell(pBold15(LanguageManager.tr("Thành tiền"))));
			for (int i = 0; i < 5; i++) {
				table.addCell(new PdfPCell(new Phrase("")));
			}

			for (ChiTietHoaDon cthd : listCTHD) {
				table.addCell(new PdfPCell(pNormal(cthd.getThuoc().getTenThuoc())));
				table.addCell(new PdfPCell(pNormal(cthd.getThuoc().getDonViTinh().toString())));
				table.addCell(new PdfPCell(pNormal(formatter.format(cthd.getDonGia()) + "đ")));
				table.addCell(new PdfPCell(pNormal(String.valueOf(cthd.getSoLuong()))));
				table.addCell(new PdfPCell(pNormal(formatter.format(cthd.getDonGia() * cthd.getSoLuong()) + "đ")));
			}

			document.add(table);
			document.add(Chunk.NEWLINE);

			Paragraph paraTongThanhToan = new Paragraph(
					pBold15(LanguageManager.tr("Tổng thành tiền: ") + formatter.format(hoaDon.getTongTien()) + "đ"));
			paraTongThanhToan.setIndentationLeft(260);

			document.add(paraTongThanhToan);
			document.add(Chunk.NEWLINE);
			document.add(Chunk.NEWLINE);
			Paragraph paragraph = new Paragraph();
			paragraph.setIndentationLeft(22);
			paragraph.add(pBoldItalic15(LanguageManager.tr("Người lập phiếu")));
			paragraph.add(createWhiteSpace(30));
			paragraph.add(pBoldItalic15(LanguageManager.tr("Người giao")));
			paragraph.add(createWhiteSpace(30));
			paragraph.add(pBoldItalic15(LanguageManager.tr("Khách hàng")));

			Paragraph sign = new Paragraph();
			sign.setIndentationLeft(20);
			sign.add(pNormal(LanguageManager.tr("(Ký và ghi rõ họ tên)")));
			sign.add(createWhiteSpace(25));
			sign.add(pNormal(LanguageManager.tr("(Ký và ghi rõ họ tên)")));
			sign.add(createWhiteSpace(23));
			sign.add(pNormal(LanguageManager.tr("(Ký và ghi rõ họ tên)")));

			document.add(paragraph);
			document.add(sign);
			document.close();
			writer.close();
			openFile(url);

		} catch (DocumentException | FileNotFoundException ex) {
			JOptionPane.showMessageDialog(null, LanguageManager.tr("Lỗi khi ghi file " + url));
		}
	}

}
