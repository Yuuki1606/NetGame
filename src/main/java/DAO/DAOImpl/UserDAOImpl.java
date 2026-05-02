/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO.DAOImpl;

/**
 *
 * @author tranm
 */
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import DAO.UserDAO;
import Entity.User;
import Util.XJdbc;
import Util.XQuery;
public class UserDAOImpl  implements UserDAO{
    // Đảm bảo thứ tự cột trong INSERT statement khớp với thứ tự các tham số
    String insertSql = "INSERT INTO NhanVien (MaNhanVien, HoTen, TenDangNhap, MatKhau, VaiTro, SoDienThoai, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?)";
    // Đảm bảo thứ tự cột trong UPDATE statement khớp với thứ tự các tham số, và TenDangNhap là điều kiện WHERE
    String updateSql = "UPDATE NhanVien SET HoTen=?, MatKhau=?, VaiTro=?, SoDienThoai=?, TrangThai=? WHERE TenDangNhap=?";
    String deleteSql = "DELETE FROM NhanVien WHERE TenDangNhap=?";
    String findAllSql = "SELECT * FROM NhanVien";
    String findByIdSql = "SELECT * FROM NhanVien WHERE TenDangNhap=?";

    @Override
    public User create(User entity){
        // Thứ tự tham số: id, hoten, username, password, admin, number, status
        XJdbc.executeUpdate(insertSql, entity.getId(), entity.getHoten(), entity.getUsername(), entity.getPassword(),
        entity.isAdmin(), entity.getNumber(), entity.getStatus());
        return entity;
    }

    @Override
    public void update(User entity) {
        // Thứ tự tham số trong updateSql: HoTen, MatKhau, VaiTro, SoDienThoai, TrangThai (cho SET), TenDangNhap (cho WHERE)
        XJdbc.executeUpdate(updateSql, entity.getId(), entity.getHoten(), entity.getUsername(), entity.getPassword(),
        entity.isAdmin(), entity.getNumber(), entity.getStatus());
    }

    @Override
    public void deleteById(String id) {
        XJdbc.executeUpdate(deleteSql, id);
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT * FROM NhanVien";
        List<User> list = new ArrayList<>();
        try (ResultSet rs = XJdbc.executeQuery(sql)) {
            while (rs.next()) {
                User entity = new User();
                entity.setId(rs.getInt("MaNhanVien"));
                entity.setHoten(rs.getString("HoTen")); // Đảm bảo đúng tên cột "HoTen"
                entity.setUsername(rs.getString("TenDangNhap"));
                entity.setPassword(rs.getString("MatKhau"));
                entity.setAdmin(rs.getBoolean("VaiTro"));
                entity.setNumber(rs.getString("SoDienThoai"));
                entity.setStatus(rs.getString("TrangThai"));
                list.add(entity);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khi truy vấn tất cả người dùng", e);
        }
        return list;
    }

    @Override
    public User findById(String id) {
        // XQuery.getSingleBean sẽ tự động ánh xạ ResultSet sang đối tượng User
        return XQuery.getSingleBean(User.class, findByIdSql, id);
    }
}
