/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 *
 * @author tranm
 */
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 
@Data 
@Getter
@Setter
public class User {
    private int id;
    private String hoten;
    private String username;
    private String password;
    private boolean admin;
    private String number;
    private String status;
}
