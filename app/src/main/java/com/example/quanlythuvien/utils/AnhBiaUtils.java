package com.example.quanlythuvien.utils;

import com.example.quanlythuvien.R;

/**
 * Cot Sach.anhBia luu TEN anh drawable (TEXT), vi du "img_book_01".
 * Lop nay doi ten do thanh id anh de hien len ImageView.
 */
public final class AnhBiaUtils {

    private static final String[] TEN_ANH = {
            "img_book_01", "img_book_02", "img_book_03", "img_book_04",
            "img_book_05", "img_book_06", "img_book_07", "img_book_08",
            "img_book_09", "img_book_10", "img_book_11", "img_book_12"
    };

    private static final int[] ID_ANH = {
            R.drawable.img_book_01, R.drawable.img_book_02, R.drawable.img_book_03, R.drawable.img_book_04,
            R.drawable.img_book_05, R.drawable.img_book_06, R.drawable.img_book_07, R.drawable.img_book_08,
            R.drawable.img_book_09, R.drawable.img_book_10, R.drawable.img_book_11, R.drawable.img_book_12
    };

    private AnhBiaUtils() {
    }

    public static String[] getDanhSachTen() {
        return TEN_ANH.clone();
    }

    // Ten null hoac khong co trong danh sach thi dung anh dau tien.
    public static int getDrawableId(String tenAnh) {
        for (int i = 0; i < TEN_ANH.length; i++) {
            if (TEN_ANH[i].equals(tenAnh)) {
                return ID_ANH[i];
            }
        }
        return ID_ANH[0];
    }
}
