package com.example.quanlythuvien.activity;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlythuvien.R;
import com.example.quanlythuvien.adapter.PhieuMuonAdapter;
import com.example.quanlythuvien.database.dao.ChiTietPhieuMuonDAO;
import com.example.quanlythuvien.database.dao.PhieuMuonDAO;

import java.util.ArrayList;
import java.util.List;

public class LichSuDocGiaActivity extends AppCompatActivity implements View.OnClickListener {

    private Button btnMoTaoPhieu;
    private Button btnChoDuyet, btnDangMuon, btnQuaHan, btnDaTra;
    private TextView tvTrong;
    private ListView lvLichSu;

    private PhieuMuonDAO phieuMuonDAO;
    private ChiTietPhieuMuonDAO chiTietDAO;
    private List<PhieuMuonDAO.PhieuMuonRow> listPhieu;
    private PhieuMuonAdapter adapter;

    private int maNguoiDung;
    private String trangThaiDangChon = "CHO_DUYET";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lich_su_doc_gia);

        phieuMuonDAO = new PhieuMuonDAO(this);
        chiTietDAO = new ChiTietPhieuMuonDAO(this);
        maNguoiDung = getIntent().getIntExtra("maNguoiDung", 2);

        initViews();

        listPhieu = new ArrayList<>();
        adapter = new PhieuMuonAdapter(this, R.layout.item_phieu_muon, listPhieu, false);
        adapter.setOnPhieuActionListener(new PhieuMuonAdapter.OnPhieuActionListener() {
            @Override
            public void onDuyetClick(PhieuMuonDAO.PhieuMuonRow phieuMuon) { }

            @Override
            public void onTuChoiClick(PhieuMuonDAO.PhieuMuonRow phieuMuon) { }

            @Override
            public void onXemChiTietClick(PhieuMuonDAO.PhieuMuonRow phieuMuon) {
                showDialogChiTiet(phieuMuon);
            }
        });
        lvLichSu.setAdapter(adapter);
    }

    private void initViews() {
        btnMoTaoPhieu = findViewById(R.id.btn_mo_tao_phieu);
        btnChoDuyet = findViewById(R.id.btn_ls_cho_duyet);
        btnDangMuon = findViewById(R.id.btn_ls_dang_muon);
        btnQuaHan = findViewById(R.id.btn_ls_qua_han);
        btnDaTra = findViewById(R.id.btn_ls_da_tra);
        tvTrong = findViewById(R.id.tv_ls_trong);
        lvLichSu = findViewById(R.id.lv_lich_su_doc_gia);

        btnMoTaoPhieu.setOnClickListener(this);
        btnChoDuyet.setOnClickListener(this);
        btnDangMuon.setOnClickListener(this);
        btnQuaHan.setOnClickListener(this);
        btnDaTra.setOnClickListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDuLieu();
    }

    private void loadDuLieu() {
        listPhieu.clear();
        listPhieu.addAll(phieuMuonDAO.getByNguoiDung(maNguoiDung, trangThaiDangChon));
        adapter.notifyDataSetChanged();
        tvTrong.setVisibility(listPhieu.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_mo_tao_phieu) {
            Intent intent = new Intent(LichSuDocGiaActivity.this, TaoPhieuMuonActivity.class);
            intent.putExtra("maNguoiDung", maNguoiDung);
            startActivity(intent);
        } else if (id == R.id.btn_ls_cho_duyet) {
            trangThaiDangChon = "CHO_DUYET";
            loadDuLieu();
        } else if (id == R.id.btn_ls_dang_muon) {
            trangThaiDangChon = "DANG_MUON";
            loadDuLieu();
        } else if (id == R.id.btn_ls_qua_han) {
            trangThaiDangChon = "QUA_HAN";
            loadDuLieu();
        } else if (id == R.id.btn_ls_da_tra) {
            trangThaiDangChon = "DA_HOAN_THANH"; // Khớp CHECK của MyDatabase.java
            loadDuLieu();
        }
    }

    private void showDialogChiTiet(PhieuMuonDAO.PhieuMuonRow pm) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_chi_tiet_phieu);
        dialog.setCanceledOnTouchOutside(true);

        TextView tvTieuDe = dialog.findViewById(R.id.tv_ct_tieu_de);
        TextView tvNoiDung = dialog.findViewById(R.id.tv_ct_noi_dung);
        Button btnDong = dialog.findViewById(R.id.btn_ct_dong);

        tvTieuDe.setText("Chi tiết phiếu #PM" + pm.maPhieuMuon);
        List<String> lines = chiTietDAO.getDanhSachHienThi(pm.maPhieuMuon, false);
        StringBuilder sb = new StringBuilder();
        sb.append("Trạng thái: ").append(pm.trangThai).append("\n");
        sb.append("Ngày yêu cầu: ").append(pm.ngayYeuCau).append("\n");
        if (pm.ngayMuon != null) {
            sb.append("Ngày mượn: ").append(pm.ngayMuon).append("\n");
        }
        sb.append("Hạn trả: ").append(pm.hanTra).append("\n\n");
        sb.append("Danh sách đầu sách:\n");
        for (String line : lines) {
            sb.append(line).append("\n");
        }
        if (pm.ghiChu != null && !pm.ghiChu.trim().isEmpty()) {
            sb.append("\nGhi chú: ").append(pm.ghiChu);
        }
        tvNoiDung.setText(sb.toString());

        btnDong.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }
}
