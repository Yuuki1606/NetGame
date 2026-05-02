package Util;

import java.lang.reflect.Field;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp tiện ích hỗ trợ làm việc với CSDL quan hệ
 *
 * @author NghiemN
 * @version 1.1 (fix lỗi biến url/pass)
 */
public class XJdbc {

    private static Connection connection;
    private static final String dburl = "jdbc:sqlserver://localhost:1433;databaseName=Quanlyquannet;encrypt=true;trustServerCertificate=true;characterEncoding=UTF-8;";
    private static final String user = "sa";
    private static final String password = "1425";

    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver"); // Driver SQL Server
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * Mở kết nối nếu chưa mở hoặc đã đóng
     */
    public static Connection openConnection() {
        try {
            if (!XJdbc.isReady()) {
                connection = DriverManager.getConnection(dburl, user, password);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return connection;
    }

    /**
     * Đóng kết nối
     */
    public static void closeConnection() {
        try {
            if (XJdbc.isReady()) {
                connection.close();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Kiểm tra kết nối đã sẵn sàng hay chưa
     */
    public static boolean isReady() {
        try {
            return (connection != null && !connection.isClosed());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Thao tác dữ liệu (INSERT, UPDATE, DELETE)
     */
    public static int executeUpdate(String sql, Object... values) {
        try (PreparedStatement stmt = getStmt(sql, values)) {
            return stmt.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Truy vấn dữ liệu (SELECT)
     */
    public static ResultSet executeQuery(String sql, Object... values) {
        try {
            PreparedStatement stmt = getStmt(sql, values);
            return stmt.executeQuery();
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Truy vấn một giá trị duy nhất
     */
    public static <T> T getValue(String sql, Object... values) {
        try (ResultSet rs = executeQuery(sql, values)) {
            if (rs.next()) {
                return (T) rs.getObject(1);
            }
            return null;
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Truy vấn 1 bean (một dòng dữ liệu)
     */
    public static <T> T getSingleBean(Class<T> type, String sql, Object... args) {
        List<T> list = getBeanList(type, sql, args);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * Truy vấn nhiều bean (nhiều dòng dữ liệu)
     */
    public static <T> List<T> getBeanList(Class<T> type, String sql, Object... args) {
        List<T> list = new ArrayList<>();
        try (ResultSet rs = executeQuery(sql, args)) {
            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();
            while (rs.next()) {
                T bean = type.getDeclaredConstructor().newInstance();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = meta.getColumnLabel(i);
                    Object value = rs.getObject(i);
                    try {
                        Field field = type.getDeclaredField(columnName);
                        field.setAccessible(true);
                        field.set(bean, value);
                    } catch (NoSuchFieldException ignore) {
                        // bỏ qua cột không có trong class
                    }
                }
                list.add(bean);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    /**
     * Lấy connection trực tiếp (dùng trong trường hợp đặc biệt)
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dburl, user, password);
    }

    /**
     * Tạo PreparedStatement từ SQL
     */
    private static PreparedStatement getStmt(String sql, Object... values) throws SQLException {
        Connection conn = openConnection();
        PreparedStatement stmt = sql.trim().startsWith("{") ? conn.prepareCall(sql) : conn.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            stmt.setObject(i + 1, values[i]);
        }
        return stmt;
    }

    /**
     * Thực thi INSERT và lấy ID tự sinh
     */
    public static Long executeUpdateWithGeneratedKeys(String sql, Object... args) {
        Long generatedKey = null;
        try (Connection con = DriverManager.getConnection(dburl, user, password);
             PreparedStatement pstmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < args.length; i++) {
                pstmt.setObject(i + 1, args[i]);
            }
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    generatedKey = rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi thực thi SQL và lấy ID tự động sinh: " + e.getMessage(), e);
        }
        return generatedKey;
    }

    public static ResultSet query(String sql, String id) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public static ResultSet query(String sql, int id) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public static ResultSet query(String sql) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
