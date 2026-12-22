package com.example.quanlythuvien.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.quanlythuvien.R;
import com.example.quanlythuvien.model.Sach;
import com.example.quanlythuvien.model.TheLoai;
import com.example.quanlythuvien.utils.AnhBiaUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SachAdminAdapter extends BaseAdapter {

    private static final int MAU_HET_SACH = 0xFFC53030;

    public interface OnTuyChonListener {
        void onTuyChon(View anchor, Sach sach);
    }

    private final Context context;
    private final OnTuyChonListener listener;
    private final List<Sach> list = new ArrayList<>();
    private final Map<Integer, String> tenTheLoai = new HashMap<>();

    public SachAdminAdapter(Context context, OnTuyChonListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setData(List<Sach> data, List<TheLoai> danhSachTheLoai) {
        list.clear();
        list.addAll(data);
        tenTheLoai.clear();
        for (TheLoai theLoai : danhSachTheLoai) {
            tenTheLoai.put(theLoai.getMaTheLoai(), theLoai.getTenTheLoai());
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public Sach getItem(int position) {
        return list.get(position);
    }

    @Override
    public long getItemId(int position) {
        return list.get(position).getMaSach();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_sach_admin, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Sach sach = getItem(position);
        String theLoai = tenTheLoai.get(sach.getMaTheLoai());

        holder.ivAnhBia.setImageResource(AnhBiaUtils.getDrawableId(sach.getAnhBia()));
        holder.tvTenSach.setText(sach.getTenSach());
        holder.tvMaVaTacGia.setText(
                context.getString(R.string.ma_va_tac_gia, sach.getMaCode(), sach.getTacGia()));
        holder.tvTheLoai.setText(theLoai == null ? context.getString(R.string.chua_phan_loai) : theLoai);
        holder.tvTonKho.setText(
                context.getString(R.string.ton_kho, sach.getSoLuongCon(), sach.getTongSoLuong()));
        holder.tvTonKho.setTextColor(sach.getSoLuongCon() == 0
                ? MAU_HET_SACH
                : ContextCompat.getColor(context, R.color.forest_button));
        holder.tvNoiBat.setVisibility(sach.getNoiBat() == 1 ? View.VISIBLE : View.GONE);
        holder.btnTuyChon.setContentDescription(
                context.getString(R.string.mo_ta_nut_tuy_chon, sach.getTenSach()));
        holder.btnTuyChon.setOnClickListener(v -> listener.onTuyChon(v, sach));
        return convertView;
    }

    private static class ViewHolder {
        final ImageView ivAnhBia;
        final TextView tvTenSach;
        final TextView tvMaVaTacGia;
        final TextView tvTheLoai;
        final TextView tvTonKho;
        final TextView tvNoiBat;
        final ImageButton btnTuyChon;

        ViewHolder(View view) {
            ivAnhBia = view.findViewById(R.id.ivAnhBia);
            tvTenSach = view.findViewById(R.id.tvTenSach);
            tvMaVaTacGia = view.findViewById(R.id.tvMaVaTacGia);
            tvTheLoai = view.findViewById(R.id.tvTheLoai);
            tvTonKho = view.findViewById(R.id.tvTonKho);
            tvNoiBat = view.findViewById(R.id.tvNoiBat);
            btnTuyChon = view.findViewById(R.id.btnTuyChon);
        }
    }
}
