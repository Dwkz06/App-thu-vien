package com.example.quanlythuvien.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quanlythuvien.R;
import com.example.quanlythuvien.adapter.SachDocGiaAdapter;
import com.example.quanlythuvien.dao.PhieuMuonDAO;
import com.example.quanlythuvien.dao.SachDAO;
import com.example.quanlythuvien.dao.TheLoaiDAO;
import com.example.quanlythuvien.model.Sach;
import com.example.quanlythuvien.model.TheLoai;
import com.example.quanlythuvien.utils.BookCoverHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Man 2: Trang chu Doc gia (Goi 3).
 * Ho tro AutoCompleteTextView (threshold=1), Spinner loc the loai,
 * ke Sach moi & Noi bat (HorizontalScrollView), ListView + Custom BaseAdapter
 * va thanh dieu huong day 4 muc nhung bang include.
 */
public class HomeDocGiaActivity extends AppCompatActivity implements View.OnClickListener {

    public static final String EXTRA_MA_NGUOI_DUNG = "maNguoiDung";
    public static final String EXTRA_HO_TEN = "hoTen";

    private TextView tvXinChaoDocGia;
    private TextView tvSoLuongKetQua;
    private TextView tvRongSach;
    private AutoCompleteTextView actvTimKiemSach;
    private Button btnTimKiem;
    private Button btnDoiMatKhau;
    private Spinner spLocTheLoai;
    private LinearLayout llKeSachNoiBat;
    private ListView lvDanhSachSach;

    private View btnNavTrangChu;
    private View btnNavPhieuMuon;
    private View btnNavLichSu;
    private View btnNavTaiKhoan;

    private SachDAO sachDAO;
    private TheLoaiDAO theLoaiDAO;
    private PhieuMuonDAO phieuMuonDAO;

    private final List<Sach> danhSachSachHienThi = new ArrayList<>();
    private final List<TheLoai> danhSachTheLoai = new ArrayList<>();
    private final List<String> danhSachGoiY = new ArrayList<>();
    private final Map<Integer, String> mapTenTheLoai = new HashMap<>();

    private SachDocGiaAdapter sachAdapter;
    private ArrayAdapter<String> goiYAdapter;

    private int maNguoiDung = 2;
    private String tenDocGia;
    private int maTheLoaiDangChon = 0;
    private boolean dangNapSpinner = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_doc_gia);

        apDungSystemBarInsets();

        sachDAO = new SachDAO(this);
        theLoaiDAO = new TheLoaiDAO(this);
        phieuMuonDAO = new PhieuMuonDAO(this);

        docThongTinNguoiDung();
        anhXaView();
        khoiTaoAdapterVaSuKien();
    }

    private void apDungSystemBarInsets() {
        View root = findViewById(R.id.root_home_doc_gia);
        ViewCompat.setOnApplyWindowInsetsListener(root, new androidx.core.view.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            }
        });
    }

    private void docThongTinNguoiDung() {
        Intent intent = getIntent();
        if (intent != null) {
            maNguoiDung = intent.getIntExtra(EXTRA_MA_NGUOI_DUNG, 2);
            tenDocGia = intent.getStringExtra(EXTRA_HO_TEN);
        }
        if (tenDocGia == null || tenDocGia.trim().isEmpty()) {
            tenDocGia = getString(R.string.goi3_default_reader_name);
        }
    }

    private void anhXaView() {
        tvXinChaoDocGia = findViewById(R.id.tv_xin_chao_doc_gia);
        tvSoLuongKetQua = findViewById(R.id.tv_so_luong_ket_qua);
        tvRongSach = findViewById(R.id.tv_rong_sach);
        actvTimKiemSach = findViewById(R.id.actv_tim_kiem_sach);
        btnTimKiem = findViewById(R.id.btn_tim_kiem);
        btnDoiMatKhau = findViewById(R.id.btn_doi_mat_khau);
        spLocTheLoai = findViewById(R.id.sp_loc_the_loai);
        llKeSachNoiBat = findViewById(R.id.ll_ke_sach_noi_bat);
        lvDanhSachSach = findViewById(R.id.lv_danh_sach_sach);

        btnNavTrangChu = findViewById(R.id.btn_nav_trang_chu);
        btnNavPhieuMuon = findViewById(R.id.btn_nav_phieu_muon);
        btnNavLichSu = findViewById(R.id.btn_nav_lich_su);
        btnNavTaiKhoan = findViewById(R.id.btn_nav_tai_khoan);

        tvXinChaoDocGia.setText(getString(R.string.goi3_greeting_format, tenDocGia));

        btnTimKiem.setOnClickListener(this);
        btnDoiMatKhau.setOnClickListener(this);
        btnNavTrangChu.setOnClickListener(this);
        btnNavPhieuMuon.setOnClickListener(this);
        btnNavLichSu.setOnClickListener(this);
        btnNavTaiKhoan.setOnClickListener(this);
    }

    private void khoiTaoAdapterVaSuKien() {
        sachAdapter = new SachDocGiaAdapter(this, R.layout.item_sach_doc_gia, danhSachSachHienThi);
        lvDanhSachSach.setAdapter(sachAdapter);

        goiYAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                danhSachGoiY
        );
        actvTimKiemSach.setThreshold(1);
        actvTimKiemSach.setAdapter(goiYAdapter);

        actvTimKiemSach.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                locDanhSachSach();
            }
        });

        actvTimKiemSach.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    actvTimKiemSach.dismissDropDown();
                    locDanhSachSach();
                    return true;
                }
                return false;
            }
        });

        actvTimKiemSach.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                locDanhSachSach();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        spLocTheLoai.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (dangNapSpinner) {
                    return;
                }
                if (position >= 0 && position < danhSachTheLoai.size()) {
                    int maMoi = danhSachTheLoai.get(position).getMaTheLoai();
                    if (maMoi != maTheLoaiDangChon) {
                        maTheLoaiDangChon = maMoi;
                        locDanhSachSach();
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        lvDanhSachSach.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                moChiTietSachTuDanhSach(danhSachSachHienThi, position);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        capNhatPhieuQuaHan();
        napToanBoDuLieu();
    }

    private void capNhatPhieuQuaHan() {
        String homNayIso = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        phieuMuonDAO.markOverdue(homNayIso);
    }

    private void napToanBoDuLieu() {
        List<Sach> tatCaSach = sachDAO.getAll();
        napTheLoaiVaoSpinner();
        napGoiYTimKiem(tatCaSach);
        napKeSachMoiVaNoiBat(tatCaSach);
        locDanhSachSach();
    }

    private void napTheLoaiVaoSpinner() {
        dangNapSpinner = true;
        danhSachTheLoai.clear();
        mapTenTheLoai.clear();

        List<TheLoai> dbTheLoai = theLoaiDAO.getAll();
        danhSachTheLoai.add(new TheLoai(
                0,
                getString(R.string.goi3_category_all_format, dbTheLoai.size()),
                ""
        ));

        int viTriCanChon = 0;
        for (int i = 0; i < dbTheLoai.size(); i++) {
            TheLoai tl = dbTheLoai.get(i);
            danhSachTheLoai.add(tl);
            mapTenTheLoai.put(tl.getMaTheLoai(), tl.getTenTheLoai());
            if (tl.getMaTheLoai() == maTheLoaiDangChon) {
                viTriCanChon = i + 1;
            }
        }

        List<String> nhanSpinner = new ArrayList<>();
        for (TheLoai tl : danhSachTheLoai) {
            nhanSpinner.add(tl.getTenTheLoai());
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                nhanSpinner
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLocTheLoai.setAdapter(spinnerAdapter);
        spLocTheLoai.setSelection(viTriCanChon, false);
        sachAdapter.setTenTheLoaiMap(mapTenTheLoai);
        dangNapSpinner = false;
    }

    private void napGoiYTimKiem(List<Sach> tatCaSach) {
        Set<String> tapGoiY = new LinkedHashSet<>();
        for (Sach s : tatCaSach) {
            if (s.getTenSach() != null && !s.getTenSach().trim().isEmpty()) {
                tapGoiY.add(s.getTenSach().trim());
            }
            if (s.getTacGia() != null && !s.getTacGia().trim().isEmpty()) {
                tapGoiY.add(s.getTacGia().trim());
            }
            if (s.getMaCode() != null && !s.getMaCode().trim().isEmpty()) {
                tapGoiY.add(s.getMaCode().trim());
            }
        }
        danhSachGoiY.clear();
        danhSachGoiY.addAll(tapGoiY);
        goiYAdapter.notifyDataSetChanged();
    }

    private void napKeSachMoiVaNoiBat(List<Sach> tatCaSach) {
        llKeSachNoiBat.removeAllViews();

        List<Sach> danhSachKe = new ArrayList<>(sachDAO.getFeatured());
        // Bo sung them toi da 2 cuon sach moi nhat (chua co trong danh sach noi bat) cho ke ngang phong phu
        int soSachMoiThem = 0;
        for (Sach sach : tatCaSach) {
            if (sach.getNoiBat() == 0 && soSachMoiThem < 2) {
                danhSachKe.add(sach);
                soSachMoiThem++;
            }
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < danhSachKe.size(); i++) {
            final int viTri = i;
            Sach sach = danhSachKe.get(i);
            View card = inflater.inflate(R.layout.item_sach_noi_bat, llKeSachNoiBat, false);

            ImageView imgBia = card.findViewById(R.id.img_bia_noi_bat);
            TextView tvNhan = card.findViewById(R.id.tv_nhan_noi_bat);
            TextView tvTen = card.findViewById(R.id.tv_ten_sach_noi_bat);
            TextView tvTonKho = card.findViewById(R.id.tv_ton_kho_noi_bat);

            imgBia.setImageResource(BookCoverHelper.resolveCoverDrawable(this, sach.getAnhBia()));
            tvTen.setText(sach.getTenSach());

            if (sach.getNoiBat() == 1) {
                tvNhan.setText(R.string.goi3_badge_featured);
                tvNhan.setBackgroundResource(R.drawable.bg_badge_featured_goi3);
            } else {
                tvNhan.setText(R.string.goi3_badge_new);
                tvNhan.setBackgroundResource(R.drawable.bg_badge_new_goi3);
            }

            if (sach.getSoLuongCon() > 0) {
                tvTonKho.setText(getString(
                        R.string.goi3_stock_available,
                        sach.getSoLuongCon(),
                        sach.getTongSoLuong()
                ));
                tvTonKho.setTextColor(ContextCompat.getColor(this, R.color.colorSuccess));
            } else {
                tvTonKho.setText(R.string.goi3_stock_out_short);
                tvTonKho.setTextColor(ContextCompat.getColor(this, R.color.colorDanger));
            }

            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    moChiTietSachTuDanhSach(danhSachKe, viTri);
                }
            });

            llKeSachNoiBat.addView(card);
        }
    }

    private void locDanhSachSach() {
        String tuKhoa = actvTimKiemSach.getText() != null
                ? actvTimKiemSach.getText().toString().trim()
                : "";
        Integer maTheLoaiLoc = maTheLoaiDangChon > 0 ? maTheLoaiDangChon : null;

        List<Sach> ketQua = sachDAO.filter(tuKhoa, maTheLoaiLoc);
        danhSachSachHienThi.clear();
        danhSachSachHienThi.addAll(ketQua);
        sachAdapter.notifyDataSetChanged();

        tvSoLuongKetQua.setText(getString(R.string.goi3_result_count_format, danhSachSachHienThi.size()));
        if (danhSachSachHienThi.isEmpty()) {
            tvRongSach.setVisibility(View.VISIBLE);
            lvDanhSachSach.setVisibility(View.GONE);
        } else {
            tvRongSach.setVisibility(View.GONE);
            lvDanhSachSach.setVisibility(View.VISIBLE);
        }
    }

    private void moChiTietSachTuDanhSach(List<Sach> nguonSach, int viTri) {
        if (nguonSach == null || viTri < 0 || viTri >= nguonSach.size()) {
            return;
        }
        ArrayList<Integer> danhSachMaSach = new ArrayList<>();
        for (Sach s : nguonSach) {
            danhSachMaSach.add(s.getMaSach());
        }

        Intent intent = new Intent(HomeDocGiaActivity.this, ChiTietSachActivity.class);
        intent.putExtra(ChiTietSachActivity.EXTRA_MA_SACH, nguonSach.get(viTri).getMaSach());
        intent.putIntegerArrayListExtra(ChiTietSachActivity.EXTRA_DANH_SACH_MA_SACH, danhSachMaSach);
        intent.putExtra(ChiTietSachActivity.EXTRA_VI_TRI, viTri);
        intent.putExtra(ChiTietSachActivity.EXTRA_MA_NGUOI_DUNG, maNguoiDung);
        startActivity(intent);
    }

    private void moActivityAnToan(String tenChucNang, String... danhSachTenLop) {
        for (String tenLop : danhSachTenLop) {
            try {
                Class<?> targetClass = Class.forName(tenLop);
                Intent intent = new Intent(HomeDocGiaActivity.this, targetClass);
                intent.putExtra(EXTRA_MA_NGUOI_DUNG, maNguoiDung);
                intent.putExtra(EXTRA_HO_TEN, tenDocGia);
                startActivity(intent);
                return;
            } catch (ClassNotFoundException ignored) {
                // Thu ten lop tiep theo neu goi khac chua gop vao nhanh hien tai
            }
        }
        Toast.makeText(
                this,
                getString(R.string.goi3_msg_screen_unavailable, tenChucNang),
                Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_tim_kiem) {
            actvTimKiemSach.dismissDropDown();
            locDanhSachSach();
        } else if (id == R.id.btn_doi_mat_khau) {
            moActivityAnToan(
                    getString(R.string.goi3_btn_change_pass),
                    "com.example.quanlythuvien.activity.ProfileActivity",
                    "com.example.quanlythuvien.ui.ProfileActivity"
            );
        } else if (id == R.id.btn_nav_trang_chu) {
            if (!danhSachSachHienThi.isEmpty()) {
                lvDanhSachSach.smoothScrollToPosition(0);
            }
        } else if (id == R.id.btn_nav_phieu_muon) {
            moActivityAnToan(
                    getString(R.string.goi3_nav_loan),
                    "com.example.quanlythuvien.activity.TaoPhieuMuonActivity"
            );
        } else if (id == R.id.btn_nav_lich_su) {
            moActivityAnToan(
                    getString(R.string.goi3_nav_history),
                    "com.example.quanlythuvien.activity.LichSuDocGiaActivity"
            );
        } else if (id == R.id.btn_nav_tai_khoan) {
            moActivityAnToan(
                    getString(R.string.goi3_nav_account),
                    "com.example.quanlythuvien.activity.ProfileActivity",
                    "com.example.quanlythuvien.ui.ProfileActivity"
            );
        }
    }
}
