package DAO.DAOImpl;

import Entity.NhanVien;
import Util.XJdbc;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class NhanVienDAO {

    public static NhanVien selectById(String maNV) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    // Lấy tất cả nhân viên
    public List<NhanVien> selectAll() {
        String sql = "SELECT * FROM NhanVien";
        List<NhanVien> list = new ArrayList<>();
        try (ResultSet rs = XJdbc.query(sql)) {
            while (rs.next()) {
                list.add(readFromResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Tìm nhân viên theo mã
    public NhanVien findById(int id) {
        String sql = "SELECT * FROM NhanVien WHERE MaNhanVien = ?";
        try (ResultSet rs = XJdbc.query(sql, id)) {
            if (rs.next()) {
                return readFromResultSet(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Hàm dựng entity từ ResultSet
    private NhanVien readFromResultSet(ResultSet rs) throws Exception {
        NhanVien nv = new NhanVien();
        nv.setMaNV(rs.getInt("MaNhanVien"));
        nv.setTenNV(rs.getNString("HoTen"));
        nv.setTenDangNhap(rs.getString("TenDangNhap"));
        nv.setMatKhau(rs.getString("MatKhau"));
        nv.setVaiTro(rs.getBoolean("VaiTro"));
        nv.setSoDienThoai(rs.getString("SoDienThoai"));
        nv.setTrangThai(rs.getNString("TrangThai"));
        return nv;
    }
}
