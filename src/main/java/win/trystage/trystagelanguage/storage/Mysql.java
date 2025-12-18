package win.trystage.trystagelanguage.storage;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import win.trystage.trystagelanguage.Config;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Mysql extends Storage {
    public static HikariDataSource dataSource;
    private static final String TABLE_NAME = "menu_languages";

    public static void initDB() {
        HikariConfig config = new HikariConfig();
        String host = Config.yml.getString("mysql.host");
        String user = Config.yml.getString("mysql.user");
        String passwd = Config.yml.getString("mysql.passwd");
        int port = Config.yml.getInt("mysql.port");
        String database = Config.yml.getString("mysql.database");

        config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + database);
        config.setUsername(user);
        config.setPassword(passwd);

        // 优化连接池配置
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(5);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);

        dataSource = new HikariDataSource(config);
        createTableIfNotExists();
    }

    private static void createTableIfNotExists() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                "lang_key VARCHAR(50) PRIMARY KEY, " +          // 语言键，如 zh_CN, en_US
                "name VARCHAR(255) NOT NULL, " +               // 语言显示名称（支持颜色代码）
                "display_name VARCHAR(100) NOT NULL, " +       // 语言名称（用于标识）
                "aliases TEXT, " +                             // 别名列表，逗号分隔
                "icon VARCHAR(100) NOT NULL, " +               // 图标材质
                "lore TEXT, " +                                // 物品描述（Lore）
                "click VARCHAR(255), " +               // 点击提示消息
                "display_order INT DEFAULT 0, " +              // 显示顺序
                "enabled BOOLEAN DEFAULT TRUE" +               // 是否启用
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";

        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_enabled_order ON " + TABLE_NAME + " (enabled, display_order)");
            System.out.println("[TrystageLanguage] table: " + TABLE_NAME + " created");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 从数据库加载语言列表（已更新字段）
    @Override
    public void reloadLangList() {
        String sql = "SELECT lang_key, name, display_name, aliases, icon, lore, click, display_order " +
                "FROM " + TABLE_NAME + " WHERE enabled = TRUE ORDER BY display_order";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            languages = new ArrayList<>();

            while (rs.next()) {
                String key = rs.getString("lang_key");
                String name = rs.getString("name");
                String iso = rs.getString("display_name");
                String aliasesStr = rs.getString("aliases");
                String icon = rs.getString("icon");
                String lore = rs.getString("lore");
                String click = rs.getString("click");

                // 处理别名
                List<String> aliases = new ArrayList<>();
                if (aliasesStr != null && !aliasesStr.trim().isEmpty()) {
                    String[] aliasArray = aliasesStr.split(",");
                    for (String alias : aliasArray) {
                        String trimmed = alias.trim();
                        if (!trimmed.isEmpty()) {
                            aliases.add(trimmed);
                        }
                    }
                }

                // 创建Language对象 - 根据你的Language类构造函数调整
                Language language = new Language(
                        iso,    // iso: zh_CN
                        aliases,        // 别名列表
                        icon,           // 图标材质
                        name,           // 显示名: 简体中文
                        lore,           // 描述Lore
                        click    // 点击更换语言
                );

                languages.add(language);
                System.out.println("[TrystageLanguage] Loading Lang: " + key + " - " + iso);
            }

            System.out.println("[TrystageLanguage] Loaded: " + languages.size() + " languages");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 批量插入语言数据（从YML上传时使用）
    public static int batchInsertLanguages(List<Object[]> languageData) {
        String sql = "INSERT INTO " + TABLE_NAME + " (lang_key, display_name, name, aliases, icon, lore, click, display_order) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);
            int count = 0;

            for (Object[] data : languageData) {
                try {
                    pstmt.setString(1, (String) data[0]); // key
                    pstmt.setString(2, (String) data[1]); // display_name
                    pstmt.setString(3, (String) data[2]); // name (带颜色)
                    pstmt.setString(4, (String) data[3]); // aliases
                    pstmt.setString(5, (String) data[4]); // icon
                    pstmt.setString(6, (String) data[5]); // lore
                    pstmt.setString(7, (String) data[6]); // click
                    pstmt.setInt(8, (Integer) data[7]);   // display_order

                    pstmt.addBatch();
                    count++;

                    // 每100条执行一次批量操作
                    if (count % 100 == 0) {
                        pstmt.executeBatch();
                    }
                } catch (Exception e) {
                    System.err.println("[TrystageLanguage] 批量插入失败: " + e.getMessage());
                }
            }

            pstmt.executeBatch();
            conn.commit();
            System.out.println("[TrystageLanguage] 批量插入完成，共插入 " + count + " 条语言记录");
            return count;

        } catch (SQLException e) {
            System.err.println("[TrystageLanguage] 批量插入失败: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }

    // 关闭数据库连接
    public static void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("[TrystageLanguage] Closing connection");
        }
    }
}