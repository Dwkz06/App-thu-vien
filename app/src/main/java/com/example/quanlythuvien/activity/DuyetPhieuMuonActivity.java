package com.example.quanlythuvien.activity;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlythuvien.R;
import com.example.quanlythuvien.adapter.PhieuMuonAdapter;
import com.example.quanlythuvien.database.dao.ChiTietPhieuMuonDAO;
import com.example.quanlythuvien.database.dao.PhieuMuonDAO;

import java.util.ArrayList;
import java.util.List;

public class DuyetPhieuMuonActivity extends AppCompatActivity implements View.OnClickListener {

    private Button btnChoDuyet, btnDangMuon, btnQuaHan, btnDaTra;
    private TextView tvTrong;
    private ListView lvDuyetPhieu;

    private PhieuMuonDAO phieuMuonDAO;
    private ChiTietPhieuMuonDAO chiTietDAO;
    private List<PhieuMuonDAO.PhieuMuonRow> listPhieu;
    private PhieuMuonAdapter adapter;

    private String trangThaiDangChon = "CHO_DUYET";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_duyet_phieu_muon);

        phieuMuonDAO = new PhieuMuonDAO(this);
        chiTietDAO = new ChiTietPhieuMuonDAO(this);
        initViews();

        listPhieu = new ArrayList<>();
        adapter = new PhieuMuonAdapter(this, R.layout.item_phieu_muon, listPhieu, true);
        adapter.setOnPhieuActionListener(new PhieuMuonAdapter.OnPhieuActionListener() {
            @Override
            public void onDuyetClick(PhieuMuonDAO.PhieuMuonRow phieuMuon) {
                xacNhanDuyetPhieu(phieuMuon);
            }

            @Override
            public void onTuChoiClick(PhieuMuonDAO.PhieuMuonRow phieuMuon) {
                moDialogTuChoi(phieuMuon);
            }

            @Override
            public void onXemChiTietClick(PhieuMuonDAO.PhieuMuonRow phieuMuon) {
                moDialogChiTiet(phieuMuon);
            }
        });
        lvDuyetPhieu.setAdapter(adapter);
    }

    private void initViews() {
        btnChoDuyet = findViewById(R.id.btn_ad_cho_duyet);
        btnDangMuon = findViewById(R.id.btn_ad_dang_muon);
        btnQuaHan = findViewById(R.id.btn_ad_qua_han);
        btnDaTra = findViewById(R.id.btn_ad_da_tra);
        tvTrong = findViewById(R.id.tv_ad_trong);
        lvDuyetPhieu = findViewById(R.id.lv_duyet_phieu_muon);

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
        btnChoDuyet.setText("Chờ (" + phieuMuonDAO.countByTrangThai("CHO_DUYET") + ")");
        btnDangMuon.setText("Mượn (" + phieuMuonDAO.countByTrangThai("DANG_MUON") + ")");
        btnQuaHan.setText("Quá hạn (" + phieuMuonDAO.countByTrangThai("QUA_HAN") + ")");
        btnDaTra.setText("Đã trả (" + phieuMuonDAO.countByTrangThai("DA_HOAN_THANH") + ")");

        listPhieu.clear();
        listPhieu.addAll(phieuMuonDAO.getByTrangThai(trangThaiDangChon));
        adapter.notifyDataSetChanged();
        tvTrong.setVisibility(listPhieu.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_ad_cho_duyet) {
            trangThaiDangChon = "CHO_DUYET";
            loadDuLieu();
        } else if (id == R.id.btn_ad_dang_muon) {
            trangThaiDangChon = "DANG_MUON";
            loadDuLieu();
        } else if (id == R.id.btn_ad_qua_han) {
            trangThaiDangChon = "QUA_HAN";
            loadDuLieu();
        } else if (id == R.id.btn_ad_da_tra) {
            trangThaiDangChon = "DA_HOAN_THANH"; // Khớp CHECK của MyDatabase.java
            loadDuLieu();
        }
    }

    private void xacNhanDuyetPhieu(final PhieuMuonDAO.PhieuMuonRow pm) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xác nhận duyệt phiếu #PM" + pm.maPhieuMuon);
        builder.setMessage("Hệ thống sẽ kiểm tra tồn kho và trừ số lượng còn cho tất cả đầu sách trong phiếu bằng SQLite Transaction. Tiếp tục?");
        builder.setPositiveButton("Duyệt ngay", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String ketQua = phieuMuonDAO.duyetPhieuMuon(pm.maPhieuMuon);
                if ("OK".equals(ketQua)) {
                    Toast.makeText(DuyetPhieuMuonActivity.this,
                            "Đã duyệt phiếu #PM" + pm.maPhieuMuon + " và trừ kho thành công!",
                            Toast.LENGTH_SHORT).show();
                    loadDuLieu();
                } else {
                    AlertDialog.Builder err = new AlertDialog.Builder(DuyetPhieuMuonActivity.this);
                    err.setTitle("Giao dịch đã Rollback");
                    err.setMessage(ketQua);
                    err.setPositiveButton("Đóng", null);
                    err.show();
                }
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void moDialogTuChoi(final PhieuMuonDAO.PhieuMuonRow pm) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_tu_choi_phieu);
        dialog.setCanceledOnTouchOutside(false);

        TextView tvMaPhieu = dialog.findViewById(R.id.tv_dialog_ma_phieu);
        final EditText edtLyDo = dialog.findViewById(R.id.edt_ly_do_tu_choi);
        Button btnHuy = dialog.findViewById(R.id.btn_dialog_huy);
        Button btnXacNhan = dialog.findViewById(R.id.btn_dialog_xac_nhan_tu_choi);

        tvMaPhieu.setText("Phiếu #PM" + pm.maPhieuMuon + " — Chuyển sang TU_CHOI (không trừ kho)");

        btnHuy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        btnXacNhan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String lyDo = edtLyDo.getText().toString().trim();
                if (lyDo.isEmpty()) {
                    Toast.makeText(DuyetPhieuMuonActivity.this, "Vui lòng nhập lý do từ chối!", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (phieuMuonDAO.tuChoiPhieuMuon(pm.maPhieuMuon, lyDo)) {
                    Toast.makeText(DuyetPhieuMuonActivity.this, "Đã từ chối phiếu #PM" + pm.maPhieuMuon, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    loadDuLieu();
                } else {
                    Toast.makeText(DuyetPhieuMuonActivity.this, "Không thể từ chối phiếu này!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        dialog.show();
    }

    private void moDialogChiTiet(PhieuMuonDAO.PhieuMuonRow pm) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_chi_tiet_phieu);
        dialog.setCanceledOnTouchOutside(true);

        TextView tvTieuDe = dialog.findViewById(R.id.tv_ct_tieu_de);
        TextView tvNoiDung = dialog.findViewById(R.id.tv_ct_noi_dung);
        Button btnDong = dialog.findViewById(R.id.btn_ct_dong);

        tvTieuDe.setText("Chi tiết phiếu #PM" + pm.maPhieuMuon);
        List<String> lines = chiTietDAO.getDanhSachHienThi(pm.maPhieuMuon, true);
        StringBuilder sb = new StringBuilder();
        sb.append("Độc giả: ").append(phieuMuonDAO.getTenNguoiDung(pm.maNguoiDung)).append("\n");
        sb.append("Trạng thái: ").append(pm.trangThai).append("\n");
        sb.append("Ngày yêu cầu: ").append(pm.ngayYeuCau).append("\n");
        if (pm.ngayMuon != null) {
            sb.append("Ngày mượn: ").append(pm.ngayMuon).append("\n");
        }
        sb.append("Hạn trả: ").append(pm.hanTra).append("\n\n");
        for (String line : lines) {
            sb.append(line).append("\n");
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
