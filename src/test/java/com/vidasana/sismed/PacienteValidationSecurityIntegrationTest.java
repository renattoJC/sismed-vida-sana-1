package com.vidasana.sismed;

import com.vidasana.sismed.entity.Paciente;
import com.vidasana.sismed.repository.PacienteRepository;
import com.vidasana.sismed.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class PacienteValidationSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PacienteRepository pacienteRepository;

    @MockitoBean
    private UsuarioService usuarioService;

    @Test
    @DisplayName("CP-010 - Médico no puede eliminar usuarios")
    void medicoNoPuedeEliminarUsuariosDesdeUnaSesionAutenticada() throws Exception {
        MockHttpSession session = new MockHttpSession();
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(new UsernamePasswordAuthenticationToken(
                "medico_prueba",
                "N/A",
                List.of(new SimpleGrantedAuthority("ROLE_MEDICO"))
        ));
        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                securityContext
        );

        mockMvc.perform(delete("/api/usuarios/1").session(session))
                .andExpect(status().isForbidden());

        verifyNoInteractions(usuarioService);
    }

    @Test
    @DisplayName("CP-002 - Rechaza DNI con menos de ocho dígitos")
    @WithMockUser(roles = "MEDICO")
    void pacienteConDniInvalidoDevuelveBadRequestSinGuardar() throws Exception {
        long pacientesAntes = pacienteRepository.count();

        mockMvc.perform(post("/api/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "dni": "1234",
                                  "nombres": "Paciente",
                                  "apellidos": "Prueba",
                                  "telefono": "900000000",
                                  "correo": "paciente@example.test"
                                }
                                """))
                .andDo(print())
                .andExpect(status().isBadRequest());

        assertEquals(pacientesAntes, pacienteRepository.count());
    }

    @Test
    @DisplayName("CP-001 - Registra paciente con datos válidos")
    @WithMockUser(roles = "MEDICO")
    void pacienteValidoSeGuarda() throws Exception {
        long pacientesAntes = pacienteRepository.count();

        mockMvc.perform(post("/api/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pacienteJson(
                                "87654321",
                                "Paciente",
                                "Prueba",
                                "900000000",
                                "paciente@example.test"
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dni").value("87654321"));

        assertEquals(pacientesAntes + 1, pacienteRepository.count());
    }

    @Test
    @DisplayName("CP-003 - Rechaza DNI con más de ocho dígitos")
    @WithMockUser(roles = "MEDICO")
    void dniConMasDeOchoDigitosSeRechaza() throws Exception {
        assertPacienteRechazado(pacienteJson(
                "123456789", "Paciente", "Prueba", "900000000", "paciente@example.test"
        ));
    }

    @Test
    @DisplayName("CP-004 - Rechaza DNI con letras")
    @WithMockUser(roles = "MEDICO")
    void dniConLetrasSeRechaza() throws Exception {
        assertPacienteRechazado(pacienteJson(
                "12AB5678", "Paciente", "Prueba", "900000000", "paciente@example.test"
        ));
    }

    @Test
    @DisplayName("CP-005 - Rechaza DNI vacío")
    @WithMockUser(roles = "MEDICO")
    void dniVacioSeRechaza() throws Exception {
        assertPacienteRechazado(pacienteJson(
                "", "Paciente", "Prueba", "900000000", "paciente@example.test"
        ));
    }

    @Test
    @DisplayName("CP-006 - Rechaza nombres vacíos")
    @WithMockUser(roles = "MEDICO")
    void nombresVaciosSeRechazan() throws Exception {
        assertPacienteRechazado(pacienteJson(
                "22334455", "", "Prueba", "900000000", "paciente@example.test"
        ));
    }

    @Test
    @DisplayName("CP-007 - Rechaza teléfono con formato inválido")
    @WithMockUser(roles = "MEDICO")
    void telefonoConFormatoInvalidoSeRechaza() throws Exception {
        assertPacienteRechazado(pacienteJson(
                "33445566", "Paciente", "Prueba", "12345", "paciente@example.test"
        ));
    }

    @Test
    @DisplayName("CP-008 - Rechaza correo electrónico inválido")
    @WithMockUser(roles = "MEDICO")
    void correoInvalidoSeRechaza() throws Exception {
        assertPacienteRechazado(pacienteJson(
                "44556677", "Paciente", "Prueba", "900000000", "correo-invalido"
        ));
    }

    @Test
    @DisplayName("CP-009 - Rechaza DNI duplicado")
    @WithMockUser(roles = "MEDICO")
    void dniDuplicadoSeRechazaSinGuardarOtroPaciente() throws Exception {
        String dni = "11223344";
        pacienteRepository.saveAndFlush(new Paciente(
                dni,
                "Paciente",
                "Existente",
                null,
                null,
                "900000000",
                "existente@example.test",
                "Dirección de prueba"
        ));

        assertPacienteRechazado(pacienteJson(
                dni, "Paciente", "Duplicado", "911111111", "duplicado@example.test"
        ));
    }

    private void assertPacienteRechazado(String json) throws Exception {
        long pacientesAntes = pacienteRepository.count();

        mockMvc.perform(post("/api/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());

        assertEquals(pacientesAntes, pacienteRepository.count());
    }

    private static String pacienteJson(
            String dni,
            String nombres,
            String apellidos,
            String telefono,
            String correo) {
        return """
                {
                  "dni": "%s",
                  "nombres": "%s",
                  "apellidos": "%s",
                  "telefono": "%s",
                  "correo": "%s"
                }
                """.formatted(dni, nombres, apellidos, telefono, correo);
    }
}
