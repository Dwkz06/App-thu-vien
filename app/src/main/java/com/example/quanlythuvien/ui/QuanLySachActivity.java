package com.example.quanlythuvien.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quanlythuvien.R;
import com.example.quanlythuvien.adapter.SachAdminAdapter;
import com.example.quanlythuvien.dao.SachDAO;
import com.example.quanlythuvien.dao.TheLoaiDAO;
import com.example.quanlythuvien.database.MyDatabase;
import com.example.quanlythuvien.model.Sach;
import com.example.quanlythuvien.model.TheLoai;
import com.example.quanlythuvien.utils.AnhBiaUtils;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Goi 2 - Admin: xem, them, sua, xoa sach trong kho.
 */
public class QuanLySachActivity extends AppCompatActivity {

    private static final int NAM_NHO_NHAT = 1000;

    private MyDatabase db;
    private SachDAO sachDAO;
    private TheLoaiDAO theLoaiDAO;
    private SachAdminAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_quan_ly_sach);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        setSupportActionBar(findViewById(R.id.toolbar));
        setTitle(R.string.title_quan_ly_sach);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new MyDatabase(this);
        sachDAO = new SachDAO(db);
        theLoaiDAO = new TheLoaiDAO(db);

        adapter = new SachAdminAdapter(this, this::hienPopupMenu);
        ListView lvSach = findViewById(R.id.lvSach);
        lvSach.setAdapter(adapter);
        lvSach.setEmptyView(findViewById(R.id.tvTrong));
    }

    // Tai lai moi khi quay ve, vi the loai co the vua bi doi ten.
    @Override
    protected void onResume() {
        super.onResume();
        taiDanhSach();
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_quan_ly_sach, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_them) {
            hienDialogThemSua(null);
            return true;
        }
        if (id == R.id.action_the_loai) {
            startActivity(new Intent(this, QuanLyTheLoaiActivity.class));
            return true;
        }
        if (id == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void taiDanhSach() {
        adapter.setData(sachDAO.getAll(), theLoaiDAO.getAll());
    }

    private void hienPopupMenu(View anchor, Sach sach) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.inflate(R.menu.popup_sua_xoa);
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.popup_sua) {
                hienDialogThemSua(sach);
            } else {
                xoa(sach);
            }
            return true;
        });
        popup.show();
    }

    // cu == null: them moi; nguoc lai: sua sach cu.
    private void hienDialogThemSua(@Nullable Sach cu) {
        View view = getLayoutInflater().inflate(R.layout.dialog_sach, null);
        TextInputLayout tilMaCode = view.findViewById(R.id.tilMaCode);
        TextInputLayout tilTenSach = view.findViewById(R.id.tilTenSach);
        TextInputLayout tilTacGia = view.findViewById(R.id.tilTacGia);
        TextInputLayout tilNam = view.findViewById(R.id.tilNamXuatBan);
        TextInputLayout tilTong = view.findViewById(R.id.tilTongSoLuong);
        EditText edtMaCode = view.findViewById(R.id.edtMaCode);
        EditText edtTenSach = view.findViewById(R.id.edtTenSach);
        EditText edtTacGia = view.findViewById(R.id.edtTacGia);
        EditText edtNhaXuatBan = view.findViewById(R.id.edtNhaXuatBan);
        EditText edtNam = view.findViewById(R.id.edtNamXuatBan);
        EditText edtTong = view.findViewById(R.id.edtTongSoLuong);
        EditText edtMoTa = view.findViewById(R.id.edtMoTa);
        CheckBox cbNoiBat = view.findViewById(R.id.cbNoiBat);
        Spinner spTheLoai = view.findViewById(R.id.spTheLoai);
        LinearLayout llAnhBia = view.findViewById(R.id.llAnhBia);

        List<TheLoai> danhSachTheLoai = theLoaiDAO.getAll();
        ganSpinnerTheLoai(spTheLoai, danhSachTheLoai, cu == null ? null : cu.getMaTheLoai());
        ganDanhSachAnhBia(llAnhBia, cu == null ? null : cu.getAnhBia());

        if (cu != null) {
            edtMaCode.setText(cu.getMaCode());
            edtTenSach.setText(cu.getTenSach());
            edtTacGia.setText(cu.getTacGia());
            edtNhaXuatBan.setText(cu.getNhaXuatBan());
            edtNam.setText(cu.getNamXuatBan() == null ? "" : String.valueOf(cu.getNamXuatBan()));
            edtTong.setText(String.valueOf(cu.getTongSoLuong()));
            edtMoTa.setText(cu.getMoTa());
            cbNoiBat.setChecked(cu.getNoiBat() == 1);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(cu == null ? R.string.them_sach : R.string.sua_sach)
                .setView(view)
                .setPositiveButton(R.string.action_luu, null)
                .setNegativeButton(R.string.action_huy, null)
                .create();
        dialog.show();

        // Gan su kien sau show() de dialog khong tu dong khi du lieu sai.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int maSach = cu == null ? 0 : cu.getMaSach();
            int dangMuon = cu == null ? 0 : cu.getTongSoLuong() - cu.getSoLuongCon();
            int namHienTai = Calendar.getInstance().get(Calendar.YEAR);
            String maCode = layChu(edtMaCode).toUpperCase(Locale.ROOT);
            String tenSach = layChu(edtTenSach);
            String tacGia = layChu(edtTacGia);
            // O nhap chi nhan toi da 4 chu so nen parseInt khong bi tran so.
            Integer nam = layChu(edtNam).isEmpty() ? null : Integer.valueOf(layChu(edtNam));
            Integer tong = layChu(edtTong).isEmpty() ? null : Integer.valueOf(layChu(edtTong));

            String loiMaCode = null;
            if (maCode.isEmpty()) {
                loiMaCode = getString(R.string.loi_bat_buoc);
            } else if (sachDAO.isMaCodeExists(maCode, maSach)) {
                loiMaCode = getString(R.string.loi_trung_ma_code);
            }
            String loiTong = null;
            if (tong == null) {
                loiTong = getString(R.string.loi_bat_buoc);
            } else if (tong < dangMuon) {
                loiTong = getString(R.string.loi_so_luong_nho_hon_dang_muon, dangMuon);
            }
            boolean namSai = nam != null && (nam < NAM_NHO_NHAT || nam > namHienTai);

            boolean hopLe = datLoi(tilMaCode, loiMaCode);
            hopLe &= datLoi(tilTenSach, tenSach.isEmpty() ? getString(R.string.loi_bat_buoc) : null);
            hopLe &= datLoi(tilTacGia, tacGia.isEmpty() ? getString(R.string.loi_bat_buoc) : null);
            hopLe &= datLoi(tilNam, namSai ? getString(R.string.loi_nam_xuat_ban, namHienTai) : null);
            hopLe &= datLoi(tilTong, loiTong);
            if (!hopLe) {
                cuonToiLoiDauTien(tilMaCode, tilTenSach, tilTacGia, tilNam, tilTong);
                return;
            }

            // Vi tri 0 cua Spinner la "Chua phan loai".
            int viTri = spTheLoai.getSelectedItemPosition();
            Integer maTheLoai = viTri <= 0 ? null : danhSachTheLoai.get(viTri - 1).getMaTheLoai();

            Sach moi = new Sach(maSach, maCode, tenSach, tacGia, layChu(edtNhaXuatBan), nam, maTheLoai,
                    tong, tong - dangMuon, (String) llAnhBia.getTag(), layChu(edtMoTa),
                    cbNoiBat.isChecked() ? 1 : 0);
            boolean thanhCong = cu == null ? sachDAO.insert(moi) > 0 : sachDAO.update(moi) > 0;
            if (!thanhCong) {
                thongBao(getString(R.string.loi_luu));
                return;
            }
            thongBao(getString(cu == null ? R.string.da_them : R.string.da_cap_nhat, tenSach));
            taiDanhSach();
            dialog.dismiss();
        });
    }

    private void ganSpinnerTheLoai(Spinner spinner, List<TheLoai> danhSach, @Nullable Integer maDangChon) {
        List<String> ten = new ArrayList<>();
        ten.add(getString(R.string.chua_phan_loai));
        int viTriChon = 0;
        for (TheLoai theLoai : danhSach) {
            ten.add(theLoai.getTenTheLoai());
            if (maDangChon != null && maDangChon == theLoai.getMaTheLoai()) {
                viTriChon = ten.size() - 1;
            }
        }
        ArrayAdapter<String> spinnerAdapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, ten);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(spinnerAdapter);
        spinner.setSelection(viTriChon);
    }

    // Ten anh dang chon duoc giu trong tag cua LinearLayout, chinh la gia tri TEXT luu vao CSDL.
    private void ganDanhSachAnhBia(LinearLayout llAnhBia, @Nullable String tenDangChon) {
        String[] danhSachTen = AnhBiaUtils.getDanhSachTen();
        llAnhBia.setTag(tenDangChon == null ? danhSachTen[0] : tenDangChon);
        float density = getResources().getDisplayMetrics().density;
        int rong = Math.round(66 * density);
        int cao = Math.round(86 * density);
        int le = Math.round(4 * density);

        for (String ten : danhSachTen) {
            ImageView iv = new ImageView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(rong, cao);
            params.setMarginEnd(le);
            iv.setLayoutParams(params);
            iv.setPadding(le, le, le, le);
            iv.setBackgroundResource(R.drawable.bg_anh_bia_chon);
            iv.setImageResource(AnhBiaUtils.getDrawableId(ten));
            iv.setContentDescription(getString(R.string.mo_ta_anh_bia, ten));
            iv.setSelected(ten.equals(llAnhBia.getTag()));
            iv.setOnClickListener(v -> {
                llAnhBia.setTag(ten);
                for (int i = 0; i < llAnhBia.getChildCount(); i++) {
                    llAnhBia.getChildAt(i).setSelected(llAnhBia.getChildAt(i) == v);
                }
            });
            llAnhBia.addView(iv);
        }
    }

    private void xoa(Sach sach) {
        String ten = sach.getTenSach();
        int maSach = sach.getMaSach();
        if (sachDAO.hasLoanHistory(maSach)) {
            int lyDo = sachDAO.hasActiveLoans(maSach)
                    ? R.string.chan_xoa_sach_dang_muon
                    : R.string.chan_xoa_sach_lich_su;
            new AlertDialog.Builder(this)
                    .setTitle(R.string.khong_the_xoa)
                    .setMessage(getString(lyDo, ten))
                    .setPositiveButton(R.string.action_dong, null)
                    .show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.xac_nhan_xoa)
                .setMessage(getString(R.string.hoi_xoa, ten))
                .setNegativeButton(R.string.action_huy, null)
                .setPositiveButton(R.string.action_xoa, (d, which) -> {
                    if (sachDAO.delete(maSach) > 0) {
                        thongBao(getString(R.string.da_xoa, ten));
                    }
                    taiDanhSach();
                })
                .show();
    }

    private static String layChu(EditText edt) {
        return edt.getText().toString().trim();
    }

    // Hien hoac xoa loi tren o nhap; tra ve true neu khong co loi.
    private static boolean datLoi(TextInputLayout til, @Nullable String loi) {
        til.setError(loi);
        return loi == null;
    }

    private static void cuonToiLoiDauTien(TextInputLayout... cacO) {
        for (TextInputLayout til : cacO) {
            if (til.getError() != null) {
                til.requestFocus();
                return;
            }
        }
    }

    private void thongBao(String noiDung) {
        Toast.makeText(this, noiDung, Toast.LENGTH_SHORT).show();
    }
}
