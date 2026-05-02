/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Util;

import Entity.User;

/**
 *
 * @author tranm
 */
public class XAuth {
      public static User user = User.builder() 
            .id(123) 
            .hoten("Liễu Thúy Vân")
            .username("vanthuy") 
            .password("van123") 
            .admin(true)
            .number("0931264758")
            .status("Working")
            .build(); 
}
