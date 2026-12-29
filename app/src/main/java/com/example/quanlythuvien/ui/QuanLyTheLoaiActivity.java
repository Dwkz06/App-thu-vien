package com.example.quanlythuvien.ui;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.PopupMenu;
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
import com.example.quanlythuvien.adapter.TheLoaiAdapter;
import com.example.quanlythuvien.dao.TheLoaiDAO;
import com.example.quanlythuvien.database.MyDatabase;
import com.example.quanlythuvien.model.TheLoai;
import com.google.android.material.textfield.TextInputLayout;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Goi 2 - Admin: xem, them, sua, xoa the loai.
 */
public class QuanLyTheLoaiActivity extends AppCompatActivity {

    private MyDatabase db;
    private TheLoaiDAO theLoaiDAO;
    private TheLoaiAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_quan_ly_the_loai);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        setSupportActionBar(findViewById(R.id.toolbar));
        setTitle(R.string.title_quan_ly_the_loai);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = new MyDatabase(this);
        theLoaiDAO = new TheLoaiDAO(db);

        adapter = new TheLoaiAdapter(this, this::hienPopupMenu);
        ListView lvTheLoai = findViewById(R.id.lvTheLoai);
        lvTheLoai.setAdapter(adapter);
        lvTheLoai.setEmptyView(findViewById(R.id.tvTrong));
    }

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
        getMenuInflater().inflate(R.menu.menu_quan_ly_the_loai, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_them) {
            hienDialogThemSua(null);
            return true;
        }
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void taiDanhSach() {
        List<TheLoai> list = theLoaiDAO.getAll();
        Map<Integer, Integer> soDauSach = new HashMap<>();
        for (TheLoai theLoai : list) {
            soDauSach.put(theLoai.getMaTheLoai(), theLoaiDAO.countBooks(theLoai.getMaTheLoai()));
        }
        adapter.setData(list, soDauSach);
    }

    private void hienPopupMenu(View anchor, TheLoai theLoai) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.inflate(R.menu.popup_sua_xoa);
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.popup_sua) {
                hienDialogThemSua(theLoai);
            } else {
                xoa(theLoai);
            }
            return true;
        });
        popup.show();
    }

    // cu == null: them moi; nguoc lai: sua the loai cu.
    private void hienDialogThemSua(@Nullable TheLoai cu) {
        View view = getLayoutInflater().inflate(R.layout.dialog_the_loai, null);
        TextInputLayout tilTen = view.findViewById(R.id.tilTenTheLoai);
        EditText edtTen = view.findViewById(R.id.edtTenTheLoai);
        EditText edtMoTa = view.findViewById(R.id.edtMoTa);
        if (cu != null) {
            edtTen.setText(cu.getTenTheLoai());
            edtMoTa.setText(cu.getMoTa());
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(cu == null ? R.string.them_the_loai : R.string.sua_the_loai)
                .setView(view)
                .setPositiveButton(R.string.action_luu, null)
                .setNegativeButton(R.string.action_huy, null)
                .create();
        dialog.show();

        // Gan su kien sau show() de dialog khong tu dong khi du lieu sai.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String ten = edtTen.getText().toString().trim();
            int ma = cu == null ? 0 : cu.getMaTheLoai();
            if (ten.isEmpty()) {
                tilTen.setError(getString(R.string.loi_bat_buoc));
                return;
            }
            if (theLoaiDAO.isTenTheLoaiExists(ten, ma)) {
                tilTen.setError(getString(R.string.loi_trung_ten_the_loai));
                return;
            }

            TheLoai moi = new TheLoai(ma, ten, edtMoTa.getText().toString().trim());
            boolean thanhCong = cu == null ? theLoaiDAO.insert(moi) > 0 : theLoaiDAO.update(moi) > 0;
            if (!thanhCong) {
                thongBao(getString(R.string.loi_luu));
                return;
            }
            thongBao(getString(cu == null ? R.string.da_them : R.string.da_cap_nhat, ten));
            taiDanhSach();
            dialog.dismiss();
        });
    }

    private void xoa(TheLoai theLoai) {
        String ten = theLoai.getTenTheLoai();
        int soSach = theLoaiDAO.countBooks(theLoai.getMaTheLoai());
        if (soSach > 0) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.khong_the_xoa)
                    .setMessage(getString(R.string.chan_xoa_the_loai, ten, soSach))
                    .setPositiveButton(R.string.action_dong, null)
                    .show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.xac_nhan_xoa)
                .setMessage(getString(R.string.hoi_xoa, ten))
                .setNegativeButton(R.string.action_huy, null)
                .setPositiveButton(R.string.action_xoa, (d, which) -> {
                    if (theLoaiDAO.delete(theLoai.getMaTheLoai()) > 0) {
                        thongBao(getString(R.string.da_xoa, ten));
                    }
                    taiDanhSach();
                })
                .show();
    }

    private void thongBao(String noiDung) {
        Toast.makeText(this, noiDung, Toast.LENGTH_SHORT).show();
    }
}
