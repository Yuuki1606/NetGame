/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package UI.Admin;


import DAO.DAOImpl.NhanVienDAO;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import DAO.UserDAO;
import DAO.DAOImpl.UserDAOImpl;
import Entity.NhanVien;
import Entity.User;

import UI.LoginJDialog;
import Util.XAuth;
import Util.XDialog;
import java.awt.HeadlessException; // Import for XDialog with parent
import javax.swing.JOptionPane; // For JOptionPane messages
import java.util.regex.Matcher;
import java.util.regex.Pattern; // For validation
import javax.swing.JFrame;
/**
 *
 * @author tranm
 */
public class UserManagerJDialog extends javax.swing.JDialog implements UserController{

    private Object UI;

    /**
     * Creates new form UserManagerJDialog
     * @param parent
     * @param modal
     */
    public UserManagerJDialog(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        init(); // Custom initialization method
    }

    
    UserDAO dao = new UserDAOImpl();
    List<User> items = new java.util.ArrayList<>();
    int row = -1; // Current selected row in table

   private void init() {
        this.setLocationRelativeTo(null); // Center the dialog
        this.open();
    }

    @Override
    public void open() {
        this.fillToTable();
        this.clear();
        this.row = -1; // Reset row selection
        updateStatus(); // Update navigation buttons status
    }

    @Override
    public void fillToTable() {
        DefaultTableModel model = (DefaultTableModel) tblUser.getModel();
        model.setRowCount(0); // Clear existing rows

        try {
            items = dao.findAll(); // Fetch all users
            items.forEach(item -> {
                Object[] rowData = {
                    item.getId(),
                    item.getHoten(),
                    item.getUsername(),
                    item.getPassword(), // Consider not displaying password in plain text in UI
                    item.isAdmin() ? "Quản lý" : "Nhân viên",                    
                    item.getNumber(),
                    item.getStatus()
                };
                model.addRow(rowData);
            });
        } catch (Exception e) {
            XDialog.alert("Lỗi truy vấn dữ liệu: " + e.getMessage());
        }
    }

    @Override
    public void clear() {
        User user = new User();
        user.setAdmin(false); // Default to NhanVien
        user.setStatus("Làm việc"); // Default status

        this.setForm(user);
        this.row = -1;
        this.updateStatus();
        tabs.setSelectedIndex(0); // Switch to the form tab
        setEditable(true); // Enable all fields for new user
        txtId.setEnabled(true); // Explicitly enable ID for new user
    }

    @Override
    public void edit() {
        if (this.row < 0) return; // No row selected

        String username = (String) tblUser.getValueAt(this.row, 2); // Get username from table
        User user = dao.findById(username);
        if (user != null) {
            this.setForm(user);
            tabs.setSelectedIndex(0); // Switch to form tab
            this.updateStatus();
            setEditable(false); // Disable some fields in edit mode
            txtId.setEnabled(false); // ID should not be changed on edit
        }
    }

    @Override
    public void create() { // Renamed from insert()
        User user = getForm();
        if (user == null) return; // Validation failed in getForm

        String confirmPassword = new String(txtconfirm.getText());
        if (!user.getPassword().equals(confirmPassword)) {
            XDialog.alert("Xác nhận mật khẩu không khớp!");
            return;
        }
        
        // Check for duplicate ID or username before creating
        if (dao.findById(user.getUsername()) != null) {
            XDialog.alert("Tên đăng nhập đã tồn tại!");
            return;
        }

        try {
            dao.create(user);
            this.fillToTable();
            this.clear();
            XDialog.alert("Thêm mới thành công!");
        } catch (Exception e) {
            XDialog.alert("Thêm mới thất bại! " + e.getMessage());
        }
    }

    @Override
    public void update() {
        User user = getForm();
        if (user == null) return; // Validation failed in getForm
        
        String confirmPassword = new String(txtconfirm.getText());
        if (!user.getPassword().equals(confirmPassword)) {
            XDialog.alert("Xác nhận mật khẩu không khớp!");
            return;
        }

        try {
            dao.update(user);
            this.fillToTable();
            this.clear(); // Clear form after update
            XDialog.alert("Cập nhật thành công!");
        } catch (Exception e) {
            XDialog.alert("Cập nhật thất bại! " + e.getMessage());
        }
    }

    @Override
    public void delete() {
        if (!XDialog.confirm("Bạn có chắc chắn muốn xóa nhân viên này?")) {
            return;
        }
        String username = txtusername.getText();
        try {
            dao.deleteById(username);
            this.fillToTable();
            this.clear();
            XDialog.alert("Xóa thành công!");
        } catch (Exception e) {
            XDialog.alert("Xóa thất bại! " + e.getMessage());
        }
    }

    @Override
    public void moveFirst() { // Renamed from first()
        this.row = 0;
        this.edit();
    }

    @Override
    public void movePrevious() { // Renamed from prev()
        if (this.row > 0) {
            this.row--;
            this.edit();
        } else {
            this.row = items.size() - 1; // Loop to last
            this.edit();
        }
    }

    @Override
    public void moveNext() { // Renamed from next()
        if (this.row < items.size() - 1) {
            this.row++;
            this.edit();
        } else {
            this.row = 0; // Loop to first
            this.edit();
        }
    }

    @Override
    public void moveLast() { // Renamed from last()
        this.row = items.size() - 1;
        this.edit();
    }
    
    @Override
    public void moveTo(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < items.size()) {
            this.row = rowIndex;
            this.edit();
        }
    }
    
    @Override
    public void setForm(User user) { // Signature matches CrudController now
        txtId.setText(String.valueOf(user.getId()));
        txtfullname.setText(user.getHoten());
        txtusername.setText(user.getUsername());
        txtpassword.setText(user.getPassword());
        txtconfirm.setText(user.getPassword()); // Set confirm field too
        txtNumber.setText(user.getNumber());
        txtStatus.setText(user.getStatus());
        if (user.isAdmin()) {
            rdomanager.setSelected(true);
        } else {
            rdouser.setSelected(true);
        }
    }

    @Override
    public User getForm() { // Signature matches CrudController now
        // Basic validation
        if (txtId.getText().isEmpty() || txtfullname.getText().isEmpty() ||
            txtusername.getText().isEmpty() || txtpassword.getText().length() == 0 ||
            txtconfirm.getText().length() == 0 || txtNumber.getText().isEmpty() ||
            txtStatus.getText().isEmpty()) {
            XDialog.alert("Vui lòng nhập đầy đủ thông tin!");
            return null;
        }
        
        // ID validation
        try {
            Integer.parseInt(txtId.getText());
        } catch (NumberFormatException e) {
            XDialog.alert("Mã nhân viên phải là số nguyên!");
            return null;
        }
        
        // Phone number validation (simple check for digits)
        if (!isValidPhoneNumber(txtNumber.getText())) {
            XDialog.alert("Số điện thoại không hợp lệ (chỉ chứa số)!");
            return null;
        }

        User user = new User();
        user.setId(Integer.parseInt(txtId.getText()));
        user.setHoten(txtfullname.getText());
        user.setUsername(txtusername.getText());
        user.setPassword(new String(txtpassword.getText())); // Get password as String
        user.setAdmin(rdomanager.isSelected()); // Set admin based on radio button selection
        user.setNumber(txtNumber.getText());
        user.setStatus(txtStatus.getText());
        return user;
    }
    
    @Override
    public void setEditable(boolean editable) {
        txtfullname.setEditable(editable);
        txtusername.setEditable(editable);
        txtpassword.setEditable(editable);
        txtconfirm.setEditable(editable);
        rdomanager.setEnabled(editable);
        txtNumber.setEditable(editable);
        txtStatus.setEditable(editable);
        rdouser.setEnabled(editable);
        // ID field is handled separately in clear() and edit()
    }
    
    @Override
    public void checkAll() {
        // This requires custom table model with checkbox column or direct selection manipulation
        // For now, selecting all rows. User can't uncheck individual rows from here.
        tblUser.selectAll();
        XDialog.alert("Đã chọn tất cả các hàng.");
    }
    
    @Override
    public void uncheckAll() {
        tblUser.clearSelection();
        XDialog.alert("Đã bỏ chọn tất cả các hàng.");
    }

    @Override
    public void deleteCheckedItems() {
        int[] selectedRows = tblUser.getSelectedRows();
        if (selectedRows.length == 0) {
            XDialog.alert("Vui lòng chọn ít nhất một mục để xóa.");
            return;
        }

        if (!XDialog.confirm("Bạn có chắc chắn muốn xóa " + selectedRows.length + " nhân viên đã chọn?")) {
            return;
        }

        try {
            // Iterate in reverse to avoid issues with row index changes after deletion
            for (int i = selectedRows.length - 1; i >= 0; i--) {
                String usernameToDelete = (String) tblUser.getValueAt(selectedRows[i], 2); // Assuming username is at column 1
                dao.deleteById(usernameToDelete);
            }
            this.fillToTable();
            this.clear();
            XDialog.alert("Xóa các mục đã chọn thành công!");
        } catch (Exception e) {
            XDialog.alert("Xóa các mục đã chọn thất bại! " + e.getMessage());
        }
    }

    // Helper for phone number validation
    private boolean isValidPhoneNumber(String number) {
        Pattern pattern = Pattern.compile("\\d+"); // Only digits
        Matcher matcher = pattern.matcher(number);
        return matcher.matches();
    }

    // Update status of navigation and action buttons
    void updateStatus() {
        boolean editMode = this.row >= 0;
        boolean first = this.row == 0;
        boolean last = this.row == items.size() - 1;

        // txtId.setEnabled(!editMode); // Handled explicitly in clear() and edit()
        btnCreate.setEnabled(!editMode);
        btnUpdate.setEnabled(editMode);
        btnDelete.setEnabled(editMode);

        btnMoveFirst.setEnabled(editMode && !first);
        btnMovePrevious.setEnabled(editMode && !first);
        btnMoveNext.setEnabled(editMode && !last);
        btnMoveLast.setEnabled(editMode && !last);
        
        btnDeleteCheckedItem.setEnabled(items.size() > 0); // Enable delete checked if there are items
        btnUnCheckAll.setEnabled(items.size() > 0); // Enable uncheck all if there are items
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        buttonGroup2 = new javax.swing.ButtonGroup();
        tabs = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblUser = new javax.swing.JTable();
        btnChooseAll = new javax.swing.JButton();
        btnUnCheckAll = new javax.swing.JButton();
        btnDeleteCheckedItem = new javax.swing.JButton();
        btnchonnhanvien = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtusername = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtfullname = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtpassword = new javax.swing.JTextField();
        txtconfirm = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        rdomanager = new javax.swing.JRadioButton();
        rdouser = new javax.swing.JRadioButton();
        jLabel6 = new javax.swing.JLabel();
        btnCreate = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnMoveFirst = new javax.swing.JButton();
        btnMovePrevious = new javax.swing.JButton();
        btnMoveNext = new javax.swing.JButton();
        btnMoveLast = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        txtId = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        txtNumber = new javax.swing.JTextField();
        txtStatus = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Đăng ký nhân viên");
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblUser.setAutoCreateRowSorter(true);
        tblUser.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã nhân viên", "Họ tên", "Tên đăng nhập", "Mật khẩu", "Vai trò", "Số điện thoại", "Trạng thái", ""
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Object.class, java.lang.Boolean.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        tblUser.setGridColor(new java.awt.Color(51, 51, 255));
        tblUser.setRowHeight(40);
        tblUser.setShowGrid(true);
        tblUser.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblUserMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblUser);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 0, 860, 288));

        btnChooseAll.setText("Chọn tất cả");
        btnChooseAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnChooseAllActionPerformed(evt);
            }
        });
        jPanel1.add(btnChooseAll, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 310, 114, 40));

        btnUnCheckAll.setText("Bỏ chọn tất cả");
        btnUnCheckAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUnCheckAllActionPerformed(evt);
            }
        });
        jPanel1.add(btnUnCheckAll, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 310, 114, 40));

        btnDeleteCheckedItem.setText("Xóa các mục chọn");
        btnDeleteCheckedItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteCheckedItemActionPerformed(evt);
            }
        });
        jPanel1.add(btnDeleteCheckedItem, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 310, -1, 40));

        btnchonnhanvien.setText("Chọn Nhân Viên");
        btnchonnhanvien.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnchonnhanvienActionPerformed(evt);
            }
        });
        jPanel1.add(btnchonnhanvien, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 310, 100, 40));

        tabs.addTab("Danh sách", jPanel1);

        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Tên đăng nhập");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 140, 163, 30));
        jPanel2.add(txtusername, new org.netbeans.lib.awtextra.AbsoluteConstraints(53, 185, 182, -1));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Họ và tên");
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 40, 98, -1));

        txtfullname.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtfullnameActionPerformed(evt);
            }
        });
        jPanel2.add(txtfullname, new org.netbeans.lib.awtextra.AbsoluteConstraints(299, 83, 256, -1));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 0, 51));
        jLabel3.setText("Mật khẩu");
        jPanel2.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(303, 151, 133, 20));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 0, 0));
        jLabel4.setText("Xác nhận mật khẩu");
        jPanel2.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(574, 147, 189, -1));
        jPanel2.add(txtpassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(303, 185, 204, -1));

        txtconfirm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtconfirmActionPerformed(evt);
            }
        });
        jPanel2.add(txtconfirm, new org.netbeans.lib.awtextra.AbsoluteConstraints(574, 185, 189, -1));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Vai trò");
        jPanel2.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(317, 259, 87, -1));

        buttonGroup1.add(rdomanager);
        rdomanager.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        rdomanager.setForeground(new java.awt.Color(255, 255, 0));
        rdomanager.setText("Quản lí");
        rdomanager.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdomanagerActionPerformed(evt);
            }
        });
        jPanel2.add(rdomanager, new org.netbeans.lib.awtextra.AbsoluteConstraints(317, 298, 98, -1));

        buttonGroup1.add(rdouser);
        rdouser.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        rdouser.setForeground(new java.awt.Color(0, 255, 255));
        rdouser.setText("Nhân viên");
        rdouser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rdouserActionPerformed(evt);
            }
        });
        jPanel2.add(rdouser, new org.netbeans.lib.awtextra.AbsoluteConstraints(433, 298, 87, -1));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Trạng thái");
        jPanel2.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(579, 259, 98, -1));

        btnCreate.setText("Tạo mới");
        btnCreate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCreateActionPerformed(evt);
            }
        });
        jPanel2.add(btnCreate, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 340, -1, -1));

        btnUpdate.setText("Cập nhật");
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });
        jPanel2.add(btnUpdate, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 340, -1, -1));

        btnDelete.setText("Xóa");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });
        jPanel2.add(btnDelete, new org.netbeans.lib.awtextra.AbsoluteConstraints(317, 335, -1, -1));

        btnClear.setText("Nhập mới");
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });
        jPanel2.add(btnClear, new org.netbeans.lib.awtextra.AbsoluteConstraints(421, 335, -1, -1));

        btnMoveFirst.setText("|<");
        btnMoveFirst.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMoveFirstActionPerformed(evt);
            }
        });
        jPanel2.add(btnMoveFirst, new org.netbeans.lib.awtextra.AbsoluteConstraints(617, 335, 48, -1));

        btnMovePrevious.setText("<<");
        btnMovePrevious.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMovePreviousActionPerformed(evt);
            }
        });
        jPanel2.add(btnMovePrevious, new org.netbeans.lib.awtextra.AbsoluteConstraints(683, 335, 48, -1));

        btnMoveNext.setText(">>");
        btnMoveNext.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMoveNextActionPerformed(evt);
            }
        });
        jPanel2.add(btnMoveNext, new org.netbeans.lib.awtextra.AbsoluteConstraints(743, 335, 46, -1));

        btnMoveLast.setText(">|");
        btnMoveLast.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMoveLastActionPerformed(evt);
            }
        });
        jPanel2.add(btnMoveLast, new org.netbeans.lib.awtextra.AbsoluteConstraints(801, 335, 43, -1));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Mã nhân viên");
        jPanel2.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 40, 132, -1));

        txtId.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtIdActionPerformed(evt);
            }
        });
        jPanel2.add(txtId, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 80, 147, -1));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Số điện thoại");
        jPanel2.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(53, 259, 182, -1));

        txtNumber.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNumberActionPerformed(evt);
            }
        });
        jPanel2.add(txtNumber, new org.netbeans.lib.awtextra.AbsoluteConstraints(53, 297, 182, -1));
        jPanel2.add(txtStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(579, 297, 171, -1));

        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/technology-w65hwkhmusntb0j9.jpg"))); // NOI18N
        jPanel2.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 920, 380));

        tabs.addTab("Biểu mẫu", jPanel2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tabs, javax.swing.GroupLayout.PREFERRED_SIZE, 896, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tabs, javax.swing.GroupLayout.PREFERRED_SIZE, 414, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnChooseAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChooseAllActionPerformed
        // TODO add your handling code here:
        this.checkAll();

    }//GEN-LAST:event_btnChooseAllActionPerformed

    private void btnUnCheckAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUnCheckAllActionPerformed
        // TODO add your handling code here:
        this.uncheckAll();
    }//GEN-LAST:event_btnUnCheckAllActionPerformed

    private void btnDeleteCheckedItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteCheckedItemActionPerformed
        // TODO add your handling code here:
        this.deleteCheckedItems();
    }//GEN-LAST:event_btnDeleteCheckedItemActionPerformed

    private void btnCreateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreateActionPerformed
        // TODO add your handling code here:
        this.create();
    }//GEN-LAST:event_btnCreateActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        // TODO add your handling code here:
        this.update();
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        // TODO add your handling code here:
        this.delete();
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        // TODO add your handling code here:
        this.clear();
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnMoveFirstActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMoveFirstActionPerformed
        // TODO add your handling code here:
        this.moveFirst();
    }//GEN-LAST:event_btnMoveFirstActionPerformed

    private void btnMoveLastActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMoveLastActionPerformed
        // TODO add your handling code here:
        this.moveLast();
    }//GEN-LAST:event_btnMoveLastActionPerformed

    private void btnMovePreviousActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMovePreviousActionPerformed
        // TODO add your handling code here:
        this.movePrevious();
    }//GEN-LAST:event_btnMovePreviousActionPerformed

    private void btnMoveNextActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMoveNextActionPerformed
        // TODO add your handling code here:
        this.moveNext();
    }//GEN-LAST:event_btnMoveNextActionPerformed

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        // TODO add your handling code here:
        this.open();
    }//GEN-LAST:event_formWindowOpened

    private void tblUserMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblUserMouseClicked
        // TODO add your handling code here:
        if (evt.getClickCount() == 2) {
            this.edit();
        }
        
    }//GEN-LAST:event_tblUserMouseClicked

    private void txtIdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIdActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdActionPerformed

    private void txtfullnameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtfullnameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtfullnameActionPerformed

    private void rdouserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdouserActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rdouserActionPerformed

    private void txtNumberActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNumberActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNumberActionPerformed

    private void rdomanagerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdomanagerActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rdomanagerActionPerformed

    private void txtconfirmActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtconfirmActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtconfirmActionPerformed

    private void btnchonnhanvienActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnchonnhanvienActionPerformed

    }//GEN-LAST:event_btnchonnhanvienActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        System.setProperty("file.encoding", "UTF-8");
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(UserManagerJDialog.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(UserManagerJDialog.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(UserManagerJDialog.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(UserManagerJDialog.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                UserManagerJDialog dialog = new UserManagerJDialog(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.open();
                dialog.setVisible(true);
            }
            
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnChooseAll;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnCreate;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnDeleteCheckedItem;
    private javax.swing.JButton btnMoveFirst;
    private javax.swing.JButton btnMoveLast;
    private javax.swing.JButton btnMoveNext;
    private javax.swing.JButton btnMovePrevious;
    private javax.swing.JButton btnUnCheckAll;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JButton btnchonnhanvien;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JRadioButton rdomanager;
    private javax.swing.JRadioButton rdouser;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JTable tblUser;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtNumber;
    private javax.swing.JTextField txtStatus;
    private javax.swing.JTextField txtconfirm;
    private javax.swing.JTextField txtfullname;
    private javax.swing.JTextField txtpassword;
    private javax.swing.JTextField txtusername;
    // End of variables declaration//GEN-END:variables
}
