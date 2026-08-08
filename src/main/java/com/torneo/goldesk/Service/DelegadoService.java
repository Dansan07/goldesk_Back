package com.torneo.goldesk.Service;

import com.torneo.goldesk.Entity.Delegado;
import com.torneo.goldesk.Repository.DelegadoRepository;
import com.torneo.goldesk.dto.actores.delegado.DelegadoUpdateDTO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class DelegadoService {

    private final DelegadoRepository delegadoRepository;
    private final PasswordEncoder passwordEncoder;

    public DelegadoService(DelegadoRepository delegadoRepository, PasswordEncoder passwordEncoder) {
        this.delegadoRepository = delegadoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void actualizarDelegado(DelegadoUpdateDTO dto){
        Delegado delegado = delegadoRepository.findById(dto.getIdDelegado())
                .orElseThrow(() -> new RuntimeException("No existe el delegado"));

        delegado.setNombreDelegado(dto.getNombre());
        delegado.setApellidoDelegado(dto.getApellidos());
        delegado.setEmailDelegado(dto.getEmail());
        delegado.setPhoneDelegado(dto.getTelefono());
        delegado.setFechaNacimiento(dto.getFechaNacimiento());
        delegado.setUrlFoto(dto.getUrlFoto());
        delegadoRepository.save(delegado);
    }

    public void actualizarPassDelegado(DelegadoUpdateDTO dto){
        Delegado delegado = delegadoRepository.findByEmailDelegado(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("No existe el delegado"));

        if (dto.getPassHash().length()<8){
            throw new RuntimeException("La contraseña debe tener almenos 8 carácteres");
        }

        delegado.setPassHashDelegado(passwordEncoder.encode(dto.getPassHash()));
        delegadoRepository.save(delegado);
    }
}
