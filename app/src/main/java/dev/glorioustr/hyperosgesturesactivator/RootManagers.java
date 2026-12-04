package dev.glorioustr.hyperosgesturesactivator;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;

/** Launchable root manager apps visible in the current Android user profile. */
final class RootManagers {
    private static final String[][] KNOWN = {
            {"me.yuki.fina", "FinaSU"},
            {"me.yuki.fina.pr", "FinaSU (PR)"},
            {"me.yuki.aster", "Aster"},
            {"me.yuki.folksu", "FolkSU"},
            {"me.yuki.folk", "FolkPatch"},
            {"com.topjohnwu.magisk", "Magisk"},
            {"io.github.vvb2060.magisk", "Kitsune Mask"},
            {"me.weishu.kernelsu", "KernelSU"},
            {"com.rifsxd.ksunext", "KernelSU Next"},
            {"com.sukisu.ultra", "SukiSU Nova"},
            {"com.resukisu.resukisu", "BakaSU"},
            {"io.github.a13e300.mksu", "MKSU"},
            {"me.bmax.apatch", "APatch"},
            {"me.garfieldhan.apatch.next", "APatch Next"},
            {"com.linux.permissionmanager", "SKRoot"}
    };
    private static final String[] LABELS = {
            "finasu", "aster", "folksu", "folkpatch", "folkpatchd",
            "magisk", "kitsune mask", "kernelsu", "sukisu",
            "yukisu", "apatch", "bakasu", "resukisu", "skroot",
            "kowsu", "kazesu", "rksu", "sakisu", "mksu", "xxksu"
    };

    private RootManagers() { }

    static List<Manager> find(Context context) {
        PackageManager packages = context.getPackageManager();
        LinkedHashMap<String, Manager> found = new LinkedHashMap<>();
        for (String[] known : KNOWN) {
            if (packages.getLaunchIntentForPackage(known[0]) != null) {
                found.put(known[0], new Manager(known[0], known[1]));
            }
        }
        Intent launcher = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo info : packages.queryIntentActivities(launcher, 0)) {
            if (info.activityInfo == null) continue;
            String packageName = info.activityInfo.packageName;
            if (found.containsKey(packageName) || packageName.equals(context.getPackageName())) continue;
            CharSequence label = info.loadLabel(packages);
            if (label != null && isManagerLabel(label.toString())) {
                found.put(packageName, new Manager(packageName, label.toString().trim()));
            }
        }
        return new ArrayList<>(found.values());
    }

    private static boolean isManagerLabel(String label) {
        String normalized = label.trim().toLowerCase(Locale.ROOT);
        for (String name : LABELS) {
            if (normalized.equals(name) || normalized.startsWith(name + " ")
                    || normalized.startsWith(name + "(") || normalized.startsWith(name + "-")) {
                return true;
            }
        }
        return false;
    }

    static final class Manager {
        final String packageName;
        final String name;

        Manager(String packageName, String name) {
            this.packageName = packageName;
            this.name = name;
        }
    }
}
