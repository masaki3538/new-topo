package org.example;
import org.example.material.Isotropic;  
import org.junit.jupiter.api.Test;

public class Check_material{

   @Test
   public void check_material(){
      Isotropic iso = new Isotropic(1.0, 0.3);
      iso.showparam(new String[]{}); 
   }
}