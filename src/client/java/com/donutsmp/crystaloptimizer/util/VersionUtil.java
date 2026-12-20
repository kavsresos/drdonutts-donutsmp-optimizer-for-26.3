package com.donutsmp.crystaloptimizer.util;

import com.donutsmp.crystaloptimizer.packet.impl.VersionPacket;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

public class VersionUtil {
    private static final Pattern SEMVER_3_WITH_OPTIONAL_SNAPSHOT = Pattern.compile("^(\\d+)\\.(\\d+)\\.(\\d+)(?:-SNAPSHOT)?$", Pattern.CASE_INSENSITIVE);

    public static String getModVersion() {
        return FabricLoader.getInstance().getModContainer("donutsmp_crystal_optimizer")
                .map(ModContainer::getMetadata)
                .map(metadata -> metadata.getVersion().getFriendlyString())
                .orElse("unknown");
    }

    public static VersionPacket createVersionPacket() {
        return parseToVersionPacket(getModVersion());
    }

    public static VersionPacket parseToVersionPacket(String versionString) {
        if (versionString == null) {
            return new VersionPacket(0, 0, 0, false);
        }
        String v = versionString.trim();
        boolean snapshot = v.toUpperCase(Locale.ROOT).endsWith("-SNAPSHOT");
        Matcher m = SEMVER_3_WITH_OPTIONAL_SNAPSHOT.matcher(v);
        if (!m.matches()) {
            return new VersionPacket(0, 0, 0, snapshot);
        }
        return new VersionPacket(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)), snapshot);
    }
}
