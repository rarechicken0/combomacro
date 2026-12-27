package combomacro;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static final int ROWS = 6;

    public static class Row {
        public String[] keys = {"", "", "", ""};
        public String trigger = "";
        public int delayTicks = 2; // 1 tick = 0.05s
    }

    public Row[] rows = new Row[ROWS];

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("combomacro.json");
    }

    public static Config load() {
        Config c = null;
        try {
            if (Files.exists(file())) c = new Gson().fromJson(Files.readString(file()), Config.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (c == null || c.rows == null || c.rows.length != ROWS) c = new Config();
        for (int i = 0; i < ROWS; i++) if (c.rows[i] == null) c.rows[i] = new Row();
        return c;
    }

    public void save() {
        try {
            Files.writeString(file(), new Gson().toJson(this));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
