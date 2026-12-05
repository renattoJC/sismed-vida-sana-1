package com.vidasana.sismed.service;

import com.vidasana.sismed.entity.Usuario;
import com.vidasana.sismed.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UsuarioServiceTest {

    @Test
    void guardarCodificaLaContrasenaDelUsuario() {
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        UsuarioService usuarioService = new UsuarioService(usuarioRepository, passwordEncoder);
        Usuario usuario = new Usuario("medico1", "ClaveSegura123", "Médico de prueba", "MEDICO");

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Usuario guardado = usuarioService.guardar(usuario);

        assertNotEquals("ClaveSegura123", guardado.getPassword());
        assertTrue(passwordEncoder.matches("ClaveSegura123", guardado.getPassword()));
    }
}
