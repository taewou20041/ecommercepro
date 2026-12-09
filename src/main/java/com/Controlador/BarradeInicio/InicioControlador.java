package com.Controlador.BarradeInicio;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioControlador {

    @GetMapping("/")
    public String inicio() {
        return "index";
    }

    @GetMapping("/carrito")
    public String carrito() {return "carrito";}

    // @GetMapping("/admin") - ELIMINADO: Ahora lo maneja AdminControlador

    @GetMapping("/mi-cuenta")
    public String miCuenta() {
        return "mi_cuenta";
    }

    // El perfil y los pedidos se muestran juntos en "Mi Cuenta" (mi_cuenta.html)
    @GetMapping("/mi-perfil")
    public String vistaPerfil() {
        return "redirect:/mi-cuenta";
    }

    @GetMapping("/mis-pedidos")
    public String vistaPedidos() {
        return "redirect:/mi-cuenta";
    }
}