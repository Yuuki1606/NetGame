package Util;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import Util.XJdbc;


public class XQuery {

    public static <B> B getSingleBean(Class<B> beanClass, String sql, Object... values) {
        List<B> list = XQuery.getBeanList(beanClass, sql, values);
        if (!list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }

    public static <B> List<B> getBeanList(Class<B> beanClass, String sql, Object... values) {
        List<B> list = new ArrayList<>();
        try (ResultSet resultSet = XJdbc.executeQuery(sql, values)) { // Sử dụng XJdbc để thực thi truy vấn
            while (resultSet.next()) {
                list.add(XQuery.readBean(resultSet, beanClass));
            }
        } catch (Exception ex) {
            throw new RuntimeException("Error fetching bean list for " + beanClass.getSimpleName(), ex);
        }
        return list;
    }

    // Phương thức chính để ánh xạ ResultSet row sang một đối tượng Bean
    private static <B> B readBean(ResultSet resultSet, Class<B> beanClass) throws Exception {
        B bean = beanClass.getDeclaredConstructor().newInstance();
        ResultSetMetaData metaData = resultSet.getMetaData();
        int columnCount = metaData.getColumnCount();

        for (int i = 1; i <= columnCount; i++) {
            String columnName = metaData.getColumnLabel(i); // Lấy tên nhãn cột từ ResultSet
            Object value = resultSet.getObject(i);

            // Tìm trường phù hợp trong beanClass cho cột hiện tại
            Field field = findFieldForColumn(beanClass, columnName);

            if (field != null) {
                try {
                    field.setAccessible(true); // Cho phép truy cập vào các trường private
                    field.set(bean, value);
                } catch (IllegalArgumentException e) {
                    System.err.printf("Type mismatch: Cannot set value '%s' (type %s) for field '%s' (type %s) for column '%s'.\r\n",
                                      value, value != null ? value.getClass().getName() : "null",
                                      field.getName(), field.getType().getName(), columnName);
                    e.printStackTrace();
                }
            } else {
                // Chỉ cảnh báo nếu không tìm thấy trường, không ném ngoại lệ để cho phép các cột không ánh xạ
                System.out.printf("Warning: No matching field found in %s for column '%s'.\r\n", beanClass.getSimpleName(), columnName);
            }
        }
        return bean;
    }

    // Helper method để tìm trường trong Class beanClass khớp với tên cột
    private static Field findFieldForColumn(Class<?> beanClass, String columnName) {
        // 1. Thử khớp chính xác tên trường (không phân biệt chữ hoa/thường)
        for (Field field : beanClass.getDeclaredFields()) {
            if (field.getName().equalsIgnoreCase(columnName)) {
                return field;
            }
        }

        // 2. Thử các ánh xạ cụ thể từ tên cột DB sang tên trường Entity
        // Điều này cần thiết cho các trường hợp tên không khớp trực tiếp (ví dụ: MaNhanVien -> id)
        String mappedFieldName = null;
        switch (columnName) {
            case "MaNhanVien": mappedFieldName = "id"; break;
            case "HoTen": mappedFieldName = "hoten"; break;
            case "TenDangNhap": mappedFieldName = "username"; break;
            case "MatKhau": mappedFieldName = "password"; break;
            case "VaiTro": mappedFieldName = "admin"; break;
            case "SoDienThoai": mappedFieldName = "number"; break;
            case "TrangThai": mappedFieldName = "status"; break;
            // Thêm các ánh xạ khác tại đây cho các Entity khác nếu cần
        }
        if (mappedFieldName != null) {
            try {
                return beanClass.getDeclaredField(mappedFieldName);
            } catch (NoSuchFieldException e) {
                // Bỏ qua, có thể tên field đã được đổi hoặc không tồn tại, thử cách khác
            }
        }
        
        // 3. Thử chuyển đổi tên cột sang camelCase để khớp (ví dụ: "so_dien_thoai" -> "soDienThoai")
        // Dùng cho các trường hợp tên cột DB là snake_case hoặc PascalCase không có ánh xạ cụ thể
        String camelCaseColumnName = toCamelCase(columnName);
        if (!columnName.equals(camelCaseColumnName)) { // Tránh kiểm tra lại nếu đã là camelCase
            try {
                Field field = beanClass.getDeclaredField(camelCaseColumnName);
                if (field != null) return field;
            } catch (NoSuchFieldException e) {
                // Bỏ qua
            }
        }

        return null; // Không tìm thấy trường khớp
    }

    // Helper method để chuyển đổi từ snake_case hoặc PascalCase sang camelCase
    private static String toCamelCase(String s) {
        if (s == null || s.isEmpty()) {
            return s;
        }
        StringBuilder sb = new StringBuilder();
        boolean capitalizeNext = false;
        // Xử lý PascalCase ban đầu (ví dụ: HoTen -> hoTen)
        if (s.length() > 0 && Character.isUpperCase(s.charAt(0))) {
            sb.append(Character.toLowerCase(s.charAt(0)));
            // Bắt đầu từ ký tự thứ 2
            for (int i = 1; i < s.length(); i++) {
                char c = s.charAt(i);
                if (c == '_') {
                    capitalizeNext = true;
                } else {
                    if (capitalizeNext) {
                        sb.append(Character.toUpperCase(c));
                        capitalizeNext = false;
                    } else {
                        sb.append(c);
                    }
                }
            }
        } else { // Xử lý snake_case hoặc camelCase
            for (char c : s.toCharArray()) {
                if (c == '_') {
                    capitalizeNext = true;
                } else {
                    if (capitalizeNext) {
                        sb.append(Character.toUpperCase(c));
                        capitalizeNext = false;
                    } else {
                        sb.append(Character.toLowerCase(c));
                    }
                }
            }
        }
        return sb.toString();
    }
}