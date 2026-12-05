package com.vidasana.sismed.service;

import com.vidasana.sismed.entity.Atencion;
import com.vidasana.sismed.entity.Cita;
import com.vidasana.sismed.repository.AtencionRepository;
import com.vidasana.sismed.repository.CitaRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AtencionServiceTest {

    @Test
    void guardarMarcaLaCitaComoAtendida() {
        AtencionRepository atencionRepository = mock(AtencionRepository.class);
        CitaRepository citaRepository = mock(CitaRepository.class);
        AtencionService atencionService =
                new AtencionService(atencionRepository, citaRepository);
        Cita cita = new Cita();
        cita.setId(12L);
        cita.setEstado("PENDIENTE");
        Atencion atencion = new Atencion();
        atencion.setCita(cita);

        when(citaRepository.save(cita)).thenReturn(cita);
        when(atencionRepository.save(atencion)).thenReturn(atencion);

        Atencion guardada = atencionService.guardar(atencion);

        assertEquals("ATENDIDA", cita.getEstado());
        assertEquals(cita, guardada.getCita());
        verify(citaRepository).save(cita);
        verify(atencionRepository).save(atencion);
    }
}
