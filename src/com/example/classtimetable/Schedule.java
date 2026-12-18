package com.example.classtimetable;

import java.util.Calendar;
import java.util.Locale;

/** Single source of truth used by both the full app and the home-screen widget. */
public final class Schedule {

    public static final class ClassItem {
        public final int start, end;
        public final String subject, teachers;
        public ClassItem(int sh, int sm, int eh, int em, String subject, String teachers) {
            this.start = sh * 60 + sm; this.end = eh * 60 + em;
            this.subject = subject; this.teachers = teachers;
        }
        public String shortTime() { return fmt(start); }
        public String timeLabel() { return fmt(start) + " – " + fmt(end); }
        private static String fmt(int m) {
            int h = m / 60, x = m % 60;
            String ap = h >= 12 ? "PM" : "AM";
            int hh = h % 12; if (hh == 0) hh = 12;
            return String.format(Locale.US, "%d:%02d %s", hh, x, ap);
        }
    }

    public static final class Leisure {
        public final String text, key;
        public Leisure(String text, String key) { this.text = text; this.key = key; }
    }

    private static final ClassItem[] MONDAY = {
        new ClassItem(9,30,12,45,"Camp / Clinicals",""),
        new ClassItem(13,30,14,15,"Pathology","Dr. Naik"),
        new ClassItem(14,15,15,0,"OBG","Dr. Sahithi"),
        new ClassItem(15,0,15,45,"Pathology","Dr. Thiyaga Priya"),
        new ClassItem(15,45,16,30,"Organon","Dr. Pradeep"),
    };
    private static final ClassItem[] TUESDAY = {
        new ClassItem(9,30,11,30,"Clinicals",""),
        new ClassItem(11,45,12,45,"Pathology","Dr. Naik"),
        new ClassItem(13,30,14,15,"Organon","Dr. Pradeep"),
        new ClassItem(14,15,15,0,"POM","Dr. Priyanka"),
        new ClassItem(15,0,16,30,"Pathology / FMT Lab",""),
    };
    private static final ClassItem[] WEDNESDAY = {
        new ClassItem(9,30,10,30,"OBG","Dr. Sahithi"),
        new ClassItem(10,30,11,30,"FMT","Dr. Veerendranth"),
        new ClassItem(11,45,12,45,"OBG","Dr. Sahithi"),
        new ClassItem(13,30,14,15,"Materia Medica","Dr. Cithanjali"),
        new ClassItem(14,15,15,0,"POM","Dr. Priyanka"),
        new ClassItem(15,0,16,30,"Pathology / FMT Lab",""),
    };
    private static final ClassItem[] THURSDAY = {
        new ClassItem(9,30,11,30,"Clinicals",""),
        new ClassItem(11,45,12,45,"FMT","Dr. Veerendranth T"),
        new ClassItem(13,30,14,15,"Pathology","Dr. Naik"),
        new ClassItem(14,15,15,0,"Organon","Dr. Rahena"),
        new ClassItem(15,0,15,45,"Repertory","Dr. Sreeshamna"),
        new ClassItem(15,45,16,30,"Materia Medica","Dr. Cithanjali"),
    };
    private static final ClassItem[] FRIDAY = {
        new ClassItem(9,30,11,30,"Clinicals",""),
        new ClassItem(11,45,12,45,"FMT","Dr. Veerendranth"),
        new ClassItem(13,30,14,15,"Materia Medica","Dr. Jayanthi"),
        new ClassItem(14,15,15,0,"Organon","Dr. Pradeep"),
        new ClassItem(15,0,15,45,"Pathology","Dr. Naik"),
        new ClassItem(15,45,16,30,"Materia Medica","Dr. Cithanjali"),
    };
    private static final ClassItem[] SATURDAY = {
        new ClassItem(9,30,10,30,"Surgery","Dr. Suchithra"),
        new ClassItem(10,30,11,30,"Materia Medica","Dr. Jayanthi"),
        new ClassItem(11,45,12,45,"Surgery","Dr. Suchithra"),
        new ClassItem(13,30,14,15,"Library",""),
        new ClassItem(14,15,16,30,"Seminar",""),
    };
    private static final ClassItem[] NONE = new ClassItem[0];
    private static final ClassItem[][] WEEK = new ClassItem[8][];
    static {
        WEEK[Calendar.SUNDAY]=NONE; WEEK[Calendar.MONDAY]=MONDAY; WEEK[Calendar.TUESDAY]=TUESDAY;
        WEEK[Calendar.WEDNESDAY]=WEDNESDAY; WEEK[Calendar.THURSDAY]=THURSDAY;
        WEEK[Calendar.FRIDAY]=FRIDAY; WEEK[Calendar.SATURDAY]=SATURDAY;
    }
    public static ClassItem[] forDay(int d) { ClassItem[] x = WEEK[d]; return x==null?NONE:x; }

    /** Sunday-only time-based messages. */
    public static Leisure sundayLine(int m) {
        if (m >= 600 && m < 750) return new Leisure("Em undhi le inka", "sunday");
        if (m >= 780 && m < 840) return new Leisure("sooper tasteuu", "sunday");
        if (m >= 960 && m < 1140) return new Leisure("ipudu ayina worklu rayi!!", "sunday");
        if (m >= 1200 && m < 1320) return new Leisure("repu veldhama?", "sunday");
        return null;
    }

    /** Sunday display window for the widget's secondary line. */
    public static String sundayWindow(int m) {
        if (m >= 600 && m < 750) return "Morning · 10:00 AM – 12:30 PM";
        if (m >= 780 && m < 840) return "Afternoon · 1:00 PM – 2:00 PM";
        if (m >= 960 && m < 1140) return "Evening · 4:00 PM – 7:00 PM";
        if (m >= 1200 && m < 1320) return "Night · 8:00 PM – 10:00 PM";
        return null;
    }

    /** Daily custom slots, Mon–Sat only (widget only). */
    public static Leisure custom(int day, int m) {
        if (day == Calendar.SUNDAY) return null;
        if (m >= 690 && m < 704) return new Leisure("dehydrated?", "neutral");
        if (m >= 765 && m < 809) return new Leisure("dieting aa?", "neutral");
        return null;
    }

    /** Regular leisure messages (widget only), covering the full day outside classes. */
    public static Leisure leisure(int m) {
        if (m>=1380 || m<240) return new Leisure("Paduko bro","paduko");
        if (m>=240 && m<360) return new Leisure("Topper lecharu","topper");
        if (m>=360 && m<420) return new Leisure("nidra poyindi chaalu","nidra");
        if (m>=420 && m<570) return new Leisure("Proxy veyaru","proxy");
        if (m>=990 && m<1140) return new Leisure("Rest tisko","rest");
        if (m>=1140 && m<1320) return new Leisure("Chadukondi 1stuu","chadukondi");
        if (m>=1320 && m<1380) return new Leisure("Padukunta annav","padukunta");
        return null;
    }
    /** Minutes until the widget word next changes (class/leisure/custom boundary). */
    public static int minutesToNextChange(int day, int m) {
        java.util.ArrayList<Integer> b = new java.util.ArrayList<>();
        if (day == Calendar.SUNDAY) {
            int[] s = {240, 360, 420, 570, 600, 750, 780, 840, 960, 1140, 1200, 1320, 1380};
            for (int x : s) b.add(x);
        } else {
            for (ClassItem c : forDay(day)) { b.add(c.start); b.add(c.end); }
            int[] L = {240, 360, 420, 570, 990, 1140, 1320, 1380};
            for (int x : L) b.add(x);
            b.add(690); b.add(704); b.add(765); b.add(809);
        }
        int best = Integer.MAX_VALUE;
        for (int x : b) if (x > m && x < best) best = x;
        if (best != Integer.MAX_VALUE) return best - m;
        int first = Integer.MAX_VALUE;
        for (int x : b) if (x < first) first = x;
        return (1440 - m) + first;
    }
    private Schedule() {}
}
