package com.example.quanlythuvien.activity;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.quanlythuvien.R;
import com.example.quanlythuvien.adapter.DocGiaAdapter;
import com.example.quanlythuvien.dao.NguoiDungDAO;
import com.example.quanlythuvien.model.NguoiDung;

import java.util.ArrayList;
import java.util.List;

/**
 * Man hinh Quan ly Doc gia cua Goi 5.
 * Tim kiem doc gia, khoa / mo khoa tai khoan va dat lai mat khau mac dinh (123456).
 */
public class QuanLyDocGiaActivity extends AppCompatActivity
        implements View.OnClickListener, DocGiaAdapter.OnDocGiaActionListener {

    private static final String DEFAULT_PASSWORD = "123456";

    private Button btnBack;
    private Button btnTimDocGia;
    private EditText edtTimDocGia;
    private TextView tvTrongDocGia;
    private ListView lvDocGia;

    private NguoiDungDAO nguoiDungDAO;
    private List<NguoiDung> dsDocGia;
    private DocGiaAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quan_ly_doc_gia);

        // Xu ly khoang trong thanh trang thai/dieu huong de Header khong bi che mat chu.
        View rootView = findViewById(R.id.main_quan_ly_doc_gia);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, new OnApplyWindowInsetsListener() {
            @NonNull
            @Override
            public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat insets) {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            }
        });

        anhXaView();

        nguoiDungDAO = new NguoiDungDAO(this);
        dsDocGia = new ArrayList<NguoiDung>();
        adapter = new DocGiaAdapter(this, R.layout.item_doc_gia, dsDocGia);
        adapter.setOnDocGiaActionListener(this);
        lvDocGia.setAdapter(adapter);

        btnBack.setOnClickListener(this);
        btnTimDocGia.setOnClickListener(this);

        // Tu dong loc lai khi nguoi dung go tu khoa tim kiem.
        edtTimDocGia.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                loadDanhSachDocGia();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDanhSachDocGia();
    }

    private void anhXaView() {
        btnBack = findViewById(R.id.btn_back_doc_gia);
        btnTimDocGia = findViewById(R.id.btn_tim_doc_gia);
        edtTimDocGia = findViewById(R.id.edt_tim_doc_gia);
        tvTrongDocGia = findViewById(R.id.tv_trong_doc_gia);
        lvDocGia = findViewById(R.id.lv_doc_gia);
    }

    private void loadDanhSachDocGia() {
        String keyword = edtTimDocGia.getText().toString().trim();

        // TODO: Co the toi uu bang ham NguoiDungDAO.searchDocGia(keyword) neu Goi 1 bo sung sau.
        List<NguoiDung> ketQua = nguoiDungDAO.search(keyword);

        dsDocGia.clear();
        if (ketQua != null) {
            for (int i = 0; i < ketQua.size(); i++) {
                NguoiDung user = ketQua.get(i);
                // Loc an toan chong null, tuyet doi khong hien tai khoan ADMIN.
                if (user != null && "DOC_GIA".equalsIgnoreCase(user.getVaiTro())) {
                    dsDocGia.add(user);
                }
            }
        }

        adapter.notifyDataSetChanged();

        if (dsDocGia.isEmpty()) {
            tvTrongDocGia.setVisibility(View.VISIBLE);
            lvDocGia.setVisibility(View.GONE);
        } else {
            tvTrongDocGia.setVisibility(View.GONE);
            lvDocGia.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_back_doc_gia) {
            finish();
        } else if (id == R.id.btn_tim_doc_gia) {
            loadDanhSachDocGia();
        }
    }

    @Override
    public void onMenuClick(View anchorView, final NguoiDung docGia) {
        if (anchorView == null || docGia == null) {
            return;
        }

        PopupMenu popupMenu = new PopupMenu(this, anchorView);
        popupMenu.getMenuInflater().inflate(R.menu.mn_doc_gia_options, popupMenu.getMenu());

        MenuItem itemKhoaMo = popupMenu.getMenu().findItem(R.id.mn_khoa_mo_tai_khoan);
        if (itemKhoaMo != null) {
            if (docGia.getTrangThai() == 1) {
                itemKhoaMo.setTitle(R.string.goi5_menu_khoa_tai_khoan);
            } else {
                itemKhoaMo.setTitle(R.string.goi5_menu_mo_khoa_tai_khoan);
            }
        }

        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.mn_khoa_mo_tai_khoan) {
                    hienDialogXacNhanTrangThai(docGia);
                    return true;
                } else if (itemId == R.id.mn_dat_lai_mat_khau) {
                    hienDialogXacNhanResetMatKhau(docGia);
                    return true;
                }
                return false;
            }
        });

        popupMenu.show();
    }

    private void hienDialogXacNhanTrangThai(final NguoiDung docGia) {
        final boolean dangHoatDong = (docGia.getTrangThai() == 1);
        final int trangThaiMoi = dangHoatDong ? 0 : 1;
        String hoTen = (docGia.getHoTen() != null) ? docGia.getHoTen() : "";

        String thongDiep;
        if (dangHoatDong) {
            thongDiep = "Bạn có chắc chắn muốn KHÓA tài khoản độc giả \"" + hoTen + "\" không?";
        } else {
            thongDiep = "Bạn có chắc chắn muốn MỞ KHÓA tài khoản độc giả \"" + hoTen + "\" không?";
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.goi5_dialog_xac_nhan_title);
        builder.setMessage(thongDiep);
        builder.setNegativeButton(R.string.goi5_btn_huy, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.setPositiveButton(R.string.goi5_btn_dong_y, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                int rows = nguoiDungDAO.updateTrangThai(docGia.getMaNguoiDung(), trangThaiMoi);
                if (rows > 0) {
                    int msgRes = dangHoatDong
                            ? R.string.goi5_toast_khoa_thanh_cong
                            : R.string.goi5_toast_mo_khoa_thanh_cong;
                    Toast.makeText(QuanLyDocGiaActivity.this, msgRes, Toast.LENGTH_SHORT).show();
                    loadDanhSachDocGia();
                } else {
                    Toast.makeText(QuanLyDocGiaActivity.this,
                            R.string.goi5_toast_cap_nhat_that_bai, Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.show();
    }

    private void hienDialogXacNhanResetMatKhau(final NguoiDung docGia) {
        String hoTen = (docGia.getHoTen() != null) ? docGia.getHoTen() : "";
        String thongDiep = "Đặt lại mật khẩu cho độc giả \"" + hoTen
                + "\" về mặc định \"" + DEFAULT_PASSWORD + "\"?";

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.goi5_dialog_xac_nhan_title);
        builder.setMessage(thongDiep);
        builder.setNegativeButton(R.string.goi5_btn_huy, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        builder.setPositiveButton(R.string.goi5_btn_dong_y, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                int rows = nguoiDungDAO.updatePassword(docGia.getMaNguoiDung(), DEFAULT_PASSWORD);
                if (rows > 0) {
                    Toast.makeText(QuanLyDocGiaActivity.this,
                            R.string.goi5_toast_reset_mk_thanh_cong, Toast.LENGTH_SHORT).show();
                    loadDanhSachDocGia();
                } else {
                    Toast.makeText(QuanLyDocGiaActivity.this,
                            R.string.goi5_toast_reset_mk_that_bai, Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.show();
    }
}
