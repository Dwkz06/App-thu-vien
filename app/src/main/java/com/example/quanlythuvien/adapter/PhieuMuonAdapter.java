package com.example.quanlythuvien.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.quanlythuvien.R;
import com.example.quanlythuvien.database.dao.ChiTietPhieuMuonDAO;
import com.example.quanlythuvien.database.dao.PhieuMuonDAO;

import java.util.List;

public class PhieuMuonAdapter extends BaseAdapter {
    private final Context context;
    private final int layoutId;
    private final List<PhieuMuonDAO.PhieuMuonRow> listPhieu;
    private final boolean isAdmin;
    private final PhieuMuonDAO phieuMuonDAO;
    private final ChiTietPhieuMuonDAO chiTietDAO;
    private OnPhieuActionListener actionListener;

    public interface OnPhieuActionListener {
        void onDuyetClick(PhieuMuonDAO.PhieuMuonRow phieuMuon);
        void onTuChoiClick(PhieuMuonDAO.PhieuMuonRow phieuMuon);
        void onXemChiTietClick(PhieuMuonDAO.PhieuMuonRow phieuMuon);
    }

    public PhieuMuonAdapter(Context context, int layoutId,
                            List<PhieuMuonDAO.PhieuMuonRow> listPhieu, boolean isAdmin) {
        this.context = context;
        this.layoutId = layoutId;
        this.listPhieu = listPhieu;
        this.isAdmin = isAdmin;
        this.phieuMuonDAO = new PhieuMuonDAO(context);
        this.chiTietDAO = new ChiTietPhieuMuonDAO(context);
    }

    public void setOnPhieuActionListener(OnPhieuActionListener listener) {
        this.actionListener = listener;
    }

    @Override
    public int getCount() {
        return listPhieu != null ? listPhieu.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        return listPhieu.get(position);
    }

    @Override
    public long getItemId(int position) {
        return listPhieu.get(position).maPhieuMuon;
    }

    private static class ViewHolder {
        TextView tvTieuDe;
        TextView tvTrangThai;
        TextView tvNgay;
        TextView tvChiTietSach;
        TextView tvGhiChu;
        LinearLayout layoutNutAdmin;
        Button btnDuyet;
        Button btnTuChoi;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(layoutId, parent, false);
            holder = new ViewHolder();
            holder.tvTieuDe = convertView.findViewById(R.id.tv_pm_tieu_de);
            holder.tvTrangThai = convertView.findViewById(R.id.tv_pm_trang_thai);
            holder.tvNgay = convertView.findViewById(R.id.tv_pm_ngay);
            holder.tvChiTietSach = convertView.findViewById(R.id.tv_pm_chi_tiet);
            holder.tvGhiChu = convertView.findViewById(R.id.tv_pm_ghi_chu);
            holder.layoutNutAdmin = convertView.findViewById(R.id.layout_pm_admin_actions);
            holder.btnDuyet = convertView.findViewById(R.id.btn_pm_duyet);
            holder.btnTuChoi = convertView.findViewById(R.id.btn_pm_tu_choi);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        final PhieuMuonDAO.PhieuMuonRow pm = listPhieu.get(position);
        String tenDocGia = phieuMuonDAO.getTenNguoiDung(pm.maNguoiDung);
        holder.tvTieuDe.setText("Phiếu #PM" + pm.maPhieuMuon + " — " + tenDocGia);

        String ngayHienThi = (pm.ngayMuon != null && !pm.ngayMuon.isEmpty())
                ? ("Ngày mượn: " + pm.ngayMuon)
                : ("Ngày yêu cầu: " + pm.ngayYeuCau);
        holder.tvNgay.setText(ngayHienThi + " • Hạn trả: " + (pm.hanTra != null ? pm.hanTra : "---"));

        String tt = pm.trangThai;
        holder.tvTrangThai.setText(tt);
        if ("CHO_DUYET".equals(tt)) {
            holder.tvTrangThai.setTextColor(0xFFE67E22);
        } else if ("DANG_MUON".equals(tt) || "DA_DUYET".equals(tt)) {
            holder.tvTrangThai.setTextColor(0xFF1E3A5F);
        } else if ("DA_HOAN_THANH".equals(tt)) {
            holder.tvTrangThai.setTextColor(0xFF15803D);
        } else {
            holder.tvTrangThai.setTextColor(0xFFDC2626); // QUA_HAN, TU_CHOI
        }

        List<String> lines = chiTietDAO.getDanhSachHienThi(pm.maPhieuMuon, isAdmin && "CHO_DUYET".equals(tt));
        StringBuilder sb = new StringBuilder("ChiTietPhieuMuon (" + lines.size() + " đầu sách):");
        for (String line : lines) {
            sb.append("\n").append(line);
        }
        holder.tvChiTietSach.setText(sb.toString());

        if (pm.ghiChu != null && !pm.ghiChu.trim().isEmpty()) {
            holder.tvGhiChu.setVisibility(View.VISIBLE);
            holder.tvGhiChu.setText("Ghi chú: " + pm.ghiChu);
        } else {
            holder.tvGhiChu.setVisibility(View.GONE);
        }

        holder.layoutNutAdmin.setVisibility((isAdmin && "CHO_DUYET".equals(tt)) ? View.VISIBLE : View.GONE);

        holder.btnDuyet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (actionListener != null) actionListener.onDuyetClick(pm);
            }
        });

        holder.btnTuChoi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (actionListener != null) actionListener.onTuChoiClick(pm);
            }
        });

        convertView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (actionListener != null) actionListener.onXemChiTietClick(pm);
            }
        });

        return convertView;
    }
}
