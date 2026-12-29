package com.example.quanlythuvien.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.quanlythuvien.R;
import com.example.quanlythuvien.model.NguoiDung;

import java.util.List;

/**
 * Custom BaseAdapter hien thi danh sach doc gia theo mau ViewHolder chuan giao trinh.
 */
public class DocGiaAdapter extends BaseAdapter {

    /**
     * Interface bao ve Activity khi nguoi dung bam nut 3 cham tren tung dong doc gia.
     */
    public interface OnDocGiaActionListener {
        void onMenuClick(View anchorView, NguoiDung docGia);
    }

    private final Context context;
    private final int layoutId;
    private final List<NguoiDung> list;
    private OnDocGiaActionListener actionListener;

    // Constructor 3 tham so chuan giao trinh.
    public DocGiaAdapter(Context context, int layoutId, List<NguoiDung> list) {
        this.context = context;
        this.layoutId = layoutId;
        this.list = list;
    }

    public void setOnDocGiaActionListener(OnDocGiaActionListener listener) {
        this.actionListener = listener;
    }

    @Override
    public int getCount() {
        return (list != null) ? list.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        if (list == null || position < 0 || position >= list.size()) {
            return null;
        }
        return list.get(position);
    }

    @Override
    public long getItemId(int position) {
        NguoiDung user = (NguoiDung) getItem(position);
        return (user != null) ? user.getMaNguoiDung() : position;
    }

    private static class ViewHolder {
        TextView tvHoTen;
        TextView tvEmail;
        TextView tvSdt;
        TextView tvTrangThai;
        Button btnThaoTac;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(context);
            convertView = inflater.inflate(layoutId, parent, false);

            holder = new ViewHolder();
            holder.tvHoTen = convertView.findViewById(R.id.tv_ho_ten);
            holder.tvEmail = convertView.findViewById(R.id.tv_email);
            holder.tvSdt = convertView.findViewById(R.id.tv_sdt);
            holder.tvTrangThai = convertView.findViewById(R.id.tv_trang_thai);
            holder.btnThaoTac = convertView.findViewById(R.id.btn_thao_tac_doc_gia);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        final NguoiDung docGia = list.get(position);
        if (docGia != null) {
            String hoTen = (docGia.getHoTen() != null) ? docGia.getHoTen() : "";
            String email = (docGia.getEmail() != null) ? docGia.getEmail() : "";
            String sdt = docGia.getSoDienThoai();
            if (sdt == null || sdt.trim().isEmpty()) {
                sdt = context.getString(R.string.goi5_sdt_chua_cap_nhat);
            }

            holder.tvHoTen.setText(hoTen);
            holder.tvEmail.setText("Email: " + email);
            holder.tvSdt.setText("SĐT: " + sdt);

            if (docGia.getTrangThai() == 1) {
                holder.tvTrangThai.setText(R.string.goi5_trang_thai_hoat_dong);
                holder.tvTrangThai.setTextColor(
                        ContextCompat.getColor(context, R.color.goi5_success_green));
                holder.tvTrangThai.setBackgroundResource(R.drawable.bg_goi5_badge_green);
            } else {
                holder.tvTrangThai.setText(R.string.goi5_trang_thai_da_khoa);
                holder.tvTrangThai.setTextColor(
                        ContextCompat.getColor(context, R.color.goi5_danger_red));
                holder.tvTrangThai.setBackgroundResource(R.drawable.bg_goi5_badge_red);
            }

            holder.btnThaoTac.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (actionListener != null) {
                        actionListener.onMenuClick(v, docGia);
                    }
                }
            });
        }

        return convertView;
    }
}
