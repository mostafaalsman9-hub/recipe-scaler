package com.mano.recipe;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.*;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;
import java.util.regex.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#190A06"), CARD = Color.parseColor("#33190F"), OR = Color.parseColor("#FB923C"), TXT = Color.parseColor("#FFF3EA"), SUB = Color.parseColor("#C4A190");
    EditText list, from, to; TextView out;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    EditText input(String hint, int lines, boolean num) { EditText e = new EditText(this); e.setHint(hint); e.setHintTextColor(SUB); e.setTextColor(TXT); e.setTextSize(16); e.setBackground(bg(CARD, 14)); e.setPadding(dp(12), dp(10), dp(12), dp(10)); e.setGravity(Gravity.START | Gravity.TOP);
        if (num) { e.setInputType(InputType.TYPE_CLASS_NUMBER); e.setSingleLine(true); e.setGravity(Gravity.CENTER); } else e.setMinLines(lines); return e; }
    TextWatcher w = new TextWatcher() { public void beforeTextChanged(CharSequence s, int a, int b, int d) {} public void onTextChanged(CharSequence s, int a, int b, int d) {} public void afterTextChanged(Editable e) { calc(); } };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🍳 مقادير", 30, OR, true)); c.addView(tv("كبّر أو صغّر أي وصفة حسب عدد الأشخاص", 14, SUB, false));
        list = input("اكتب المقادير، كل مكوّن في سطر:\n2 كوب دقيق\n1/2 كوب سكر\n3 بيضات\n1.5 ملعقة كبيرة زيت", 7, false); list.addTextChangedListener(w); c.addView(list, lp(14));
        LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL); from = input("", 1, true); to = input("", 1, true); from.setText("4"); to.setText("6"); from.addTextChangedListener(w); to.addTextChangedListener(w);
        r.addView(tv("الوصفة لـ", 15, TXT, true)); r.addView(from, new LinearLayout.LayoutParams(dp(70), -2)); r.addView(tv("أشخاص، أريدها لـ", 15, TXT, true)); r.addView(to, new LinearLayout.LayoutParams(dp(70), -2)); c.addView(r, lp(12));
        out = tv("", 17, TXT, false); out.setPadding(dp(16), dp(16), dp(16), dp(16)); out.setBackground(bg(Color.parseColor("#5A2A12"), 18)); out.setTextIsSelectable(true); c.addView(out, lp(14));
        c.addView(tv("جدول تحويل سريع", 16, OR, true), lp(20));
        c.addView(tv("1 كوب = 240 مل ≈ 16 ملعقة كبيرة\n1 ملعقة كبيرة = 15 مل = 3 ملاعق صغيرة\n1 ملعقة صغيرة = 5 مل\n1 كوب دقيق ≈ 125 جم   •   1 كوب سكر ≈ 200 جم\n1 كوب أرز ≈ 185 جم   •   1 كوب زيت ≈ 220 جم\n1 أوقية = 28 جم   •   1 رطل = 454 جم\n180°م = 356°ف   •   200°م = 392°ف", 14, TXT, false), lp(6));
        c.addView(tv("الأوزان بالكوب تقريبية وتختلف حسب نوع المكوّن وطريقة الكيل. التحويل يغيّر الأرقام فقط، ومقادير التوابل والخميرة والبيكنج باودر قد لا تتناسب خطياً في الكميات الكبيرة جداً.", 12, SUB, false), lp(10));
        setContentView(sv); calc();
    }

    static String norm(String s) { StringBuilder b = new StringBuilder(); for (char ch : s.toCharArray()) { if (ch >= '٠' && ch <= '٩') b.append((char) ('0' + (ch - '٠'))); else if (ch == '½') b.append("1/2"); else if (ch == '¼') b.append("1/4"); else if (ch == '¾') b.append("3/4"); else if (ch == '٫') b.append('.'); else b.append(ch); } return b.toString(); }
    static final Pattern P = Pattern.compile("^\\s*(\\d+\\s+\\d+/\\d+|\\d+/\\d+|\\d+(?:[.,]\\d+)?)(.*)$");

    String fmt(double v) {
        if (v >= 10) return String.format(Locale.US, "%.0f", v); double fr = v - Math.floor(v); int w = (int) Math.floor(v); String[] nm = {"", "1/4", "1/3", "1/2", "2/3", "3/4"}; double[] vv = {0, .25, 1 / 3.0, .5, 2 / 3.0, .75};
        int best = 0; double bd = 9; for (int i = 0; i < vv.length; i++) { double d = Math.abs(fr - vv[i]); if (d < bd) { bd = d; best = i; } } if (Math.abs(fr - 1) < bd) { w++; best = 0; bd = 0; }
        if (bd < 0.04) return best == 0 ? String.valueOf(w) : (w == 0 ? "" : w + " و") + nm[best]; return String.format(Locale.US, "%.1f", v).replace(".0", "");
    }

    void calc() {
        if (out == null) return; double a, b; try { a = Double.parseDouble(norm(from.getText().toString())); b = Double.parseDouble(norm(to.getText().toString())); } catch (Exception e) { out.setText("اكتب عدد الأشخاص"); return; }
        if (a <= 0 || b <= 0) { out.setText("عدد الأشخاص لازم يكون أكبر من صفر"); return; } double k = b / a; StringBuilder s = new StringBuilder("🔁 المعامل: ×" + String.format(Locale.US, "%.2f", k) + "\n");
        for (String line : norm(list.getText().toString()).split("\n")) { if (line.trim().isEmpty()) continue; Matcher m = P.matcher(line); if (!m.matches()) { s.append("\n• ").append(line.trim()).append("  (بدون رقم)"); continue; }
            String q = m.group(1).trim().replace(',', '.'); double v;
            try { if (q.contains(" ")) { String[] p = q.split("\\s+"); String[] f = p[1].split("/"); v = Double.parseDouble(p[0]) + Double.parseDouble(f[0]) / Double.parseDouble(f[1]); } else if (q.contains("/")) { String[] f = q.split("/"); v = Double.parseDouble(f[0]) / Double.parseDouble(f[1]); } else v = Double.parseDouble(q); }
            catch (Exception e) { s.append("\n• ").append(line.trim()); continue; }
            s.append("\n• ").append(fmt(v * k)).append(m.group(2)); }
        out.setText(s.toString());
    }
}
