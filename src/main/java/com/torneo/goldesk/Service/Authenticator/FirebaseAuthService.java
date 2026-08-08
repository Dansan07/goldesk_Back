package com.torneo.goldesk.Service.Authenticator;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.torneo.goldesk.Entity.Organizador;
import com.torneo.goldesk.Repository.OrganizadorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FirebaseAuthService {

    @Autowired
    private OrganizadorRepository organizadorRepository;
    @Autowired
    private JwtService jwtService;

//    public String autenticarConFirebase(String firebaseToken) throws FirebaseAuthException {
//        FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(firebaseToken);
//
//        String uid = decodedToken.getUid();
//        String email = decodedToken.getEmail();
//        String name = (String) decodedToken.getClaims().get("name");
//        String phone = (String) decodedToken.getClaims().get("phone_number");
//
//        Organizador organizador = organizadorRepository.findByEmailOrg(email)
//                .orElseGet(() -> {
//                    Organizador nuevoOrganizador = new Organizador();
//                    nuevoOrganizador.setEmailOrg(email != null ? email : "@firebase.user");
//                    nuevoOrganizador.setNombreOrg(name != null ? name : "Usuario Firebase");
//                    nuevoOrganizador.setTelefonoOrg(phone);
//                    return organizadorRepository.save(nuevoOrganizador);
//                });
//        return jwtService.generarToken(organizador);
//    }
}
