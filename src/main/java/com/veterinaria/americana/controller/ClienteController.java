package com.veterinaria.americana.controller;

import com.veterinaria.americana.entity.Consulta;
import com.veterinaria.americana.entity.Mascota;
import com.veterinaria.americana.entity.Usuario;
import com.veterinaria.americana.service.ConsultaService;
import com.veterinaria.americana.service.MascotaService;
import com.veterinaria.americana.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/cliente")
public class ClienteController {

    @Autowired
    private MascotaService mascotaService;

    @Autowired
    private ConsultaService consultaService;

    @Autowired
    private UsuarioService usuarioService;

    
    @GetMapping("/panel")
    public String panelCliente(Principal principal, Model model) {
        Usuario cliente = usuarioService.buscarPorEmail(principal.getName());
        List<Mascota> misMascotas = mascotaService.listarPorDueno(cliente.getId());
        
        model.addAttribute("usuario", cliente);
        model.addAttribute("mascotas", misMascotas);
        return "cliente/panel"; 
    }

    
    @GetMapping("/mascota/nuevo")
    public String mostrarFormMascota(Model model) {
        model.addAttribute("mascota", new Mascota());
        return "cliente/registrar-mascota";
    }

   
    @PostMapping("/mascota/guardar")
    public String guardarMascota(@ModelAttribute("mascota") Mascota mascota, Principal principal) {
        Usuario cliente = usuarioService.buscarPorEmail(principal.getName());
        mascota.setDueno(cliente); 
        mascotaService.guardar(mascota);
        return "redirect:/cliente/panel";
    }

    
    @GetMapping("/agenda/nuevo")
    public String mostrarFormCita(@RequestParam(name = "fecha", required = false) String fecha, Principal principal, Model model) {
        Usuario cliente = usuarioService.buscarPorEmail(principal.getName());
        List<Mascota> misMascotas = mascotaService.listarPorDueno(cliente.getId());
        
        // ¡Aquí ocurre la magia! El servicio ahora recibirá la fecha real seleccionada
        List<String> horariosDisponibles = consultaService.obtenerHorariosDisponibles(fecha);
        
        model.addAttribute("consulta", new Consulta());
        model.addAttribute("mascotas", misMascotas);
        model.addAttribute("horarios", horariosDisponibles);
        model.addAttribute("fechaSeleccionada", fecha); 
        
        return "cliente/agendar-consulta";
    }

    @PostMapping("/agenda/guardar")
    public String agendarCita(@ModelAttribute("consulta") Consulta consulta,
                              @RequestParam("mascotaId") Long mascotaId,
                              @RequestParam("fechaInput") String fechaStr,
                              @RequestParam("horaInput") String horaStr) {
        
     
        Mascota mascota = mascotaService.buscarPorId(mascotaId);
        
      
        consulta.setMascota(mascota);
        
        
        String combinacionFechaHora = fechaStr + "T" + horaStr + ":00";
        LocalDateTime fechaHoraFinal = LocalDateTime.parse(combinacionFechaHora);
        
        consulta.setFechaHora(fechaHoraFinal);
        consulta.setEstado("PENDIENTE");
        
      
        consultaService.agendarCita(consulta);
        
        return "redirect:/cliente/panel?agendaExito";
    }

  
    @GetMapping("/mascota/historial/{id}")
    public String verHistorialMascota(@PathVariable("id") Long id, Model model) {
        Mascota mascota = mascotaService.buscarPorId(id);
        List<Consulta> historial = consultaService.obtenerHistorialMascota(id); 
        
        model.addAttribute("mascota", mascota);
        model.addAttribute("historial", historial);
        return "cliente/historial";
    }
}