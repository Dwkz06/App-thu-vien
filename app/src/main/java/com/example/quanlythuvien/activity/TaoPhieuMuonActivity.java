package com.example.quanlythuvien.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlythuvien.R;
import com.example.quanlythuvien.adapter.ChonSachMuonAdapter;
import com.example.quanlythuvien.database.dao.PhieuMuonDAO;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TaoPhieuMuonActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView tvNgayMuonHienTai;
    private TextView tvHanTraDaChon;
    private TextView tvTongKetChon;
    private EditText edtGhiChuMuon;
    private Button btnChonHanTra, btnHuyTaoPhieu, btnGuiYeuCauMuon;
    private ListView lvChonSachMuon;

    private PhieuMuonDAO phieuMuonDAO;
    private List<PhieuMuonDAO.SachChonRow> listSach;
    private ChonSachMuonAdapter adapter;

    private int maNguoiDung;
    private int maSachMacDinh;
    private String ngayYeuCauIso;
    private String hanTraIso = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tao_phieu_muon);


        phieuMuonDAO = new PhieuMuonDAO(this);
        initViews();

        Intent intent = getIntent();
        maNguoiDung = intent.getIntExtra("maNguoiDung", 2);
        maSachMacDinh = intent.getIntExtra("maSach", -1);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        ngayYeuCauIso = sdf.format(new Date());
        tvNgayMuonHienTai.setText("Ngày yêu cầu: " + ngayYeuCauIso);

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 7);
        hanTraIso = sdf.format(cal.getTime());
        tvHanTraDaChon.setText("Hạn trả: " + hanTraIso);

        listSach = new ArrayList<>();
        adapter = new ChonSachMuonAdapter(this, R.layout.item_chon_sach_muon, listSach);
        adapter.setOnSelectionChangedListener(new ChonSachMuonAdapter.OnSelectionChangedListener() {
            @Override
            public void onSelectionChanged(int tongDauSach, int tongSoQuyen) {
                tvTongKetChon.setText("Đã chọn: " + tongDauSach + " đầu sách (" + tongSoQuyen + " quyển)");
            }
        });
        lvChonSachMuon.setAdapter(adapter);
    }

    private void initViews() {
        tvNgayMuonHienTai = findViewById(R.id.tv_ngay_muon_hien_tai);
        tvHanTraDaChon = findViewById(R.id.tv_han_tra_da_chon);
        tvTongKetChon = findViewById(R.id.tv_tong_ket_chon);
        edtGhiChuMuon = findViewById(R.id.edt_ghi_chu_muon);
        btnChonHanTra = findViewById(R.id.btn_chon_han_tra);
        btnHuyTaoPhieu = findViewById(R.id.btn_huy_tao_phieu);
        btnGuiYeuCauMuon = findViewById(R.id.btn_gui_yeu_cau_muon);
        lvChonSachMuon = findViewById(R.id.lv_chon_sach_muon);

        btnChonHanTra.setOnClickListener(this);
        btnHuyTaoPhieu.setOnClickListener(this);
        btnGuiYeuCauMuon.setOnClickListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        listSach.clear();
        listSach.addAll(phieuMuonDAO.getSachCoTheMuon());
        adapter.notifyDataSetChanged();
        if (maSachMacDinh != -1) {
            adapter.chonSanSach(maSachMacDinh);
            maSachMacDinh = -1;
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_chon_han_tra) {
            moDatePickerHanTra();
        } else if (id == R.id.btn_huy_tao_phieu) {
            finish();
        } else if (id == R.id.btn_gui_yeu_cau_muon) {
            xuLyGuiYeuCau();
        }
    }

    private void moDatePickerHanTra() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int day) {
                        hanTraIso = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
                        tvHanTraDaChon.setText("Hạn trả: " + hanTraIso);
                    }
                },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private void xuLyGuiYeuCau() {
        Map<Integer, Integer> selected = adapter.getMapSelected();
        if (selected.isEmpty()) {
            hienThiCanhBao("Thiếu thông tin", "Vui lòng chọn ít nhất 1 đầu sách còn trong kho.");
            return;
        }
        if (hanTraIso.isEmpty() || hanTraIso.compareTo(ngayYeuCauIso) < 0) {
            hienThiCanhBao("Hạn trả không hợp lệ", "Hạn trả phải lớn hơn hoặc bằng hôm nay (" + ngayYeuCauIso + ").");
            return;
        }

        String ghiChu = edtGhiChuMuon.getText().toString().trim();
        String ketQua = phieuMuonDAO.taoYeuCauMuon(maNguoiDung, ngayYeuCauIso, hanTraIso, ghiChu, selected);

        if ("OK".equals(ketQua)) {
            Toast.makeText(this, "Đã gửi yêu cầu mượn (CHO_DUYET)!", Toast.LENGTH_LONG).show();
            finish();
        } else {
            hienThiCanhBao("Không thể gửi yêu cầu", ketQua);
        }
    }

    private void hienThiCanhBao(String title, String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setPositiveButton("Đóng", null);
        builder.show();
    }
}
