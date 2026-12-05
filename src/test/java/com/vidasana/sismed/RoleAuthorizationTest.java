package com.vidasana.sismed;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class RoleAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(roles = "MEDICO")
    void medicoPuedeAbrirAtenciones() throws Exception {
        mockMvc.perform(get("/atenciones"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ver citas")))
                .andExpect(content().string(containsString("Realizar diagnóstico")))
                .andExpect(content().string(containsString("Panel central")));
    }

    @Test
    @WithMockUser(roles = "MEDICO")
    void medicoPuedeAbrirCitasYDiagnosticos() throws Exception {
        mockMvc.perform(get("/citas"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Atenciones médicas")))
                .andExpect(content().string(containsString("Panel central")));

        mockMvc.perform(get("/diagnosticos"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ver citas")))
                .andExpect(content().string(containsString("Panel central")));
    }

    @Test
    @WithMockUser(roles = "MEDICO")
    void medicoVeModulosClinicosPeroNoInformacionFinancieraEnElDashboard() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/citas")))
                .andExpect(content().string(containsString("/atenciones")))
                .andExpect(content().string(containsString("/diagnosticos")))
                .andExpect(content().string(not(containsString("/pacientes"))))
                .andExpect(content().string(not(containsString("/medicos"))))
                .andExpect(content().string(not(containsString("/pagos"))))
                .andExpect(content().string(not(containsString("/reportes"))))
                .andExpect(content().string(not(containsString("Ingresos por mes"))))
                .andExpect(content().string(not(containsString("TOTAL RECAUDADO"))));
    }

    @Test
    @WithMockUser(roles = "MEDICO")
    void medicoNoPuedeAbrirElModuloDePacientes() throws Exception {
        mockMvc.perform(get("/pacientes"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MEDICO")
    void medicoIniciaEnElPanelCentral() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    @WithMockUser(roles = "MEDICO")
    void medicoPuedeConsultarListaDeMedicosParaCitas() throws Exception {
        mockMvc.perform(get("/api/medicos"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "MEDICO")
    void medicoNoPuedeConsultarPagos() throws Exception {
        mockMvc.perform(get("/api/pagos"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SECRETARIA")
    void secretariaNoPuedeAbrirAtenciones() throws Exception {
        mockMvc.perform(get("/atenciones"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SECRETARIA")
    void secretariaNoPuedeAdministrarUsuarios() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "SECRETARIA")
    void secretariaPuedeAbrirElDashboard() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "SECRETARIA")
    void secretariaNoPuedeAbrirLaSeccionDeUsuarios() throws Exception {
        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void administradorPuedeAbrirLaSeccionDeUsuarios() throws Exception {
        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void panelDelAdministradorIncluyeElAccesoAUsuarios() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/usuarios")));
    }
}
