package com.example.quanlythuvien.activity;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quanlythuvien.R;
import com.example.quanlythuvien.dao.SachDAO;
import com.example.quanlythuvien.dao.TheLoaiDAO;
import com.example.quanlythuvien.model.Sach;
import com.example.quanlythuvien.model.TheLoai;
import com.example.quanlythuvien.utils.BookCoverHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Man 3: Chi tiet dau sach (Goi 3).
 * Hien thi anh bia drawable, the loai, ton kho, mo ta trong ScrollView;
 * ho tro nut gui yeu cau muon sach (Goi 4), Implicit Intent (ACTION_SEND, ACTION_DIAL)
 * va chuyen nhanh Sach truoc / Sach sau (weightSum="2").
 */
public class ChiTietSachActivity extends AppCompatActivity implements View.OnClickListener {

    public static final String EXTRA_MA_SACH = "maSach";
    public static final String EXTRA_DANH_SACH_MA_SACH = "danhSachMaSach";
    public static final String EXTRA_VI_TRI = "viTriHienTai";
    public static final String EXTRA_MA_NGUOI_DUNG = "maNguoiDung";

    private ImageView imgQuayLai;
    private ImageView imgAnhBiaChiTiet;
    private TextView tvMaSachHeader;
    private TextView tvNhanNoiBat;
    private TextView tvTheLoai;
    private TextView tvTenSach;
    private TextView tvTacGia;
    private TextView tvNxbNam;
    private TextView tvTonKho;
    private TextView tvMoTa;
    private TextView tvViTriSach;

    private Button btnChiaSeHeader;
    private Button btnGuiYeuCauMuon;
    private Button btnChiaSeSach;
    private Button btnGoiThuThu;
    private Button btnSachTruoc;
    private Button btnSachSau;

    private SachDAO sachDAO;
    private TheLoaiDAO theLoaiDAO;

    private final List<Integer> danhSachMaSach = new ArrayList<>();
    private final Map<Integer, String> mapTenTheLoai = new HashMap<>();

    private int viTriHienTai = 0;
    private int maNguoiDung = 2;
    private Sach sachHienTai;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chi_tiet_sach);

        apDungSystemBarInsets();

        sachDAO = new SachDAO(this);
        theLoaiDAO = new TheLoaiDAO(this);

        anhXaView();
        khoiTaoDanhSachDieuHuong();
    }

    private void apDungSystemBarInsets() {
        View root = findViewById(R.id.root_chi_tiet_sach);
        ViewCompat.setOnApplyWindowInsetsListener(root, new androidx.core.view.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            }
        });
    }

    private void anhXaView() {
        imgQuayLai = findViewById(R.id.img_quay_lai);
        imgAnhBiaChiTiet = findViewById(R.id.img_anh_bia_chi_tiet);
        tvMaSachHeader = findViewById(R.id.tv_ma_sach_header);
        tvNhanNoiBat = findViewById(R.id.tv_nhan_noi_bat_ct);
        tvTheLoai = findViewById(R.id.tv_the_loai_ct);
        tvTenSach = findViewById(R.id.tv_ten_sach_ct);
        tvTacGia = findViewById(R.id.tv_tac_gia_ct);
        tvNxbNam = findViewById(R.id.tv_nxb_nam_ct);
        tvTonKho = findViewById(R.id.tv_ton_kho_ct);
        tvMoTa = findViewById(R.id.tv_mo_ta_sach);
        tvViTriSach = findViewById(R.id.tv_vi_tri_sach);

        btnChiaSeHeader = findViewById(R.id.btn_chia_se_header);
        btnGuiYeuCauMuon = findViewById(R.id.btn_gui_yeu_cau_muon);
        btnChiaSeSach = findViewById(R.id.btn_chia_se_sach);
        btnGoiThuThu = findViewById(R.id.btn_goi_thu_thu);
        btnSachTruoc = findViewById(R.id.btn_sach_truoc);
        btnSachSau = findViewById(R.id.btn_sach_sau);

        imgQuayLai.setOnClickListener(this);
        btnChiaSeHeader.setOnClickListener(this);
        btnGuiYeuCauMuon.setOnClickListener(this);
        btnChiaSeSach.setOnClickListener(this);
        btnGoiThuThu.setOnClickListener(this);
        btnSachTruoc.setOnClickListener(this);
        btnSachSau.setOnClickListener(this);
    }

    private void khoiTaoDanhSachDieuHuong() {
        danhSachMaSach.clear();
        Intent intent = getIntent();
        int maSachTruyenVao = -1;
        if (intent != null) {
            maNguoiDung = intent.getIntExtra(EXTRA_MA_NGUOI_DUNG, 2);
            maSachTruyenVao = intent.getIntExtra(EXTRA_MA_SACH, -1);
            ArrayList<Integer> dsIntent = intent.getIntegerArrayListExtra(EXTRA_DANH_SACH_MA_SACH);
            if (dsIntent != null && !dsIntent.isEmpty()) {
                danhSachMaSach.addAll(dsIntent);
            }
            viTriHienTai = intent.getIntExtra(EXTRA_VI_TRI, -1);
        }

        if (danhSachMaSach.isEmpty()) {
            List<Sach> tatCa = sachDAO.getAll();
            for (Sach s : tatCa) {
                danhSachMaSach.add(s.getMaSach());
            }
        }

        if (danhSachMaSach.isEmpty()) {
            Toast.makeText(this, R.string.goi3_msg_book_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (viTriHienTai < 0 || viTriHienTai >= danhSachMaSach.size()) {
            viTriHienTai = 0;
            if (maSachTruyenVao != -1) {
                for (int i = 0; i < danhSachMaSach.size(); i++) {
                    if (danhSachMaSach.get(i) == maSachTruyenVao) {
                        viTriHienTai = i;
                        break;
                    }
                }
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        napMapTheLoai();
        hienThiSachHienTai();
    }

    private void napMapTheLoai() {
        mapTenTheLoai.clear();
        List<TheLoai> dsTheLoai = theLoaiDAO.getAll();
        for (TheLoai tl : dsTheLoai) {
            mapTenTheLoai.put(tl.getMaTheLoai(), tl.getTenTheLoai());
        }
    }

    private void hienThiSachHienTai() {
        if (danhSachMaSach.isEmpty()) {
            return;
        }
        if (viTriHienTai < 0) {
            viTriHienTai = 0;
        } else if (viTriHienTai >= danhSachMaSach.size()) {
            viTriHienTai = danhSachMaSach.size() - 1;
        }

        int maSach = danhSachMaSach.get(viTriHienTai);
        sachHienTai = sachDAO.getById(maSach);
        if (sachHienTai == null) {
            Toast.makeText(this, R.string.goi3_msg_book_not_found, Toast.LENGTH_SHORT).show();
            return;
        }

        String maCode = sachHienTai.getMaCode() != null ? sachHienTai.getMaCode() : "";
        tvMaSachHeader.setText(getString(R.string.goi3_detail_code_format, maCode));

        imgAnhBiaChiTiet.setImageResource(
                BookCoverHelper.resolveCoverDrawable(this, sachHienTai.getAnhBia())
        );
        tvNhanNoiBat.setVisibility(sachHienTai.getNoiBat() == 1 ? View.VISIBLE : View.GONE);

        String tenTheLoai = layTenTheLoaiHienTai();
        tvTheLoai.setText(tenTheLoai);
        tvTenSach.setText(sachHienTai.getTenSach());
        tvTacGia.setText(getString(R.string.goi3_detail_author_format, sachHienTai.getTacGia()));

        String nxb = sachHienTai.getNhaXuatBan();
        Integer nam = sachHienTai.getNamXuatBan();
        if (nxb != null && !nxb.trim().isEmpty() && nam != null) {
            tvNxbNam.setText(getString(R.string.goi3_detail_publisher_format, nxb.trim(), String.valueOf(nam)));
            tvNxbNam.setVisibility(View.VISIBLE);
        } else if (nxb != null && !nxb.trim().isEmpty()) {
            tvNxbNam.setText(getString(R.string.goi3_detail_publisher_only_format, nxb.trim()));
            tvNxbNam.setVisibility(View.VISIBLE);
        } else {
            tvNxbNam.setVisibility(View.GONE);
        }

        if (sachHienTai.getSoLuongCon() > 0) {
            tvTonKho.setText(getString(
                    R.string.goi3_detail_stock_available_format,
                    sachHienTai.getSoLuongCon(),
                    sachHienTai.getTongSoLuong()
            ));
            tvTonKho.setTextColor(ContextCompat.getColor(this, R.color.colorSuccess));
            tvTonKho.setBackgroundResource(R.drawable.bg_stock_ok_goi3);

            btnGuiYeuCauMuon.setText(R.string.goi3_btn_send_borrow);
            btnGuiYeuCauMuon.setBackgroundResource(R.drawable.bg_btn_accent_goi3);
            btnGuiYeuCauMuon.setAlpha(1.0f);
        } else {
            tvTonKho.setText(getString(
                    R.string.goi3_detail_stock_out_format,
                    sachHienTai.getTongSoLuong()
            ));
            tvTonKho.setTextColor(ContextCompat.getColor(this, R.color.colorDanger));
            tvTonKho.setBackgroundResource(R.drawable.bg_stock_out_goi3);

            btnGuiYeuCauMuon.setText(R.string.goi3_btn_out_of_stock);
            btnGuiYeuCauMuon.setBackgroundResource(R.drawable.bg_btn_primary_goi3);
            btnGuiYeuCauMuon.setAlpha(0.55f);
        }

        String moTa = sachHienTai.getMoTa();
        if (moTa != null && !moTa.trim().isEmpty()) {
            tvMoTa.setText(moTa.trim());
        } else {
            tvMoTa.setText(R.string.goi3_detail_no_desc);
        }

        capNhatTrangThaiNutDieuHuong();
    }

    private String layTenTheLoaiHienTai() {
        if (sachHienTai != null
                && sachHienTai.getMaTheLoai() != null
                && mapTenTheLoai.containsKey(sachHienTai.getMaTheLoai())) {
            return mapTenTheLoai.get(sachHienTai.getMaTheLoai());
        }
        return getString(R.string.goi3_category_unknown);
    }

    private void capNhatTrangThaiNutDieuHuong() {
        int tong = danhSachMaSach.size();
        tvViTriSach.setText(getString(R.string.goi3_position_format, viTriHienTai + 1, tong));

        boolean coSachTruoc = viTriHienTai > 0;
        boolean coSachSau = viTriHienTai < tong - 1;

        btnSachTruoc.setEnabled(coSachTruoc);
        btnSachTruoc.setAlpha(coSachTruoc ? 1.0f : 0.45f);

        btnSachSau.setEnabled(coSachSau);
        btnSachSau.setAlpha(coSachSau ? 1.0f : 0.45f);
    }

    private void xuLySachTruoc() {
        if (viTriHienTai > 0) {
            viTriHienTai--;
            hienThiSachHienTai();
        } else {
            Toast.makeText(this, R.string.goi3_msg_first_book, Toast.LENGTH_SHORT).show();
        }
    }

    private void xuLySachSau() {
        if (viTriHienTai < danhSachMaSach.size() - 1) {
            viTriHienTai++;
            hienThiSachHienTai();
        } else {
            Toast.makeText(this, R.string.goi3_msg_last_book, Toast.LENGTH_SHORT).show();
        }
    }

    private void xuLyGuiYeuCauMuon() {
        if (sachHienTai == null) {
            return;
        }
        if (sachHienTai.getSoLuongCon() <= 0) {
            Toast.makeText(this, R.string.goi3_msg_out_of_stock, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Class<?> taoPhieuClass = Class.forName("com.example.quanlythuvien.activity.TaoPhieuMuonActivity");
            Intent intent = new Intent(ChiTietSachActivity.this, taoPhieuClass);
            intent.putExtra(EXTRA_MA_SACH, sachHienTai.getMaSach());
            intent.putExtra(EXTRA_MA_NGUOI_DUNG, maNguoiDung);
            startActivity(intent);
        } catch (ClassNotFoundException e) {
            Toast.makeText(
                    this,
                    getString(R.string.goi3_msg_screen_unavailable, getString(R.string.goi3_nav_loan)),
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void xuLyChiaSeSach() {
        if (sachHienTai == null) {
            return;
        }
        String tinhTrang = sachHienTai.getSoLuongCon() > 0
                ? getString(R.string.goi3_stock_available, sachHienTai.getSoLuongCon(), sachHienTai.getTongSoLuong())
                : getString(R.string.goi3_stock_out, sachHienTai.getTongSoLuong());
        String moTa = (sachHienTai.getMoTa() != null && !sachHienTai.getMoTa().trim().isEmpty())
                ? sachHienTai.getMoTa().trim()
                : getString(R.string.goi3_detail_no_desc);

        String noiDung = getString(
                R.string.goi3_share_body_format,
                sachHienTai.getTenSach(),
                sachHienTai.getMaCode(),
                sachHienTai.getTacGia(),
                layTenTheLoaiHienTai(),
                tinhTrang,
                moTa
        );

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(
                Intent.EXTRA_SUBJECT,
                getString(R.string.goi3_share_subject_format, sachHienTai.getTenSach())
        );
        shareIntent.putExtra(Intent.EXTRA_TEXT, noiDung);
        startActivity(Intent.createChooser(shareIntent, getString(R.string.goi3_share_chooser_title)));
    }

    private void xuLyGoiThuThu() {
        String soDienThoai = getString(R.string.goi3_librarian_phone);
        Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + soDienThoai));
        try {
            startActivity(dialIntent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.goi3_msg_no_dialer, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.img_quay_lai) {
            finish();
        } else if (id == R.id.btn_chia_se_header || id == R.id.btn_chia_se_sach) {
            xuLyChiaSeSach();
        } else if (id == R.id.btn_gui_yeu_cau_muon) {
            xuLyGuiYeuCauMuon();
        } else if (id == R.id.btn_goi_thu_thu) {
            xuLyGoiThuThu();
        } else if (id == R.id.btn_sach_truoc) {
            xuLySachTruoc();
        } else if (id == R.id.btn_sach_sau) {
            xuLySachSau();
        }
    }
}
