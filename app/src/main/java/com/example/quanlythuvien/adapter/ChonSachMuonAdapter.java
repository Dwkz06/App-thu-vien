package com.example.quanlythuvien.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import com.example.quanlythuvien.R;
import com.example.quanlythuvien.database.dao.PhieuMuonDAO;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ChonSachMuonAdapter extends BaseAdapter {
    private final Context context;
    private final int layoutId;
    private final List<PhieuMuonDAO.SachChonRow> listSach;
    private final Map<Integer, Integer> mapSelected = new LinkedHashMap<>();
    private OnSelectionChangedListener listener;

    public interface OnSelectionChangedListener {
        void onSelectionChanged(int tongDauSach, int tongSoQuyen);
    }

    public ChonSachMuonAdapter(Context context, int layoutId, List<PhieuMuonDAO.SachChonRow> listSach) {
        this.context = context;
        this.layoutId = layoutId;
        this.listSach = listSach;
    }

    public void setOnSelectionChangedListener(OnSelectionChangedListener listener) {
        this.listener = listener;
    }

    public void chonSanSach(int maSach) {
        for (PhieuMuonDAO.SachChonRow s : listSach) {
            if (s.maSach == maSach && s.soLuongCon > 0) {
                mapSelected.put(maSach, 1);
                notifyDataSetChanged();
                thongBaoThayDoi();
                break;
            }
        }
    }

    public Map<Integer, Integer> getMapSelected() {
        return mapSelected;
    }

    @Override
    public int getCount() {
        return listSach != null ? listSach.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        return listSach.get(position);
    }

    @Override
    public long getItemId(int position) {
        return listSach.get(position).maSach;
    }

    private static class ViewHolder {
        CheckBox chkChon;
        TextView tvTenSach;
        TextView tvThongTin;
        TextView tvTonKho;
        Button btnGiam;
        TextView tvSoLuong;
        Button btnTang;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(layoutId, parent, false);
            holder = new ViewHolder();
            holder.chkChon = convertView.findViewById(R.id.chk_chon_sach);
            holder.tvTenSach = convertView.findViewById(R.id.tv_ten_sach_chon);
            holder.tvThongTin = convertView.findViewById(R.id.tv_tac_gia_chon);
            holder.tvTonKho = convertView.findViewById(R.id.tv_ton_kho_chon);
            holder.btnGiam = convertView.findViewById(R.id.btn_giam_sl);
            holder.tvSoLuong = convertView.findViewById(R.id.tv_so_luong_muon);
            holder.btnTang = convertView.findViewById(R.id.btn_tang_sl);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        final PhieuMuonDAO.SachChonRow sach = listSach.get(position);
        final int maSach = sach.maSach;
        final int tonKho = sach.soLuongCon;

        holder.tvTenSach.setText(sach.tenSach);
        String nxb = (sach.nhaXuatBan != null && !sach.nhaXuatBan.isEmpty()) ? (" • " + sach.nhaXuatBan) : "";
        holder.tvThongTin.setText(sach.tacGia + nxb);

        if (tonKho > 0) {
            holder.tvTonKho.setText("Còn " + tonKho + "/" + sach.soLuong);
            holder.tvTonKho.setTextColor(0xFF15803D);
        } else {
            holder.tvTonKho.setText("Hết sách (0/" + sach.soLuong + ")");
            holder.tvTonKho.setTextColor(0xFFDC2626);
        }

        boolean isSelected = mapSelected.containsKey(maSach);
        int slHienTai = isSelected ? mapSelected.get(maSach) : 0;

        holder.chkChon.setOnCheckedChangeListener(null);
        holder.chkChon.setChecked(isSelected);
        holder.chkChon.setEnabled(tonKho > 0);
        holder.tvSoLuong.setText(String.valueOf(slHienTai));
        holder.btnGiam.setEnabled(isSelected && slHienTai > 1);
        holder.btnTang.setEnabled(isSelected && slHienTai < tonKho);

        holder.chkChon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (tonKho <= 0) {
                    Toast.makeText(context, "Sách này hiện đã hết trong kho!", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (mapSelected.containsKey(maSach)) {
                    mapSelected.remove(maSach);
                } else {
                    mapSelected.put(maSach, 1);
                }
                notifyDataSetChanged();
                thongBaoThayDoi();
            }
        });

        holder.btnGiam.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Integer current = mapSelected.get(maSach);
                if (current != null && current > 1) {
                    mapSelected.put(maSach, current - 1);
                    notifyDataSetChanged();
                    thongBaoThayDoi();
                }
            }
        });

        holder.btnTang.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Integer current = mapSelected.get(maSach);
                if (current != null && current < tonKho) {
                    mapSelected.put(maSach, current + 1);
                    notifyDataSetChanged();
                    thongBaoThayDoi();
                } else {
                    Toast.makeText(context, "Đã đạt số lượng tối đa trong kho!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        return convertView;
    }

    private void thongBaoThayDoi() {
        if (listener != null) {
            int tongQuyen = 0;
            for (Integer sl : mapSelected.values()) {
                tongQuyen += sl;
            }
            listener.onSelectionChanged(mapSelected.size(), tongQuyen);
        }
    }
}