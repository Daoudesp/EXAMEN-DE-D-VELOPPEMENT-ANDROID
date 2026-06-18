package com.example.projet_devmobile.util;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.LinearLayout;

import com.example.projet_devmobile.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class NoteUtils {

    public static final String[] NOTE_COLORS = {
            "000000",
            "FFFFFF",
            "828282",
            "219653",
            "EB5757",
            "2F80ED",
            "F2C94C",
            "F2994A"
    };

    private NoteUtils() {
    }

    public static int parseColor(String colorHex) {
        String normalized = colorHex.startsWith("#") ? colorHex.substring(1) : colorHex;
        return android.graphics.Color.parseColor("#FF" + normalized);
    }

    public static String formatDate(long timestamp) {
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        return formatter.format(new Date(timestamp));
    }

    public static void populateColorPalette(Context context, LinearLayout paletteLayout,
                                            String selectedColorHex,
                                            OnColorSelectedListener listener) {
        paletteLayout.removeAllViews();

        for (String colorHex : NOTE_COLORS) {
            View colorView = new View(context);
            int size = context.getResources().getDimensionPixelSize(R.dimen.color_circle_size);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMargins(0, 0, 0, context.getResources().getDimensionPixelSize(R.dimen.color_circle_margin));
            colorView.setLayoutParams(params);

            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.OVAL);
            drawable.setColor(parseColor(colorHex));

            if ("FFFFFF".equalsIgnoreCase(colorHex)) {
                drawable.setStroke(2, parseColor("828282"));
            }

            boolean isSelected = colorHex.equalsIgnoreCase(selectedColorHex);
            if (isSelected) {
                drawable.setStroke(4, parseColor("000000"));
            }

            colorView.setBackground(drawable);
            colorView.setContentDescription(colorHex);
            colorView.setOnClickListener(v -> listener.onColorSelected(colorHex));
            paletteLayout.addView(colorView);
        }
    }

    public interface OnColorSelectedListener {
        void onColorSelected(String colorHex);
    }
}
